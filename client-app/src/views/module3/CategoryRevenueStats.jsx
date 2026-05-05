import React, { useState } from "react";
import { useNavigate } from "react-router-dom";
import { getJson } from "../../api/http.js";
import CategoryCarDetail from "./CategoryCarDetail";

export default function CategoryRevenueStats() {
  const navigate = useNavigate();
  const [fromDate, setFromDate] = useState("");
  const [toDate, setToDate] = useState("");
  const [stats, setStats] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [selectedCategory, setSelectedCategory] = useState(null);

  const handleFilter = async () => {
    if (!fromDate || !toDate) {
      alert("Chọn khoảng thời gian");
      return;
    }
    setError(null);
    setLoading(true);
    try {
      const data = await getJson("/api/stats/categories", {
        searchParams: { from: fromDate, to: toDate },
      });
      const list = Array.isArray(data) ? data : [];
      const sorted = [...list].sort((a, b) => Number(b.totalRevenue) - Number(a.totalRevenue));
      setStats(sorted);
    } catch (e) {
      setError(e.message || "Không tải được thống kê");
      setStats([]);
    } finally {
      setLoading(false);
    }
  };

  if (selectedCategory) {
    return (
      <CategoryCarDetail
        category={selectedCategory}
        fromDate={fromDate}
        toDate={toDate}
        onBack={() => setSelectedCategory(null)}
      />
    );
  }

  return (
    <div>
      <button type="button" className="btn-secondary" style={{ marginBottom: 12 }} onClick={() => navigate("/reports")}>
        ← Quay lại menu báo cáo
      </button>
      <h2>Thống kê dòng xe theo doanh thu</h2>
      <p className="muted" style={{ marginBottom: 12 }}>
        Dữ liệu tổng hợp từ hợp đồng thuê xe và tiền phạt sau khi khách trả xe (không theo hóa đơn). Kết quả sắp xếp theo tổng doanh thu giảm dần.
      </p>
      {error && <p style={{ color: "#c62828" }}>{error}</p>}

      <div className="search-bar">
        <label>Từ ngày:</label>
        <input type="date" value={fromDate} onChange={(e) => setFromDate(e.target.value)} />
        <label>Đến ngày:</label>
        <input type="date" value={toDate} onChange={(e) => setToDate(e.target.value)} />
        <button type="button" onClick={handleFilter} disabled={loading}>
          {loading ? "Đang tải..." : "Thống kê"}
        </button>
      </div>

      {stats.length > 0 && (
        <table>
          <thead>
            <tr>
              <th>Mã dòng xe</th>
              <th>Tên dòng xe</th>
              <th>Tổng số lượt thuê</th>
              <th>Tổng số ngày thuê</th>
              <th>Tổng doanh thu</th>
              <th>Thao tác</th>
            </tr>
          </thead>
          <tbody>
            {stats.map((cat) => (
              <tr key={cat.categoryId}>
                <td>{cat.categoryId}</td>
                <td>{cat.categoryName}</td>
                <td>{cat.totalRentals}</td>
                <td>{cat.totalRentalDays}</td>
                <td style={{ fontWeight: 600, color: "#2e7d32" }}>{Number(cat.totalRevenue).toLocaleString()} ₫</td>
                <td>
                  <button type="button" onClick={() => setSelectedCategory(cat)}>
                    Xem chi tiết các xe
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
