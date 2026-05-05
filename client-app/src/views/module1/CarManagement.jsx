import React, { useCallback, useEffect, useState } from "react";
import { getJson, postJson, putJson } from "../../api/http.js";

const STATUS_MAP = { AVAILABLE: "Sẵn sàng", INACTIVE: "Ngừng HĐ" };
const STATUS_BADGE = { AVAILABLE: "badge-green", INACTIVE: "badge-red" };

function normalizeLicensePlate(value) {
  return String(value ?? "").replaceAll(".", "").trim();
}

function formatLicensePlateForDisplay(value) {
  const raw = normalizeLicensePlate(value);
  const parts = raw.split("-");
  if (parts.length !== 2) return raw;
  const [prefix, digits] = parts;
  if (!digits || digits.length <= 2) return raw;
  return `${prefix}-${digits.slice(0, -2)}.${digits.slice(-2)}`;
}

function mapCarRow(c) {
  const rawLicensePlate = normalizeLicensePlate(c.licensePlate);
  return {
    ...c,
    licensePlateRaw: rawLicensePlate,
    licensePlate: formatLicensePlateForDisplay(rawLicensePlate),
    categoryId: c.category?.id ?? c.categoryId,
    categoryName: c.category?.categoryName ?? c.categoryName ?? "—",
    pricePerDay: c.pricePerDay != null ? Number(c.pricePerDay) : "",
  };
}

