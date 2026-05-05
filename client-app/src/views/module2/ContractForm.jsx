import React, { useState } from "react";
import { getJson, postJson } from "../../api/http.js";

export default function ContractForm({ prefilledCars, prefilledCustomer, fromBookingId, onBack }) {
  const [customer, setCustomer] = useState(
    prefilledCustomer ? { ...prefilledCustomer, id: prefilledCustomer.id } : null,
  );
  const [cars] = useState(prefilledCars || []);
  const [collaterals, setCollaterals] = useState([]);
  const [depositAmount, setDepositAmount] = useState("");
  const [customerSearch, setCustomerSearch] = useState("");
  const [openCustomerForm, setOpenCustomerForm] = useState(false);
  const [openCollateralForm, setOpenCollateralForm] = useState(false);
  const [contractCreated, setContractCreated] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [newCustomerData, setNewCustomerData] = useState({ fullName: "", phoneNumber: "", cccd: "", email: "", address: "" });
  const [collateralData, setCollateralData] = useState({ collateralName: "", estimatedValue: "", description: "" });

  const handleSearchCustomer = async () => {
    const q = customerSearch.trim();
    if (!q) {
      alert("Nhập SĐT hoặc CCCD");
      return;
    }
    try {
      const byPhone = await getJson("/api/customers/search", { searchParams: { field: "phoneNumber", value: q } });
      if (Array.isArray(byPhone) && byPhone.length > 0) {
        setCustomer({ ...byPhone[0] });
        return;
      }
      const byCccd = await getJson("/api/customers/search", { searchParams: { field: "cccd", value: q } });
      if (Array.isArray(byCccd) && byCccd.length > 0) {
        setCustomer({ ...byCccd[0] });
        return;
      }
      alert("Không tìm thấy khách hàng. Bạn có thể thêm mới.");
    } catch (e) {
      alert(e.message || "Tìm kiếm thất bại");
    }
  };

  const handleAddCustomer = async () => {
    if (!newCustomerData.fullName || !newCustomerData.phoneNumber || !newCustomerData.cccd) {
      alert("Điền đầy đủ thông tin bắt buộc");
      return;
    }
    try {
      const created = await postJson("/api/customers", {
        fullName: newCustomerData.fullName,
        phoneNumber: newCustomerData.phoneNumber,
        cccd: newCustomerData.cccd,
        email: newCustomerData.email || null,
        address: newCustomerData.address || null,
      });
      setCustomer(created);
      setOpenCustomerForm(false);
      alert("Đã thêm khách hàng mới");
    } catch (e) {
      alert(e.message || "Không tạo được khách hàng");
    }
  };

  const handleAddCollateral = () => {
    if (!collateralData.collateralName || !collateralData.estimatedValue) { alert("Điền tên và giá trị tài sản"); return; }
    setCollaterals([...collaterals, { ...collateralData, id: Date.now() }]);
    setCollateralData({ collateralName: "", estimatedValue: "", description: "" });
    setOpenCollateralForm(false);
  };

  const validate = () => {
    if (!customer?.id) { alert("Chọn khách hàng"); return false; }
    if (cars.length === 0) { alert("Không có xe"); return false; }
    if (collaterals.length === 0) { alert("Thêm ít nhất một tài sản đảm bảo"); return false; }
    if (depositAmount === "" || Number.isNaN(Number(depositAmount))) { alert("Nhập tiền cọc"); return false; }
    return true;
  };

  const estimatedTotal = cars.reduce((sum, car) => {
    const days = Math.max(1, Math.ceil((new Date(car.expectedReturnDate) - new Date(car.expectedPickupDate)) / 86400000));
    return sum + Number(car.pricePerDay) * days;
  }, 0);

  const handleConfirmContract = async () => {
    if (!validate()) return;
    setSubmitting(true);
    try {
      await postJson("/api/contracts", {
        customerId: customer.id,
        userId: 1,
        onlineBookingId: fromBookingId ?? null,
        depositAmount: Number(depositAmount),
        cars: cars.map((car) => ({
          carId: car.id,
          expectedPickupDate: car.expectedPickupDate,
          expectedReturnDate: car.expectedReturnDate,
          pricePerDay: Number(car.pricePerDay),
        })),
        collaterals: collaterals.map((c) => ({
          collateralName: c.collateralName,
          estimatedValue: Number(c.estimatedValue),
          description: c.description || "",
        })),
      });
      setContractCreated(true);
      alert("Tạo hợp đồng thành công");
    } catch (e) {
      alert(e.message || "Tạo hợp đồng thất bại");
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div>
      <h2>{fromBookingId ? `Tạo hợp đồng từ đơn đặt #${fromBookingId}` : "Tạo hợp đồng thuê xe tại chỗ"}</h2>
      <button type="button" className="btn-secondary" onClick={onBack} style={{ marginBottom: 16 }}>← Quay lại</button>

      <div className="section-box">
        <h3>Thông tin khách hàng</h3>
        {!customer ? (
          <div>
            <div className="search-bar">
              <input placeholder="Nhập SĐT hoặc CCCD..." value={customerSearch} onChange={(e) => setCustomerSearch(e.target.value)} style={{ width: 240 }} />
              <button type="button" onClick={handleSearchCustomer}>Tìm kiếm khách hàng</button>
              <button type="button" className="btn-success" onClick={() => setOpenCustomerForm(true)}>+ Thêm mới khách hàng</button>
            </div>
          </div>
        ) : (
          <div>
            <p><b>Họ tên:</b> {customer.fullName}</p>
            <p><b>SĐT:</b> {customer.phoneNumber}</p>
            <p><b>CCCD:</b> {customer.cccd}</p>
            <p><b>Email:</b> {customer.email || "—"}</p>
            <p><b>Địa chỉ:</b> {customer.address || "—"}</p>
            {!prefilledCustomer && <button type="button" className="btn-secondary" onClick={() => setCustomer(null)} style={{ marginTop: 8 }}>Đổi khách hàng</button>}
          </div>
        )}
      </div>

      {openCustomerForm && (
        <div className="dialog-overlay" onClick={() => setOpenCustomerForm(false)}>
          <div className="dialog" onClick={(e) => e.stopPropagation()}>
            <h3>Thêm mới khách hàng</h3>
            <div className="form-group"><label>Họ tên: *</label><input value={newCustomerData.fullName} onChange={(e) => setNewCustomerData({ ...newCustomerData, fullName: e.target.value })} /></div>
            <div className="form-group"><label>SĐT: *</label><input value={newCustomerData.phoneNumber} onChange={(e) => setNewCustomerData({ ...newCustomerData, phoneNumber: e.target.value })} /></div>
            <div className="form-group"><label>CCCD: *</label><input value={newCustomerData.cccd} onChange={(e) => setNewCustomerData({ ...newCustomerData, cccd: e.target.value })} /></div>
            <div className="form-group"><label>Email:</label><input value={newCustomerData.email} onChange={(e) => setNewCustomerData({ ...newCustomerData, email: e.target.value })} /></div>
            <div className="form-group"><label>Địa chỉ:</label><input value={newCustomerData.address} onChange={(e) => setNewCustomerData({ ...newCustomerData, address: e.target.value })} /></div>
            <div className="form-actions"><button type="button" className="btn-success" onClick={handleAddCustomer}>Lưu khách hàng</button><button type="button" className="btn-secondary" onClick={() => setOpenCustomerForm(false)}>Hủy</button></div>
          </div>
        </div>
      )}

      <div className="section-box">
        <h3>Danh sách xe thuê</h3>
        <table>
          <thead><tr><th>Mã xe</th><th>Tên xe</th><th>Biển số</th><th>Ngày nhận DK</th><th>Ngày trả DK</th><th>Giá/ngày</th><th>Số ngày</th><th>Thành tiền</th></tr></thead>
          <tbody>
            {cars.map((car) => {
              const days = Math.max(1, Math.ceil((new Date(car.expectedReturnDate) - new Date(car.expectedPickupDate)) / 86400000));
              return (
                <tr key={car.id}>
                  <td>{car.id}</td><td>{car.carName}</td><td>{car.licensePlate}</td>
                  <td>{car.expectedPickupDate}</td><td>{car.expectedReturnDate}</td>
                  <td>{Number(car.pricePerDay).toLocaleString()} ₫</td><td>{days}</td>
                  <td>{(Number(car.pricePerDay) * days).toLocaleString()} ₫</td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>

      <div className="section-box">
        <h3>Tài sản đảm bảo</h3>
        <button type="button" className="btn-success" onClick={() => setOpenCollateralForm(true)} style={{ marginBottom: 8 }}>+ Thêm tài sản đảm bảo</button>
        {collaterals.length > 0 && (
          <table>
            <thead><tr><th>Tên tài sản</th><th>Giá trị ước tính</th><th>Mô tả</th><th>Thao tác</th></tr></thead>
            <tbody>
              {collaterals.map((col) => (
                <tr key={col.id}>
                  <td>{col.collateralName}</td><td>{Number(col.estimatedValue).toLocaleString()} ₫</td><td>{col.description}</td>
                  <td><button type="button" className="btn-danger" onClick={() => setCollaterals(collaterals.filter((c) => c.id !== col.id))}>Xóa</button></td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      {openCollateralForm && (
        <div className="dialog-overlay" onClick={() => setOpenCollateralForm(false)}>
          <div className="dialog" onClick={(e) => e.stopPropagation()}>
            <h3>Thêm tài sản đảm bảo</h3>
            <div className="form-group"><label>Tên tài sản: *</label><input value={collateralData.collateralName} onChange={(e) => setCollateralData({ ...collateralData, collateralName: e.target.value })} /></div>
            <div className="form-group"><label>Giá trị ước tính: *</label><input type="number" value={collateralData.estimatedValue} onChange={(e) => setCollateralData({ ...collateralData, estimatedValue: e.target.value })} /></div>
            <div className="form-group"><label>Mô tả:</label><textarea value={collateralData.description} onChange={(e) => setCollateralData({ ...collateralData, description: e.target.value })} /></div>
            <div className="form-actions"><button type="button" className="btn-success" onClick={handleAddCollateral}>Thêm</button><button type="button" className="btn-secondary" onClick={() => setOpenCollateralForm(false)}>Hủy</button></div>
          </div>
        </div>
      )}

      <div className="section-box">
        <h3>Tiền cọc</h3>
        <div className="form-group"><label>Số tiền cọc: *</label><input type="number" value={depositAmount} onChange={(e) => setDepositAmount(e.target.value)} style={{ width: 240 }} /></div>
      </div>

      <div className="summary-box">
        <h3 style={{ color: "#2e7d32" }}>Tổng hợp hợp đồng</h3>
        <p><b>Tổng tiền hợp đồng:</b> {estimatedTotal.toLocaleString()} ₫</p>
        <p><b>Số tiền đã cọc:</b> {(parseFloat(depositAmount) || 0).toLocaleString()} ₫</p>
        <p><b>Số tiền còn lại:</b> {(estimatedTotal - (parseFloat(depositAmount) || 0)).toLocaleString()} ₫</p>
      </div>

      <div className="form-actions">
        <button type="button" className="btn-success" disabled={submitting} onClick={handleConfirmContract} style={{ padding: "10px 24px", fontSize: 15 }}>
          Xác nhận hợp đồng
        </button>
        {contractCreated && <button type="button" className="btn-warning" onClick={() => window.print()} style={{ padding: "10px 24px", fontSize: 15 }}>In hợp đồng</button>}
      </div>
    </div>
  );
}
