import React, { useEffect, useState } from "react";
import { getJson } from "../../api/http.js";

function formatDt(v) {
  if (v == null) return "—";
  try {
    return new Date(v).toLocaleString("vi-VN");
  } catch {
    return String(v);
  }
}

export default function CarRentalHistory({ car, fromDate, toDate, onBack }) {
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      if (!car?.carId || !fromDate || !toDate) {
        setRows([]);
        setLoading(false);
        return;
      }
      setLoading(true);
      setError(null);
      try {
        const raw = await getJson(`/api/stats/cars/${car.carId}/history`, {
          searchParams: { from: fromDate, to: toDate },
        });
        const list = Array.isArray(raw) ? raw : [];
        const customers = await getJson("/api/customers");
        const byId = Object.fromEntries((Array.isArray(customers) ? customers : []).map((c) => [c.id, c]));
        const mapped = list.map((r) => {
          const cid = r.customerId;
          const name = cid != null ? (byId[cid]?.fullName ?? `KH #${cid}`) : "—";
          const totalAmt = Number(r.totalAmount ?? 0);
          const pen = Number(r.penaltyAmount ?? 0);
          const rid = r.rentalId ?? r.id;
          return {
            rentalId: rid,
            contractId: r.contractId,
            customerName: name,
            actualPickupDate: r.actualPickupDate,
            actualReturnDate: r.actualReturnDate,
            pricePerDay: r.pricePerDay != null ? Number(r.pricePerDay) : 0,
            penaltyAmount: pen,
            totalPayment: totalAmt + pen,
          };
        }).sort((a, b) => new Date(a.actualPickupDate) - new Date(b.actualPickupDate));
        if (!cancelled) setRows(mapped);
      } catch (e) {
        if (!cancelled) {
          setError(e.message || "Không tải lịch sử");
          setRows([]);
        }
      } finally {
        if (!cancelled) setLoading(false);
      }
    })();
    return () => { cancelled = true; };
  }, [car?.carId, fromDate, toDate]);

  return (
    <div>
      <h2>Lịch sử thuê — {car.carName} ({car.licensePlate})</h2>
      <p className="muted" style={{ marginBottom: 12 }}>
        Khoảng thời gian: {fromDate || "—"} → {toDate || "—"}.
      </p>
      <button type="button" className="btn-secondary" onClick={onBack} style={{ marginBottom: 16 }}>
        ← Quay lại danh sách xe
      </button>
      {loading && <p>Đang tải...</p>}
      {error && <p style={{ color: "#c62828" }}>{error}</p>}

      {!loading && (
        <table>
          <thead>
            <tr>
              <th>Mã hợp đồng</th>
              <th>Tên khách hàng</th>
              <th>Ngày nhận xe</th>
              <th>Ngày trả xe</th>
              <th>Đơn giá thuê</th>
              <th>Tiền phạt</th>
              <th>Tổng tiền thanh toán</th>
            </tr>
          </thead>
          <tbody>
            {rows.map((r) => (
              <tr key={r.rentalId ?? r.contractId}>
                <td>{r.contractId}</td>
                <td>{r.customerName}</td>
                <td>{formatDt(r.actualPickupDate)}</td>
                <td>{formatDt(r.actualReturnDate)}</td>
                <td>{r.pricePerDay.toLocaleString()} ₫</td>
                <td style={{ color: r.penaltyAmount > 0 ? "#c62828" : "inherit" }}>{r.penaltyAmount.toLocaleString()} ₫</td>
                <td style={{ fontWeight: 600 }}>{r.totalPayment.toLocaleString()} ₫</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
