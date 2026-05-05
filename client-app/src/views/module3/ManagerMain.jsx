import React from "react";
import { useNavigate } from "react-router-dom";

export default function ManagerMain() {
  const navigate = useNavigate();

  const items = [
    { label: "Quản lý thông tin khách hàng", disabled: true },
    { label: "Quản lý thông tin xe", disabled: true },
    { label: "Quản lý dòng xe", disabled: true },
    { label: "Quản lý lỗi hỏng – phạt", disabled: true },
    { label: "Quản lý tài sản đảm bảo", disabled: true },
    { label: "Xem báo cáo thống kê", disabled: false, to: "/reports" },
  ];

  return (
    <div>
      <h2>Giao diện chính — Quản lý</h2>
      <p className="muted" style={{ marginBottom: 20 }}>
        Chọn chức năng (demo: chỉ &quot;Xem báo cáo thống kê&quot; được mở).
      </p>
      <div className="manager-menu-grid">
        {items.map((it) => (
          <button
            key={it.label}
            type="button"
            className={it.disabled ? "manager-tile disabled" : "manager-tile"}
            disabled={it.disabled}
            onClick={() => !it.disabled && it.to && navigate(it.to)}
          >
            {it.label}
          </button>
        ))}
      </div>
    </div>
  );
}
