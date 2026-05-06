import React from "react";
import { BrowserRouter, Routes, Route, NavLink, Navigate } from "react-router-dom";
import CarManagement from "./views/module1/CarManagement";
import OnlineBookingList from "./views/module2/OnlineBookingList";
import WalkInRental from "./views/module2/WalkInRental";
import CarDelivery from "./views/module2/CarDelivery";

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
            <div className="module-title">Module 2 — Nhận xe/thuê xe tại chỗ</div>
            <NavLink to="/online-booking">Xử lý đơn đặt online</NavLink>
            <NavLink to="/walk-in-rental">Thuê xe tại chỗ</NavLink>
            <NavLink to="/car-delivery">Giao xe</NavLink>
          </div>

        </nav>

        <main className="main-content">
          <Routes>
            <Route path="/" element={<Navigate to="/car-management" replace />} />
            <Route path="/car-management" element={<CarManagement />} />
            <Route path="/online-booking" element={<OnlineBookingList />} />
            <Route path="/walk-in-rental" element={<WalkInRental />} />
            <Route path="/car-delivery" element={<CarDelivery />} />
          </Routes>
        </main>
      </div>
    </BrowserRouter>
  );
}
