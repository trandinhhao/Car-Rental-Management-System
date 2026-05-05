import React from "react";
import { BrowserRouter, Routes, Route, NavLink, Navigate } from "react-router-dom";
import CarManagement from "./views/module1/CarManagement";
import OnlineBookingList from "./views/module2/OnlineBookingList";
import WalkInRental from "./views/module2/WalkInRental";
import CarDelivery from "./views/module2/CarDelivery";
import ManagerMain from "./views/module3/ManagerMain";
import ReportsMenu from "./views/module3/ReportsMenu";
import CategoryRevenueStats from "./views/module3/CategoryRevenueStats";

export default function App() {
  return (
    <BrowserRouter>
      <div className="app-layout">
        <nav className="sidebar">
          <h2>Hệ thống Quản lý Cho thuê Xe</h2>

          <div className="module-group">
            <div className="module-title">Module 1 — Quản lý xe</div>
            <NavLink to="/car-management">Quản lý thông tin xe</NavLink>
          </div>

          <div className="module-group">
            <div className="module-title">Module 2 — Thuê xe</div>
            <NavLink to="/online-booking">Xử lý đơn đặt online</NavLink>
            <NavLink to="/walk-in-rental">Thuê xe tại chỗ</NavLink>
            <NavLink to="/car-delivery">Giao xe</NavLink>
          </div>

          <div className="module-group">
            <div className="module-title">Module 3 — Quản lý &amp; báo cáo</div>
            <NavLink to="/manager">Giao diện quản lý</NavLink>
            <NavLink to="/reports">Xem báo cáo thống kê</NavLink>
            <NavLink to="/reports/category-revenue">Thống kê dòng xe theo DT</NavLink>
          </div>
        </nav>

        <main className="main-content">
          <Routes>
            <Route path="/" element={<Navigate to="/car-management" replace />} />
            <Route path="/car-management" element={<CarManagement />} />
            <Route path="/online-booking" element={<OnlineBookingList />} />
            <Route path="/walk-in-rental" element={<WalkInRental />} />
            <Route path="/car-delivery" element={<CarDelivery />} />
            <Route path="/manager" element={<ManagerMain />} />
            <Route path="/reports" element={<ReportsMenu />} />
            <Route path="/reports/category-revenue" element={<CategoryRevenueStats />} />
          </Routes>
        </main>
      </div>
    </BrowserRouter>
  );
}
