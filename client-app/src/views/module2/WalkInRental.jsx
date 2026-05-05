import React, { useCallback, useEffect, useState } from "react";
import { getJson } from "../../api/http.js";
import ContractForm from "./ContractForm";

function mapCar(c) {
  return {
    id: c.id,
    carName: c.carName,
    licensePlate: c.licensePlate,
    brand: c.brand,
    seatCount: c.seatCount,
    pricePerDay: c.pricePerDay != null ? Number(c.pricePerDay) : 0,
    categoryId: c.category?.id,
    categoryName: c.category?.categoryName ?? "—",
  };
}

export default function WalkInRental() {
  const [categories, setCategories] = useState([]);
  const [availableCars, setAvailableCars] = useState([]);
  const [selectedCars, setSelectedCars] = useState([]);
  const [showContract, setShowContract] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [searchParams, setSearchParams] = useState({
    categoryId: "",
    carName: "",
    brand: "",
    seatCount: "",
    startDate: "",
    endDate: "",
  });

  const loadCategories = useCallback(async () => {
    try {
      const list = await getJson("/api/car-categories");
      setCategories(Array.isArray(list) ? list : []);
    } catch {
      setCategories([]);
    }
  }, []);

  useEffect(() => {
    loadCategories();
  }, [loadCategories]);

  const handleSearch = async () => {
    if (!searchParams.startDate || !searchParams.endDate) {
      alert("Vui lòng chọn thời gian bắt đầu và kết thúc thuê");
      return;
    }
    setError(null);
    setLoading(true);
    try {
      const raw = await getJson("/api/cars/available");
      let result = (Array.isArray(raw) ? raw : []).map(mapCar);
      if (searchParams.categoryId) {
        result = result.filter((c) => String(c.categoryId) === String(searchParams.categoryId));
      }
      if (searchParams.carName) {
        const v = searchParams.carName.toLowerCase();
        result = result.filter((c) => (c.carName || "").toLowerCase().includes(v));
      }
      if (searchParams.brand) {
        const v = searchParams.brand.toLowerCase();
        result = result.filter((c) => (c.brand || "").toLowerCase().includes(v));
      }
      if (searchParams.seatCount) {
        const min = Number(searchParams.seatCount);
        result = result.filter((c) => (c.seatCount ?? 0) >= min);
      }
      const freeInRange = [];
      for (const c of result) {
        const ok = await getJson("/api/rentals/availability", {
          searchParams: {
            carId: c.id,
            from: searchParams.startDate,
            to: searchParams.endDate,
          },
        });
        if (ok === true || ok === "true") {
          freeInRange.push(c);
        }
      }
      setAvailableCars(freeInRange);
    } catch (e) {
      setError(e.message || "Không tải được xe");
      setAvailableCars([]);
    } finally {
      setLoading(false);
    }
  };

  const handleSelectCar = (car) => {
    if (selectedCars.find((c) => c.id === car.id)) {
      alert("Xe này đã được chọn");
      return;
    }
    setSelectedCars([
      ...selectedCars,
      {
        ...car,
        expectedPickupDate: searchParams.startDate,
        expectedReturnDate: searchParams.endDate,
      },
    ]);
  };

  if (showContract) {
    return (
      <ContractForm
        prefilledCars={selectedCars}
        prefilledCustomer={null}
        fromBookingId={null}
        onBack={() => setShowContract(false)}
      />
    );
  }

  return (
    <div>
      <h2>Xử lý thuê xe tại chỗ</h2>
      {error && <p style={{ color: "#c62828" }}>{error}</p>}

      <div className="section-box">
        <h3>Tìm kiếm xe khả dụng</h3>
        <div className="search-bar" style={{ flexWrap: "wrap", gap: 8 }}>
          <label htmlFor="walkin-category">Dòng xe:</label>
          <select
            id="walkin-category"
            value={searchParams.categoryId}
            onChange={(e) => setSearchParams({ ...searchParams, categoryId: e.target.value })}
            style={{ minWidth: 180 }}
          >
            <option value="">Tất cả dòng xe</option>
            {categories.map((c) => (
              <option key={c.id} value={c.id}>{c.categoryName}</option>
            ))}
          </select>
          <input placeholder="Tên xe" value={searchParams.carName} onChange={(e) => setSearchParams({ ...searchParams, carName: e.target.value })} />
          <input placeholder="Hãng xe" value={searchParams.brand} onChange={(e) => setSearchParams({ ...searchParams, brand: e.target.value })} />
          <input type="number" placeholder="Số ghế tối thiểu" value={searchParams.seatCount} onChange={(e) => setSearchParams({ ...searchParams, seatCount: e.target.value })} />
        </div>
        <div className="search-bar">
          <label>Bắt đầu thuê:</label>
          <input type="date" value={searchParams.startDate} onChange={(e) => setSearchParams({ ...searchParams, startDate: e.target.value })} />
          <label>Dự kiến trả:</label>
          <input type="date" value={searchParams.endDate} onChange={(e) => setSearchParams({ ...searchParams, endDate: e.target.value })} />
          <button type="button" onClick={handleSearch} disabled={loading}>
            {loading ? "Đang tải..." : "Tìm kiếm xe rảnh"}
          </button>
        </div>
      </div>

      {availableCars.length > 0 && (
        <div className="section-box">
          <h3>Danh sách xe khả dụng</h3>
          <table>
            <thead>
              <tr>
                <th>Mã xe</th>
                <th>Tên xe</th>
                <th>Biển số</th>
                <th>Hãng xe</th>
                <th>Dòng xe</th>
                <th>Số ghế</th>
                <th>Giá/ngày</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {availableCars.map((car) => (
                <tr key={car.id}>
                  <td>{car.id}</td>
                  <td>{car.carName}</td>
                  <td>{car.licensePlate}</td>
                  <td>{car.brand}</td>
                  <td>{car.categoryName}</td>
                  <td>{car.seatCount}</td>
                  <td>{Number(car.pricePerDay).toLocaleString()} ₫</td>
                  <td>
                    <button type="button" onClick={() => handleSelectCar(car)}>
                      Chọn xe
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <div className="section-box" style={{ borderColor: "#1a73e8" }}>
        <h3>Các xe đã chọn ({selectedCars.length})</h3>
        {selectedCars.length === 0 ? (
          <p style={{ color: "#999" }}>Chưa có xe nào được chọn</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Mã xe</th>
                <th>Tên xe</th>
                <th>Biển số</th>
                <th>Ngày nhận (DK)</th>
                <th>Ngày trả (DK)</th>
                <th>Giá/ngày</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {selectedCars.map((car) => (
                <tr key={car.id}>
                  <td>{car.id}</td>
                  <td>{car.carName}</td>
                  <td>{car.licensePlate}</td>
                  <td>{car.expectedPickupDate || "—"}</td>
                  <td>{car.expectedReturnDate || "—"}</td>
                  <td>{Number(car.pricePerDay).toLocaleString()} ₫</td>
                  <td>
                    <button type="button" className="btn-danger" onClick={() => setSelectedCars(selectedCars.filter((c) => c.id !== car.id))}>
                      Bỏ chọn
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      <button
        type="button"
        className="btn-success"
        onClick={() => {
          if (selectedCars.length === 0) {
            alert("Chọn ít nhất 1 xe");
            return;
          }
          setShowContract(true);
        }}
        style={{ padding: "10px 24px", fontSize: 15 }}
      >
        Tạo hợp đồng
      </button>
    </div>
  );
}
