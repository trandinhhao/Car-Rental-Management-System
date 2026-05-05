import React, { useEffect, useState } from "react";
import { getJson } from "../../api/http.js";
import ContractForm from "./ContractForm";

import { formatDateDdMmYyyy } from "./dateFormat.js";

export default function OnlineBookingDetail({ booking, onBack }) {
  const [showContract, setShowContract] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [detail, setDetail] = useState(null);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      setLoading(true);
      setError(null);
      try {
        const b = await getJson(`/api/bookings/${booking.id}`);
        if (cancelled) return;
        const cust = b.customerId ? await getJson(`/api/customers/${b.customerId}`) : null;
        const lines = [];
        for (const d of b.bookingDetails || []) {
          let carName = "—";
          let licensePlate = "—";
          try {
            const car = await getJson(`/api/cars/${d.carId}`);
            carName = car?.carName ?? carName;
            licensePlate = car?.licensePlate ?? licensePlate;
          } catch {
            /* xe có thể đã xóa */
          }
          lines.push({
            id: d.id,
            carId: d.carId,
            carName,
            licensePlate,
            expectedPickupDate: d.expectedPickupDate,
            expectedReturnDate: d.expectedReturnDate,
            pricePerDay: d.pricePerDay != null ? Number(d.pricePerDay) : 0,
          });
        }
        setDetail({
          id: b.id,
          bookingDate: b.bookingDate,
          status: b.status,
          customerName: cust?.fullName ?? "—",
          phoneNumber: cust?.phoneNumber ?? "",
          cccd: cust?.cccd ?? "",
          email: cust?.email ?? "",
          address: cust?.address ?? "",
          bookingDetails: lines,
        });
      } catch (e) {
        if (!cancelled) setError(e.message || "Không tải chi tiết đơn");
      } finally {
        if (!cancelled) setLoading(false);
      }
    })();
    return () => { cancelled = true; };
  }, [booking.id]);

  if (showContract && detail) {
    const prefilledCars = detail.bookingDetails.map((d) => ({
      id: d.carId,
      carName: d.carName,
      licensePlate: d.licensePlate,
      expectedPickupDate: d.expectedPickupDate,
      expectedReturnDate: d.expectedReturnDate,
      pricePerDay: d.pricePerDay,
    }));
    const prefilledCustomer = {
      id: booking.customerId,
      fullName: detail.customerName,
      phoneNumber: detail.phoneNumber,
      cccd: detail.cccd,
      email: detail.email,
      address: detail.address,
    };
    return (
      <ContractForm
        prefilledCars={prefilledCars}
        prefilledCustomer={prefilledCustomer}
        fromBookingId={detail.id}
        onBack={() => setShowContract(false)}
      />
    );
  }

  if (loading || !detail) {
    return (
      <div>
        <button type="button" className="btn-secondary" onClick={onBack} style={{ marginBottom: 16 }}>← Quay lại</button>
        {error ? <p style={{ color: "#c62828" }}>{error}</p> : <p>Đang tải chi tiết...</p>}
      </div>
    );
  }

  return (
    <div>
      <h2>Chi tiết đơn đặt xe online — #{detail.id}</h2>
      <button type="button" className="btn-secondary" onClick={onBack} style={{ marginBottom: 16 }}>← Quay lại</button>

      <div className="section-box">
        <h3>Thông tin khách hàng</h3>
        <p><b>Họ tên:</b> {detail.customerName}</p>
        <p><b>SĐT:</b> {detail.phoneNumber}</p>
        <p><b>CCCD:</b> {detail.cccd}</p>
        <p><b>Email:</b> {detail.email || "—"}</p>
        <p><b>Địa chỉ:</b> {detail.address || "—"}</p>
      </div>

      <div className="section-box">
        <h3>Danh sách xe đã đặt</h3>
        <table>
          <thead>
            <tr><th>Mã xe</th><th>Tên xe</th><th>Biển số</th><th>Ngày nhận DK</th><th>Ngày trả DK</th><th>Giá/ngày</th></tr>
          </thead>
          <tbody>
            {detail.bookingDetails.map((d) => (
              <tr key={d.id}>
                <td>{d.carId}</td>
                <td>{d.carName}</td>
                <td>{d.licensePlate}</td>
                <td>{formatDateDdMmYyyy(d.expectedPickupDate)}</td>
                <td>{formatDateDdMmYyyy(d.expectedReturnDate)}</td>
                <td>{Number(d.pricePerDay).toLocaleString()} ₫</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <button type="button" className="btn-success" onClick={() => setShowContract(true)} style={{ padding: "10px 24px", fontSize: 15 }}>
        Tạo hợp đồng từ đơn đặt
      </button>
    </div>
  );
}
