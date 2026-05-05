import React, { useCallback, useEffect, useMemo, useState } from "react";
import { getJson } from "../../api/http.js";
import ContractForm from "./ContractForm";
import { mapWalkInCarRow } from "./walkInCarHelpers.js";
import { formatDateDdMmYyyy } from "./dateFormat.js";

async function fetchCarsSearch(field, value) {
  const list = await getJson("/api/cars/search", {
    searchParams: { field: field || null, value: value ?? null },
  });
  return Array.isArray(list) ? list.map(mapWalkInCarRow) : [];
}

/** Giao các xe từ nhiều lần GET /api/cars/search (backend chỉ dùng 1 field/strategy mỗi request). */
function intersectCarRows(lists) {
  if (!lists.length) return [];
  const [first, ...rest] = lists;
  return first.filter((car) => rest.every((lst) => lst.some((c) => c.id === car.id)));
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
    seatCountExact: "",
    startDate: "",
    endDate: "",
  });

  const seatHint = useMemo(
    () => "Backend chỉ hỗ trợ đúng số ghế (không phải ≥).",
    [],
  );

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

  const validateDates = () => {
    const { startDate, endDate } = searchParams;
    if (!startDate || !endDate) {
      alert("Vui lòng chọn thời gian bắt đầu và kết thúc thuê");
      return false;
    }
    if (new Date(endDate) < new Date(startDate)) {
      alert("Ngày trả phải sau hoặc bằng ngày nhận");
      return false;
    }
    return true;
  };

  const handleSearch = async () => {
    if (!validateDates()) return;
    setError(null);
    setLoading(true);
    try {
      // B1: car-service — chỉ gọi /api/cars/search theo tiêu chí user chọn (giao tập khi có nhiều tiêu chí).
      const queries = [];

      if (searchParams.categoryId) {
        queries.push(fetchCarsSearch("categoryId", String(searchParams.categoryId)));
      }
      if (searchParams.carName.trim()) {
        queries.push(fetchCarsSearch("carName", searchParams.carName.trim()));
      }
      if (searchParams.brand.trim()) {
        queries.push(fetchCarsSearch("brand", searchParams.brand.trim()));
      }
      if (searchParams.seatCountExact.trim()) {
        const n = Number(searchParams.seatCountExact.trim());
        if (!Number.isFinite(n) || n <= 0) {
          alert("Số ghế phải là số lớn hơn 0");
          setLoading(false);
          return;
        }
        queries.push(fetchCarsSearch("seatCount", String(Math.trunc(n))));
      }

      if (queries.length === 0) {
        queries.push(fetchCarsSearch(null, null));
      }

      const results = await Promise.all(queries);
      let cars =
        results.length === 1 ? results[0] : intersectCarRows(results);

      cars = cars.filter((c) => c.status === "AVAILABLE");

      // B2: contract-rental — isCarAvailableForPeriod cho từng carId (GET /api/rentals/availability); gọi tuần tự theo for.
      const freeInRange = [];
      /* eslint-disable no-await-in-loop */
      for (const c of cars) {
        try {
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
        } catch {
          /* bỏ qua xe không check được trong khoảng thời gian */
        }
      }
      /* eslint-enable no-await-in-loop */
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
              <option key={c.id} value={c.id}>
                {c.categoryName}
              </option>
            ))}
          </select>
          <input placeholder="Tên xe (contains)" value={searchParams.carName} onChange={(e) => setSearchParams({ ...searchParams, carName: e.target.value })} />
          <input placeholder="Hãng xe (contains)" value={searchParams.brand} onChange={(e) => setSearchParams({ ...searchParams, brand: e.target.value })} />
          <span title={seatHint}>
            <input
              type="number"
              placeholder="Số ghế (đúng)"
              value={searchParams.seatCountExact}
              onChange={(e) => setSearchParams({ ...searchParams, seatCountExact: e.target.value })}
            />
          </span>
        </div>
        <p className="muted" style={{ marginTop: 4 }}>
          {seatHint}
        </p>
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
                  <td>{formatDateDdMmYyyy(car.expectedPickupDate)}</td>
                  <td>{formatDateDdMmYyyy(car.expectedReturnDate)}</td>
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
