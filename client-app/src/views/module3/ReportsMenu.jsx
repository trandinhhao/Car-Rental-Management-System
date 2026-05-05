import React from "react";
import { useNavigate } from "react-router-dom";

export default function ReportsMenu() {
  const navigate = useNavigate();

  const items = [
    { label: "Thống kê khách hàng theo doanh thu", path: null },
    { label: "Thống kê dòng xe theo doanh thu", path: "/reports/category-revenue" },
    { label: "Thống kê đối tác theo doanh thu", path: null },
    { label: "Thống kê doanh thu theo tháng/quý/năm", path: null },
  ];

  return (
    <div>
      <h2>Menu — Báo cáo thống kê</h2>
      <p className="muted" style={{ marginBottom: 16 }}>
        Chọn loại báo cáo cần xem.
      </p>
      <ul className="reports-menu-list">
        {items.map((it) => (
          <li key={it.label}>
            {it.path ? (
              <button type="button" className="link-like" onClick={() => navigate(it.path)}>
                {it.label}
              </button>
            ) : (
              <span className="reports-placeholder">{it.label} <small>(demo)</small></span>
            )}
          </li>
        ))}
      </ul>
      <button type="button" className="btn-secondary" style={{ marginTop: 16 }} onClick={() => navigate("/manager")}>
        ← Quay lại giao diện quản lý
      </button>
    </div>
  );
}
