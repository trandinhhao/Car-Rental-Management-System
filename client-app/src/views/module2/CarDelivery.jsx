import React, { useEffect, useState } from "react";
import { getJson, postJson } from "../../api/http.js";
import { formatDateDdMmYyyy } from "./dateFormat.js";
import { formatLicensePlateForDisplay } from "./walkInCarHelpers.js";

function formatDateTimeDisplay(v) {
  if (v == null || v === "") return "—";
  try {
    const d = new Date(v);
    if (Number.isNaN(d.getTime())) return String(v);
    return d.toLocaleString("vi-VN");
  } catch {
    return String(v);
  }
}

function getLatestDeliveryReport(rental) {
  if (!rental || !Array.isArray(rental.reports) || rental.reports.length === 0) return null;
  const deliveryReports = rental.reports.filter((r) => r?.reportType === "DELIVERY");
  if (deliveryReports.length > 0) return deliveryReports[deliveryReports.length - 1];
  return rental.reports[rental.reports.length - 1];
}

export default function CarDelivery() {
  const [contractIdInput, setContractIdInput] = useState("");
  const [contract, setContract] = useState(null);
  const [deliveryAllDone, setDeliveryAllDone] = useState(null);
  const [loading, setLoading] = useState(false);
  const [openReportForm, setOpenReportForm] = useState(false);
  const [openViewReport, setOpenViewReport] = useState(false);
  const [selectedDetail, setSelectedDetail] = useState(null);
  const [reportData, setReportData] = useState({ fuelLevel: "", currentKm: "", exteriorCondition: "", interiorCondition: "", note: "" });
  const [submittingReport, setSubmittingReport] = useState(false);

  const loadContractById = async (numId, { showAlertWhenNotFound = true } = {}) => {
    if (Number.isNaN(numId)) {
      if (showAlertWhenNotFound) {
        alert("Mã hợp đồng phải là số (ví dụ 1, 2, ...)");
      }
      return;
    }
    setLoading(true);
    setDeliveryAllDone(null);
    try {
      const c = await getJson(`/api/contracts/${numId}`);
      let allDone = null;
      try {
        allDone = await getJson(`/api/contracts/${numId}/delivery-status`);
      } catch {
        allDone = null;
      }
      setDeliveryAllDone(allDone);

      const cust = c.customerId ? await getJson(`/api/customers/${c.customerId}`) : null;
      const details = [];
      for (const d of c.contractDetails || []) {
        let carName = "—";
        let licensePlateRaw = "—";
        try {
          const car = await getJson(`/api/cars/${d.carId}`);
          carName = car?.carName ?? carName;
          licensePlateRaw = car?.licensePlate ?? licensePlateRaw;
        } catch {
          /* ignore */
        }
        const rental = d.rental;
        const delivered = rental?.status === "DELIVERED";
        const latestReport = getLatestDeliveryReport(rental);
        details.push({
          contractDetailId: d.id,
          carId: d.carId,
          carName,
          licensePlate: formatLicensePlateForDisplay(licensePlateRaw === "—" ? "" : licensePlateRaw),
          expectedPickupDate: d.expectedPickupDate,
          expectedReturnDate: d.expectedReturnDate,
          rentalId: rental?.id,
          reportCompleted: delivered,
          rentalStatus: rental?.status,
          actualPickupDate: rental?.actualPickupDate,
          report: latestReport,
        });
      }
      setContract({
        id: c.id,
        status: c.status,
        customerName: cust?.fullName ?? "—",
        phoneNumber: cust?.phoneNumber ?? "—",
        cccd: cust?.cccd ?? "—",
        contractDetails: details,
      });
    } catch {
      if (showAlertWhenNotFound) {
        alert("Không tìm thấy hợp đồng với mã đã nhập. Vui lòng kiểm tra lại mã hợp đồng.");
      }
      setContract(null);
      setDeliveryAllDone(null);
    } finally {
      setLoading(false);
    }
  };

  const loadContract = async () => {
    const id = contractIdInput.trim();
    if (!id) {
      alert("Nhập mã hợp đồng (số ID)");
      return;
    }
    const numId = Number(id);
    await loadContractById(numId);
  };

  useEffect(() => {
    const params = new URLSearchParams(window.location.search);
    const prefilledId = params.get("contractId");
    if (!prefilledId) return;
    setContractIdInput(prefilledId);
    const numId = Number(prefilledId);
    if (!Number.isNaN(numId)) {
      loadContractById(numId, { showAlertWhenNotFound: false });
    }
  }, []);

  const handleOpenReportForm = (detail) => {
    if (detail.reportCompleted || !detail.rentalId) return;
    setSelectedDetail(detail);
    setReportData({ fuelLevel: "", currentKm: "", exteriorCondition: "", interiorCondition: "", note: "" });
    setOpenReportForm(true);
  };

  const handleOpenViewReport = (detail) => {
    if (!detail.reportCompleted) return;
    setSelectedDetail(detail);
    setOpenViewReport(true);
  };

  const validateReport = () => {
    if (!reportData.fuelLevel || !reportData.currentKm || !reportData.exteriorCondition || !reportData.interiorCondition) {
      alert("Điền đầy đủ thông tin biên bản");
      return false;
    }
    return true;
  };

  const handleConfirmReport = async () => {
    if (!validateReport() || !selectedDetail?.rentalId) return;
    setSubmittingReport(true);
    try {
      const createdReport = await postJson(`/api/rentals/${selectedDetail.rentalId}/condition-reports`, {
        fuelLevel: reportData.fuelLevel,
        currentKm: Number(reportData.currentKm),
        exteriorCondition: reportData.exteriorCondition,
        interiorCondition: reportData.interiorCondition,
        note: reportData.note || "",
      });
      setOpenReportForm(false);
      alert("Lập biên bản giao xe thành công");
      setSelectedDetail((prev) =>
        prev
          ? {
              ...prev,
              reportCompleted: true,
              rentalStatus: "DELIVERED",
              report: createdReport,
            }
          : prev
      );
      setOpenViewReport(true);
      const id = contractIdInput.trim();
      const numId = Number(id);
      if (!Number.isNaN(numId)) {
        await loadContractById(numId, { showAlertWhenNotFound: false });
      } else if (contract?.id != null) {
        await loadContractById(contract.id, { showAlertWhenNotFound: false });
      }
    } catch (e) {
      alert(e.message || "Gửi biên bản thất bại");
    } finally {
      setSubmittingReport(false);
    }
  };

  return (
    <div>
      <h2>Giao xe</h2>
      <p className="muted" style={{ marginBottom: 12 }}>
        Nhập <b>ID hợp đồng</b> (số, ví dụ 1, 2…).
      </p>

      <div className="search-bar">
        <input
          placeholder="ID hợp đồng (ví dụ: 1)"
          value={contractIdInput}
          onChange={(e) => setContractIdInput(e.target.value)}
          style={{ width: 240 }}
        />
        <button type="button" onClick={loadContract} disabled={loading}>
          {loading ? "Đang tải..." : "Kiểm tra"}
        </button>
      </div>

      {contract && (
        <>
          <div className="section-box">
            <h3>Thông tin hợp đồng</h3>
            <p><b>Mã hợp đồng (ID):</b> {contract.id}</p>
            <p><b>Trạng thái:</b> <span className="badge badge-blue">{contract.status}</span></p>
            {deliveryAllDone === true && (
              <p style={{ marginTop: 8 }}>
                <b>Đã giao đủ xe trong hợp đồng:</b>{" "}
                <span className="badge badge-green">Có</span>
              </p>
            )}
            {deliveryAllDone === false && (
              <p style={{ marginTop: 8 }}>
                <b>Đã giao đủ xe trong hợp đồng:</b>{" "}
                <span className="badge badge-orange">Chưa</span>
              </p>
            )}
            {deliveryAllDone == null && (
              <p style={{ marginTop: 8 }} className="muted">
                <b>Đã giao đủ xe trong hợp đồng:</b> Không xác định (kiểm tra lại API).
              </p>
            )}
            <hr style={{ margin: "8px 0" }} />
            <p><b>Khách hàng:</b> {contract.customerName}</p>
            <p><b>SĐT:</b> {contract.phoneNumber}</p>
            <p><b>CCCD:</b> {contract.cccd}</p>
          </div>

          <div className="section-box">
            <h3>Danh sách xe trong hợp đồng</h3>
            <table>
              <thead>
                <tr>
                  <th>Mã xe</th>
                  <th>Tên xe</th>
                  <th>Biển số</th>
                  <th>Nhận DK</th>
                  <th>Trả DK</th>
                  <th>Biên bản giao xe</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {contract.contractDetails.map((d) => (
                  <tr key={d.contractDetailId}>
                    <td>{d.carId}</td>
                    <td>{d.carName}</td>
                    <td>{d.licensePlate}</td>
                    <td>{formatDateDdMmYyyy(d.expectedPickupDate)}</td>
                    <td>{formatDateDdMmYyyy(d.expectedReturnDate)}</td>
                    <td>
                      <span className={`badge ${d.reportCompleted ? "badge-green" : "badge-red"}`}>
                        {d.reportCompleted ? "Đã lập" : "Chưa lập"}
                      </span>
                    </td>
                    <td>
                      {!d.reportCompleted ? (
                        <button
                          type="button"
                          onClick={() => handleOpenReportForm(d)}
                          disabled={!d.rentalId}
                        >
                          Lập biên bản giao xe
                        </button>
                      ) : (
                        <button
                          type="button"
                          className="btn-warning"
                          onClick={() => handleOpenViewReport(d)}
                        >
                          Xem biên bản giao xe
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}

      {openReportForm && (
        <div className="dialog-overlay" onClick={() => setOpenReportForm(false)}>
          <div className="dialog" onClick={(e) => e.stopPropagation()}>
            <h3>Biên bản giao xe — {selectedDetail?.carName}</h3>
            <div className="form-group">
              <label>Mức xăng hiện tại: *</label>
              <select value={reportData.fuelLevel} onChange={(e) => setReportData({ ...reportData, fuelLevel: e.target.value })}>
                <option value="">-- Chọn --</option>
                <option value="FULL">Đầy bình</option>
                <option value="3/4">3/4 bình</option>
                <option value="1/2">1/2 bình</option>
                <option value="1/4">1/4 bình</option>
                <option value="EMPTY">Gần hết</option>
              </select>
            </div>
            <div className="form-group">
              <label>Số km hiện tại: *</label>
              <input type="number" value={reportData.currentKm} onChange={(e) => setReportData({ ...reportData, currentKm: e.target.value })} />
            </div>
            <div className="form-group">
              <label>Tình trạng ngoại thất: *</label>
              <textarea value={reportData.exteriorCondition} onChange={(e) => setReportData({ ...reportData, exteriorCondition: e.target.value })} />
            </div>
            <div className="form-group">
              <label>Tình trạng nội thất: *</label>
              <textarea value={reportData.interiorCondition} onChange={(e) => setReportData({ ...reportData, interiorCondition: e.target.value })} />
            </div>
            <div className="form-group">
              <label>Ghi chú:</label>
              <textarea value={reportData.note} onChange={(e) => setReportData({ ...reportData, note: e.target.value })} />
            </div>
            <div className="form-actions">
              <button type="button" className="btn-success" disabled={submittingReport} onClick={handleConfirmReport}>
                Xác nhận biên bản
              </button>
              <button type="button" className="btn-secondary" onClick={() => setOpenReportForm(false)}>
                Hủy
              </button>
            </div>
          </div>
        </div>
      )}

      {openViewReport && selectedDetail?.reportCompleted && (
        <div className="dialog-overlay" onClick={() => setOpenViewReport(false)}>
          <div className="dialog" onClick={(e) => e.stopPropagation()}>
            <h3>Biên bản giao xe — {selectedDetail.carName}</h3>
            <p><b>Biển số:</b> {selectedDetail.licensePlate}</p>
            <p><b>Trạng thái thuê:</b> <span className="badge badge-green">{selectedDetail.rentalStatus || "DELIVERED"}</span></p>
            <p><b>Thời điểm giao xe (ghi nhận):</b> {formatDateTimeDisplay(selectedDetail.actualPickupDate)}</p>
            <hr style={{ margin: "10px 0" }} />
            <p><b>Mức xăng hiện tại:</b> {selectedDetail.report?.fuelLevel || "—"}</p>
            <p><b>Số km hiện tại:</b> {selectedDetail.report?.currentKm ?? "—"}</p>
            <p><b>Tình trạng ngoại thất:</b> {selectedDetail.report?.exteriorCondition || "—"}</p>
            <p><b>Tình trạng nội thất:</b> {selectedDetail.report?.interiorCondition || "—"}</p>
            <p><b>Ghi chú:</b> {selectedDetail.report?.note || "—"}</p>
            <div className="form-actions">
              <button type="button" className="btn-secondary" onClick={() => setOpenViewReport(false)}>
                Đóng
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
