import React, { useEffect, useState } from "react";
import { getJson } from "../../api/http.js";
import CarRentalHistory from "./CarRentalHistory";

export default function CategoryCarDetail({ category, fromDate, toDate, onBack }) {
  const [selectedCar, setSelectedCar] = useState(null);
  const [carStats, setCarStats] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      if (!fromDate || !toDate || !category?.categoryId) {
        setCarStats([]);
        setLoading(false);
        return;
      }
      setLoading(true);
      setError(null);
      try {
        const data = await getJson(`/api/stats/categories/${category.categoryId}/cars`, {
          searchParams: { from: fromDate, to: toDate },
        });
        if (!cancelled) setCarStats(Array.isArray(data) ? data : []);
      } catch (e) {
        if (!cancelled) {
          setError(e.message || "Không tải được chi tiết");
          setCarStats([]);
        }
      } finally {
        if (!cancelled) setLoading(false);
      }
    })();
    return () => { cancelled = true; };
  }, [category?.categoryId, fromDate, toDate]);

  if (selectedCar) {
    return <CarRentalHistory car={selectedCar} fromDate={fromDate} toDate={toDate} onBack={() => setSelectedCar(null)} />;
  }

  return (
    <div>
      <h2>Chi tiết các xe — Dòng xe: {category.categoryName}</h2>
      <button type="button" className="btn-secondary" onClick={onBack} style={{ marginBottom: 16 }}>← Quay lại thống kê</button>
      {loading && <p>Đang tải...</p>}
      {error && <p style={{ color: "#c62828" }}>{error}</p>}

      {!loading && (
        <table>
          <thead>
            <tr><th>Mã xe</th><th>Tên xe</th><th>Biển số</th><th>Tổng lượt thuê</th><th>Tổng ngày thuê</th><th>Tổng doanh thu</th><th>Thao tác</th></tr>
          </thead>
          <tbody>
            {carStats.map((car) => (
              <tr key={car.carId}>
                <td>{car.carId}</td>
                <td>{car.carName}</td>
                <td>{car.licensePlate}</td>
                <td>{car.totalRentals}</td>
                <td>{car.totalRentalDays}</td>
                <td style={{ fontWeight: 600, color: "#2e7d32" }}>{Number(car.totalRevenue).toLocaleString()} ₫</td>
                <td><button type="button" onClick={() => setSelectedCar(car)}>Xem lịch sử thuê</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
