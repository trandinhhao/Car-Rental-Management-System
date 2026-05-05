package contractrentalservice.control;

import contractrentalservice.control.client.BillingPaymentClient;
import contractrentalservice.control.client.BookingClient;
import contractrentalservice.control.client.CarClient;
import contractrentalservice.control.client.CustomerClient;
import contractrentalservice.control.repository.*;
import contractrentalservice.model.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Hợp đồng thuê: tạo HĐ + rental, đồng bộ booking/đặt cọc, đọc HĐ và giao xe — module 2.2–2.3.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ContractRentalService {

    private final ContractRepository contractRepo;
    private final ContractDetailRepository detailRepo;
    private final RentalRepository rentalRepo;
    private final CollateralRepository collateralRepo;
    private final CarConditionReportRepository reportRepo;

    private final CustomerClient customerClient;
    private final BookingClient bookingClient;
    private final BillingPaymentClient billingPaymentClient;
    private final CarClient carClient;

    /** Tạo hợp đồng CONFIRMED, mỗi dòng xe có một rental kèm theo (cùng CONFIRMED). */
    @Transactional
    public Contract createContract(Contract draft) {

        if (draft.getContractDetails() == null || draft.getContractDetails().isEmpty()) {
            throw new IllegalArgumentException("Hợp đồng phải có ít nhất một dòng xe.");
        }

        // Kiểm tra từng dòng trước khi khởi tạo hợp đồng
        for (ContractDetail detail : draft.getContractDetails()) {
            if (detail.getExpectedPickupDate().isAfter(detail.getExpectedReturnDate())) {
                throw new IllegalArgumentException(
                        "Ngày nhận xe phải trước hoặc bằng ngày trả (xe " + detail.getCarId() + ")"
                );
            }
            if (detailRepo.countActiveOverlapping(detail.getCarId(), detail.getExpectedPickupDate(), detail.getExpectedReturnDate()) != 0) {
                throw new IllegalStateException(
                        "Xe mã " + detail.getCarId() + " đã có hợp đồng thuê trùng khoảng "
                                + detail.getExpectedPickupDate() + " – " + detail.getExpectedReturnDate()
                );
            }
        }

        // Tạo bản ghi hợp đồng
        Contract contract = Contract.builder()
                .createdDate(LocalDateTime.now())
                .status("CONFIRMED")
                .onlineBookingId(draft.getOnlineBookingId())
                .userId(draft.getUserId())
                .depositAmount(draft.getDepositAmount())
                .build();

        // Gọi customer-service: khách không tồn tại thì dừng
        if (customerClient.findCustomerById(draft.getCustomerId()) == null) {
            throw new IllegalArgumentException("CustomerId " + draft.getCustomerId() + " không tồn tại");
        }
        contract.setCustomerId(draft.getCustomerId());

        contract = contractRepo.save(contract);

        // Duyệt lại các dòng: validate xe tồn tại, lưu contract_detail, tính tiền theo ngày, tạo rental gắn detail.
        BigDecimal totalEstimated = BigDecimal.ZERO;
        for (ContractDetail line : draft.getContractDetails()) {

            if (carClient.findCarById(line.getCarId()) == null) {
                throw new IllegalArgumentException("CarId " + line.getCarId() + " không tồn tại");
            }

            ContractDetail detail = ContractDetail.builder()
                    .contract(contract)
                    .carId(line.getCarId())
                    .expectedPickupDate(line.getExpectedPickupDate())
                    .expectedReturnDate(line.getExpectedReturnDate())
                    .pricePerDay(line.getPricePerDay())
                    .build();

            long days = Math.max(1, ChronoUnit.DAYS.between(detail.getExpectedPickupDate(), detail.getExpectedReturnDate()));
            detail.setPlannedDays((int) days);
            detail.setPlannedAmount(detail.getPricePerDay().multiply(BigDecimal.valueOf(days)));

            totalEstimated = totalEstimated.add(detail.getPlannedAmount());
            detail = detailRepo.save(detail);

            // Rental 1–1 với một dòng hợp đồng; trạng thái CONFIRMED cho đến khi giao xe (DELIVERED).
            Rental rental = Rental.builder()
                    .contractDetail(detail)
                    .carId(detail.getCarId())
                    .status("CONFIRMED")
                    .build();
            rentalRepo.save(rental);
        }

        contract.setEstimatedTotalAmount(totalEstimated);

        // TS Thế chấp
        if (draft.getCollaterals() != null) {
            for (Collateral collateral : draft.getCollaterals()) {
                Collateral col = Collateral.builder()
                        .contract(contract)
                        .collateralName(collateral.getCollateralName())
                        .estimatedValue(collateral.getEstimatedValue())
                        .description(collateral.getDescription())
                        .build();
                collateralRepo.save(col);
            }
        }

        // Nếu hợp đồng sinh ra từ đơn đặt online thì cập nhật trạng thái đơn sang CONFIRMED ở booking-service.
        if (contract.getOnlineBookingId() != null) {
            bookingClient.updateBookingStatus(contract.getOnlineBookingId(), "CONFIRMED");
        }

        // Lần save tiếp: ghi nhận estimatedTotal với TS Thế chấp.
        contract = contractRepo.save(contract);

        // Đặt cọc > 0: billing-payment-service tạo invoice + cash payment.
        if (contract.getDepositAmount() != null && contract.getDepositAmount().compareTo(BigDecimal.ZERO) > 0) {
            billingPaymentClient.createInvoiceWithCashPayment(contract.getId(), contract.getDepositAmount());
        }

        return contract;
    }


    public Contract getContractWithDetails(Integer id) {
        Contract contract = contractRepo.findContractById(id);

        List<ContractDetail> details = detailRepo.findByContractId(id);
        contract.setContractDetails(details);

        List<Collateral> collaterals = collateralRepo.findByContractId(id);
        contract.setCollaterals(collaterals);

        return contract;
    }

    /** true khi mọi rental của các dòng hợp đồng đều đã thoát CONFIRMED (vd. DELIVERED = đã giao). */
    public boolean allDeliveryReportsCompleted(Integer contractId) {
        List<ContractDetail> details = detailRepo.findByContractId(contractId);

        for (ContractDetail detail : details) {
            Rental rental = rentalRepo.findByContractDetail_Id(detail.getId());
            if (rental == null || "CONFIRMED".equals(rental.getStatus())) {
                return false;
            }
        }
        return true;
    }

    @Transactional
    public CarConditionReport createDeliveryReport(Integer rentalId, CarConditionReport report) {
        Rental rental = rentalRepo.findById(rentalId).orElse(null);
        if (rental == null) {
            throw new IllegalArgumentException("RentalId " + rentalId + " không tồn tại");
        }
        rental.setStatus("DELIVERED");

        report.setRental(rental);
        report.setReportType("DELIVERY");
        rental.setActualPickupDateTime(LocalDateTime.now());
        rentalRepo.save(rental);

        return reportRepo.save(report);
    }

    public boolean isCarAvailableForPeriod(Integer carId, LocalDate from, LocalDate to) {
        boolean check = detailRepo.countActiveOverlapping(carId, from, to) == 0;
        log.info("Module 2.2: (service) Kiểm tra xe rảnh — carId: {}, từ: {}, đến: {}, còn trống: {}", carId, from, to, check);
        return check;
    }
}