export default function CarManagement() {
  const [cars, setCars] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [detailLoading, setDetailLoading] = useState(false);
  const [detailError, setDetailError] = useState(null);
  const [searchField, setSearchField] = useState("carName");
  const [searchValue, setSearchValue] = useState("");
  const [openForm, setOpenForm] = useState(false);
  const [openCategoryForm, setOpenCategoryForm] = useState(false);
  const [openDetail, setOpenDetail] = useState(false);
  const [selectedCar, setSelectedCar] = useState(null);
  const [selectedCategory, setSelectedCategory] = useState(null);
  const [categoryFormData, setCategoryFormData] = useState({ categoryName: "", description: "" });
  const [formData, setFormData] = useState({
    carName: "",
    licensePlate: "",
    brand: "",
    categoryId: "",
    seatCount: "",
    pricePerDay: "",
    description: "",
    status: "AVAILABLE",
  });

  const loadCategories = useCallback(async () => {
    try {
      const list = await getJson("/api/car-categories");
      setCategories(Array.isArray(list) ? list : []);
    } catch {
      setCategories([]);
    }
  }, []);

  const loadCars = useCallback(async () => {
    setError(null);
    setLoading(true);
    try {
      const list = await getJson("/api/cars");
      setCars((Array.isArray(list) ? list : []).map(mapCarRow));
    } catch (e) {
      setError(e.message || "Không tải được danh sách xe");
      setCars([]);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadCategories();
    loadCars();
  }, [loadCategories, loadCars]);

  const handleSearch = async () => {
    setError(null);
    setLoading(true);
    try {
      const keyword = searchValue.trim();
      const list = await getJson("/api/cars/search", {
        searchParams: { field: searchField, value: keyword || null },
      });
      setCars((Array.isArray(list) ? list : []).map(mapCarRow));
    } catch (e) {
      setError(e.message || "Tìm kiếm thất bại");
    } finally {
      setLoading(false);
    }
  };

  const validate = () => {
    if (!formData.carName || !formData.licensePlate || !formData.brand || !formData.categoryId || !formData.seatCount || formData.pricePerDay === "") {
      alert("Vui lòng điền đầy đủ thông tin bắt buộc");
      return false;
    }
    const seatCount = Number(formData.seatCount);
    if (!Number.isFinite(seatCount) || seatCount <= 0) {
      alert("Số ghế phải là số lớn hơn 0");
      return false;
    }
    const pricePerDay = Number(formData.pricePerDay);
    if (!Number.isFinite(pricePerDay) || pricePerDay <= 0) {
      alert("Giá thuê/ngày phải là số lớn hơn 0");
      return false;
    }
    return true;
  };

  const handleOpenForm = (car = null) => {
    if (car) {
      setFormData({
        carName: car.carName ?? "",
        licensePlate: car.licensePlateRaw ?? normalizeLicensePlate(car.licensePlate),
        brand: car.brand ?? "",
        categoryId: String(car.category?.id ?? car.categoryId ?? ""),
        seatCount: car.seatCount ?? "",
        pricePerDay: car.pricePerDay ?? "",
        description: car.description ?? "",
        status: car.status ?? "AVAILABLE",
      });
      setSelectedCar(car);
    } else {
      setFormData({
        carName: "",
        licensePlate: "",
        brand: "",
        categoryId: "",
        seatCount: "",
        pricePerDay: "",
        description: "",
        status: "AVAILABLE",
      });
      setSelectedCar(null);
    }
    setOpenForm(true);
  };

  const handleSubmit = async () => {
    if (!validate()) return;
    const payload = {
      carName: formData.carName,
      licensePlate: normalizeLicensePlate(formData.licensePlate),
      brand: formData.brand,
      seatCount: Number(formData.seatCount),
      pricePerDay: Number(formData.pricePerDay),
      description: formData.description || null,
      category: { id: Number(formData.categoryId) },
    };
    try {
      if (selectedCar) {
        await putJson(`/api/cars/${selectedCar.id}`, payload);
        alert("Lưu thành công");
      } else {
        await postJson("/api/cars", payload);
        alert("Đã thêm thành công");
      }
      setOpenForm(false);
      await loadCars();
    } catch (e) {
      alert(e.message || "Lưu thất bại");
    }
  };

  const validateCategoryForm = () => {
    if (!categoryFormData.categoryName?.trim() || !categoryFormData.description?.trim()) {
      alert("Vui lòng điền đầy đủ tên dòng xe và mô tả");
      return false;
    }
    return true;
  };

  const handleOpenCategoryForm = () => {
    setCategoryFormData({ categoryName: "", description: "" });
    setSelectedCategory(null);
    setOpenCategoryForm(true);
  };

  const handleOpenEditCategoryForm = (category) => {
    setCategoryFormData({
      categoryName: category.categoryName ?? "",
      description: category.description ?? "",
    });
    setSelectedCategory(category);
    setOpenCategoryForm(true);
  };

  const handleSubmitCategory = async () => {
    if (!validateCategoryForm()) return;
    try {
      const payload = {
        categoryName: categoryFormData.categoryName.trim(),
        description: categoryFormData.description.trim(),
      };
      if (selectedCategory) {
        await putJson(`/api/car-categories/${selectedCategory.id}`, payload);
        alert("Đã cập nhật dòng xe");
      } else {
        await postJson("/api/car-categories", payload);
        alert("Đã thêm thành công");
      }
      setOpenCategoryForm(false);
      setSelectedCategory(null);
      await loadCategories();
    } catch (e) {
      alert(e.message || "Không lưu được dòng xe");
    }
  };

  const handleToggleStatus = async (car) => {
    const isActive = car.status === "AVAILABLE";
    const msg = isActive ? "Bạn có chắc muốn ngừng hoạt động xe này?" : "Bạn có chắc muốn kích hoạt lại xe này?";
    if (!window.confirm(msg)) return;
    try {
      if (isActive) await putJson(`/api/cars/${car.id}/deactivate`);
      else await putJson(`/api/cars/${car.id}/activate`);
      await loadCars();
    } catch (e) {
      alert(e.message || "Cập nhật trạng thái thất bại");
    }
  };

  const handleOpenDetail = async (carId) => {
    setDetailError(null);
    setDetailLoading(true);
    try {
      const car = await getJson(`/api/cars/${carId}`);
      if (!car) {
        setDetailError("Không tìm thấy thông tin xe");
        return;
      }
      setSelectedCar(mapCarRow(car));
      setOpenDetail(true);
    } catch (e) {
      setDetailError(e.message || "Không tải được chi tiết xe");
    } finally {
      setDetailLoading(false);
    }
  };

  return (
    <div>
      <h2>Quản lý thông tin xe ô tô</h2>
      {error && <p style={{ color: "#c62828" }}>{error}</p>}
      {detailError && <p style={{ color: "#c62828" }}>{detailError}</p>}
      {loading && cars.length === 0 && <p>Đang tải...</p>}
      {detailLoading && <p>Đang tải chi tiết xe...</p>}

      <div className="search-bar">
        <select value={searchField} onChange={(e) => setSearchField(e.target.value)}>
          <option value="carId">Mã xe</option>
          <option value="carName">Tên xe</option>
          <option value="licensePlate">Biển số</option>
          <option value="brand">Hãng xe</option>
          <option value="categoryId">Dòng xe (mã)</option>
          <option value="seatCount">Số ghế</option>
          <option value="status">Trạng thái</option>
        </select>
        <input placeholder="Nhập từ khóa..." value={searchValue} onChange={(e) => setSearchValue(e.target.value)} style={{ width: 220 }} />
        <button type="button" onClick={handleSearch} disabled={loading}>
          Tìm kiếm
        </button>
        <button type="button" className="btn-success" onClick={() => handleOpenForm(null)}>
          + Thêm mới xe
        </button>
      </div>

      <table>
        <thead>
          <tr>
            <th>Mã xe</th>
            <th>Tên xe</th>
            <th>Biển số</th>
            <th>Hãng xe</th>
            <th>Dòng xe</th>
            <th>Số ghế</th>
            <th>Giá thuê/ngày</th>
            <th>Trạng thái</th>
            <th>Thao tác</th>
          </tr>
        </thead>
        <tbody>
          {cars.map((car) => (
            <tr key={car.id} onClick={() => handleOpenDetail(car.id)} style={{ cursor: "pointer" }}>
              <td>{car.id}</td>
              <td>{car.carName}</td>
              <td>{car.licensePlate}</td>
              <td>{car.brand}</td>
              <td>{car.categoryName}</td>
              <td>{car.seatCount}</td>
              <td>{Number(car.pricePerDay).toLocaleString()} ₫</td>
              <td>
                <span className={`badge ${STATUS_BADGE[car.status] || ""}`}>{STATUS_MAP[car.status] || car.status}</span>
              </td>
              <td style={{ whiteSpace: "nowrap" }}>
                <button type="button" onClick={(e) => { e.stopPropagation(); handleOpenForm(car); }} style={{ marginRight: 4 }}>
                  Chỉnh sửa
                </button>
                <button
                  type="button"
                  className={car.status === "AVAILABLE" ? "btn-danger" : "btn-success"}
                  onClick={(e) => { e.stopPropagation(); handleToggleStatus(car); }}
                >
                  {car.status === "AVAILABLE" ? "Ngừng hoạt động" : "Kích hoạt"}
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      <div className="section-box" style={{ marginTop: 16 }}>
        <h3>Thông tin dòng xe</h3>
        <div className="search-bar" style={{ justifyContent: "space-between" }}>
          <span className="muted">Danh sách các dòng xe hiện có trong hệ thống</span>
          <button type="button" className="btn-success" onClick={handleOpenCategoryForm}>
            + Thêm mới dòng xe
          </button>
        </div>

        <table>
          <thead>
            <tr>
              <th>Mã dòng xe</th>
              <th>Tên dòng xe</th>
              <th>Mô tả</th>
              <th>Thao tác</th>
            </tr>
          </thead>
          <tbody>
            {categories.length === 0 ? (
              <tr>
                <td colSpan={4} style={{ textAlign: "center", color: "#666" }}>
                  Chưa có dữ liệu dòng xe
                </td>
              </tr>
            ) : (
              categories.map((cat) => (
                <tr key={cat.id}>
                  <td>{cat.id}</td>
                  <td>{cat.categoryName}</td>
                  <td>{cat.description || "—"}</td>
                  <td>
                    <button type="button" onClick={() => handleOpenEditCategoryForm(cat)}>
                      Chỉnh sửa
                    </button>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      {openDetail && selectedCar && (
        <div className="dialog-overlay" onClick={() => setOpenDetail(false)}>
          <div className="dialog" onClick={(e) => e.stopPropagation()}>
            <h3>Chi tiết xe</h3>
            <p><b>Mã xe:</b> {selectedCar.id}</p>
            <p><b>Tên xe:</b> {selectedCar.carName}</p>
            <p><b>Biển số:</b> {selectedCar.licensePlate}</p>
            <p><b>Hãng xe:</b> {selectedCar.brand}</p>
            <p><b>Dòng xe:</b> {selectedCar.categoryName}</p>
            <p><b>Số ghế:</b> {selectedCar.seatCount}</p>
            <p><b>Giá thuê/ngày:</b> {Number(selectedCar.pricePerDay).toLocaleString()} ₫</p>
            <p><b>Mô tả:</b> {selectedCar.description || "—"}</p>
            <p>
              <b>Trạng thái:</b>{" "}
              <span className={`badge ${STATUS_BADGE[selectedCar.status] || ""}`}>{STATUS_MAP[selectedCar.status] || selectedCar.status}</span>
            </p>
            <div className="form-actions"><button type="button" className="btn-secondary" onClick={() => setOpenDetail(false)}>Đóng</button></div>
          </div>
        </div>
      )}

      {openCategoryForm && (
        <div className="dialog-overlay" onClick={() => { setOpenCategoryForm(false); setSelectedCategory(null); }}>
          <div className="dialog" onClick={(e) => e.stopPropagation()}>
            <h3>{selectedCategory ? "Chỉnh sửa dòng xe ô tô" : "Thêm mới dòng xe ô tô"}</h3>
            <div className="form-group">
              <label>Tên dòng xe: *</label>
              <input
                value={categoryFormData.categoryName}
                onChange={(e) => setCategoryFormData({ ...categoryFormData, categoryName: e.target.value })}
                placeholder="Ví dụ: SUV, Sedan..."
              />
            </div>
            <div className="form-group">
              <label>Mô tả: *</label>
              <textarea
                value={categoryFormData.description}
                onChange={(e) => setCategoryFormData({ ...categoryFormData, description: e.target.value })}
                placeholder="Mô tả ngắn về dòng xe"
                rows={4}
              />
            </div>
            <div className="form-actions">
              <button type="button" className="btn-success" onClick={handleSubmitCategory}>
                Lưu thông tin
              </button>
              <button type="button" className="btn-secondary" onClick={() => { setOpenCategoryForm(false); setSelectedCategory(null); }}>
                Hủy
              </button>
            </div>
          </div>
        </div>
      )}

      {openForm && (
        <div className="dialog-overlay" onClick={() => setOpenForm(false)}>
          <div className="dialog" onClick={(e) => e.stopPropagation()}>
            <h3>{selectedCar ? "Chỉnh sửa thông tin xe" : "Thêm mới xe ô tô"}</h3>
            {selectedCar && (
              <div className="form-group">
                <label>Mã xe:</label>
                <input value={selectedCar.id} disabled />
              </div>
            )}
            <div className="form-group"><label>Tên xe: *</label><input value={formData.carName} onChange={(e) => setFormData({ ...formData, carName: e.target.value })} /></div>
            <div className="form-group"><label>Biển số: *</label><input value={formData.licensePlate} onChange={(e) => setFormData({ ...formData, licensePlate: e.target.value })} /></div>
            <div className="form-group"><label>Hãng xe: *</label><input value={formData.brand} onChange={(e) => setFormData({ ...formData, brand: e.target.value })} /></div>
            <div className="form-group">
              <label>Dòng xe: *</label>
              <select value={formData.categoryId} onChange={(e) => setFormData({ ...formData, categoryId: e.target.value })}>
                <option value="">-- Chọn dòng xe --</option>
                {categories.map((cat) => (
                  <option key={cat.id} value={cat.id}>{cat.categoryName}</option>
                ))}
              </select>
            </div>
            <div className="form-group"><label>Số ghế: *</label><input type="number" value={formData.seatCount} onChange={(e) => setFormData({ ...formData, seatCount: e.target.value })} /></div>
            <div className="form-group"><label>Giá thuê/ngày: *</label><input type="number" value={formData.pricePerDay} onChange={(e) => setFormData({ ...formData, pricePerDay: e.target.value })} /></div>
            <div className="form-group"><label>Mô tả:</label><textarea value={formData.description} onChange={(e) => setFormData({ ...formData, description: e.target.value })} /></div>
            <div className="form-actions">
              <button type="button" className="btn-success" onClick={handleSubmit}>Lưu thông tin</button>
              <button type="button" className="btn-secondary" onClick={() => setOpenForm(false)}>Hủy</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
