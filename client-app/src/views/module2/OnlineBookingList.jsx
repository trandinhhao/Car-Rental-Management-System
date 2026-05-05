import React, { useCallback, useEffect, useState } from "react";
import { getJson } from "../../api/http.js";
import OnlineBookingDetail from "./OnlineBookingDetail";

function formatBookingDate(iso) {
  if (!iso) return "—";
  try {
    return new Date(iso).toLocaleString("vi-VN");
  } catch {
    return String(iso);
  }
}

export default function OnlineBookingList() {
  const [rows, setRows] = useState([]);
  const [filtered, setFiltered] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [searchField, setSearchField] = useState("bookingId");
  const [searchValue, setSearchValue] = useState("");
  const [viewBooking, setViewBooking] = useState(null);

  const load = useCallback(async () => {
    setError(null);
    setLoading(true);
    try {
      const [bookings, customers] = await Promise.all([
        getJson("/api/bookings", { searchParams: { status: "PENDING" } }),
        getJson("/api/customers"),
      ]);
      const bList = Array.isArray(bookings) ? bookings : [];
      const cList = Array.isArray(customers) ? customers : [];
      const byId = Object.fromEntries(cList.map((c) => [c.id, c]));
      const merged = bList.map((b) => {
        const c = byId[b.customerId];
        return {
          ...b,
          customerName: c?.fullName ?? "—",
          phoneNumber: c?.phoneNumber ?? "—",
          cccd: c?.cccd ?? "—",
          email: c?.email ?? "",
          address: c?.address ?? "",
        };
      });
      setRows(merged);
      setFiltered(merged);
    } catch (e) {
      setError(e.message || "Không tải được đơn đặt");
      setRows([]);
      setFiltered([]);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const handleSearch = async () => {
    if (!searchValue.trim()) {
      setFiltered(rows);
      return;
    }
    setError(null);
    setLoading(true);
    try {
      const [list, customers] = await Promise.all([
        getJson("/api/bookings/search", {
          searchParams: { field: searchField, value: searchValue.trim() },
        }),
        getJson("/api/customers"),
      ]);
      const bList = Array.isArray(list) ? list : [];
      const cList = Array.isArray(customers) ? customers : [];
      const byId = Object.fromEntries(cList.map((c) => [c.id, c]));
      const merged = bList.map((b) => {
        const c = byId[b.customerId];
        return {
          ...b,
          customerName: c?.fullName ?? "—",
          phoneNumber: c?.phoneNumber ?? "—",
          cccd: c?.cccd ?? "—",
          email: c?.email ?? "",
          address: c?.address ?? "",
        };
      });
      setFiltered(merged);
    } catch (e) {
      setError(e.message || "Tìm kiếm thất bại");
    } finally {
      setLoading(false);
    }
  };

  if (viewBooking) {
    return <OnlineBookingDetail booking={viewBooking} onBack={() => { setViewBooking(null); load(); }} />;
  }

  return (
    <div>
      <h2>Xử lý đơn đặt xe online</h2>
      {error && <p style={{ color: "#c62828" }}>{error}</p>}
      {loading && <p>Đang tải...</p>}

      <div className="search-bar">
        <select value={searchField} onChange={(e) => setSearchField(e.target.value)}>
          <option value="bookingId">Mã đơn đặt</option>
          <option value="customerName">Tên khách hàng</option>
          <option value="phoneNumber">Số điện thoại</option>
          <option value="cccd">CCCD</option>
        </select>
        <input placeholder="Nhập từ khóa..." value={searchValue} onChange={(e) => setSearchValue(e.target.value)} style={{ width: 220 }} />
        <button type="button" onClick={handleSearch}>Tìm kiếm</button>
      </div>

      <table>
        <thead>
          <tr><th>Mã đơn</th><th>Ngày đặt</th><th>Tên khách hàng</th><th>SĐT</th><th>CCCD</th><th>Trạng thái</th><th>Thao tác</th></tr>
        </thead>
        <tbody>
          {filtered.map((b) => (
            <tr key={b.id}>
              <td>{b.id}</td>
              <td>{formatBookingDate(b.bookingDate)}</td>
              <td>{b.customerName}</td>
              <td>{b.phoneNumber}</td>
              <td>{b.cccd}</td>
              <td><span className="badge badge-orange">{b.status}</span></td>
              <td><button type="button" onClick={() => setViewBooking(b)}>Xem chi tiết đơn đặt</button></td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
