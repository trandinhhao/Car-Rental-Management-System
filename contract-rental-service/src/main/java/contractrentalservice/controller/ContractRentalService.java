package contractrentalservice.controller;

import contractrentalservice.controller.client.BillingPaymentClient;
import contractrentalservice.controller.client.BookingClient;
import contractrentalservice.controller.client.CarClient;
import contractrentalservice.controller.client.CustomerClient;
import contractrentalservice.controller.repository.*;
import contractrentalservice.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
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

    @Transactional
    public Contract createContract(Contract draft) {

        for (ContractDetail detail : draft.getContractDetails()) {
            if (detail.getExpectedPickupDate().isAfter(detail.getExpectedReturnDate())) {
                throw new IllegalArgumentException(
                        "Ngày nhận xe phải trước hoặc bằng ngày trả (xe " + detail.getCarId() + ")"
                );
            }
            if (detailRepo.countActiveOverlapping(detail.getCarId(), detail.getExpectedPickupDate(), detail.getExpectedReturnDate()) != 0)

            if (!isCarAvailableForPeriod(detail.getCarId(), detail.getExpectedPickupDate(), detail.getExpectedReturnDate())) {
                throw new IllegalStateException(
                        "Xe mã " + detail.getCarId() + " đã có hợp đồng thuê trùng khoảng "
                                + detail.getExpectedPickupDate() + " – " + detail.getExpectedReturnDate()
                );
            }
        }

        Contract contract = Contract.builder()
                .createdDate(LocalDateTime.now())
                .status("CONFIRMED")
                .onlineBookingId(draft.getOnlineBookingId())
                .depositAmount(draft.getDepositAmount())
                .build();

        // check customer exists
        if (customerClient.findCustomerById(draft.getCustomerId()) == null) {
            throw new IllegalArgumentException("CustomerId " + contract.getCustomerId() + " không tồn tại");
        }
        contract.setCustomerId(draft.getCustomerId());

        //check user exists
        if (customerClient.findCustomerById(draft.getUserId()) == null) {
            throw new IllegalArgumentException("UserId " + contract.getUserId() + " không tồn tại");
        }
        contract.setUserId(draft.getUserId());
        contract = contractRepo.save(contract);

        BigDecimal totalEstimated = BigDecimal.ZERO;

        // Tạo ContractDetail + Rental cho từng dòng xe trong hợp đồng
        for (ContractDetail line : draft.getContractDetails()) {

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

            // Tao Rental lien ket voi ContractDetail
            Rental rental = Rental.builder()
                    .contractDetail(detail)
                    .carId(detail.getCarId())
                    .status("CONFIRMED")
                    .build();
            rentalRepo.save(rental);
        }
        contract.setEstimatedTotalAmount(totalEstimated);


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

        // neu co onlinebooking tu truoc thi cap nhat trang thai booking sang CONFIRM
        if (contract.getOnlineBookingId() != null) {
            bookingClient.updateBookingStatus(contract.getOnlineBookingId(), "CONFIRMED");
        }
        contract = contractRepo.save(contract);

        // tao hoa don dat coc
        if (contract.getDepositAmount().compareTo(BigDecimal.ZERO) > 0) {
            billingPaymentClient.createInvoiceWithCashPayment(contract.getId(), contract.getDepositAmount());
        }

        return contract;
    }

    public boolean isCarAvailableForPeriod(Integer carId, LocalDate from, LocalDate to) {
        return detailRepo.countActiveOverlapping(carId, from, to) == 0;
    }

    public Contract getContractWithDetails(Integer id) { // ok
        Contract contract = contractRepo.findContractById(id);

        // Load details
        List<ContractDetail> details = detailRepo.findByContractId(id);
        contract.setContractDetails(details);
        // Load collaterals
        List<Collateral> collaterals = collateralRepo.findByContractId(id);
        contract.setCollaterals(collaterals);

        return contract;
    }

    // Rental có status khác CONFIRMED mới chứng minh đã giao
    public boolean allDeliveryReportsCompleted(Integer contractId) { // ok
        List<ContractDetail> details = detailRepo.findByContractId(contractId);

        for (ContractDetail detail : details) {
            // Tìm rental theo detail
            Rental rental = rentalRepo.findByContractDetail_Id(detail.getId());
            if (rental == null || "CONFIRMED".equals(rental.getStatus())) {
                return false;
            }
        }
        return true;
    }


    @Transactional
    public CarConditionReport createDeliveryReport(Integer rentalId, CarConditionReport report) {
        Rental rental = rentalRepo.findById(rentalId);
        rental.setStatus("DELIVERED");

        report.setRental(rental);
        report.setReportType("DELIVERY");
        rental.setActualPickupDateTime(LocalDateTime.now());
        rentalRepo.save(rental);

        return reportRepo.save(report);
    }


    @Transactional(readOnly = true)
    public List<CarStat> getRentalStatsForCars(LocalDateTime from, LocalDateTime to) {

        HashMap<Integer, CarStat> statsByCarId = new HashMap<>();

        // Gom thống kê từ Rental
        List<Rental> rentals = rentalRepo.findCompletedInRange(from, to);
        for (Rental r : rentals) {
            mergeRentalIntoStats(statsByCarId, r);
        }

        // Gắn thêm thông tin xe từ car-service
        for (CarStat stat : statsByCarId.values()) {
            Car car = carClient.findCarById(stat.getCarId()).orElseThrow();

            stat.setCarName(car.getCarName());
            stat.setLicensePlate(car.getLicensePlate());
        }

        return new ArrayList<>(statsByCarId.values());
    }

    /**
     * Thống kê theo dòng xe: nhận {@code categoryId} từ car-service, lấy danh sách xe thuộc dòng đó rồi gom Rental theo {@code carId}.
     * Dòng xe (category) chỉ tồn tại ở car-service — entity Rental không có category.
     */
    @Transactional(readOnly = true)
    public List<CarStat> getRentalStatsForCategory(Integer categoryId, LocalDateTime from, LocalDateTime to) {
        List<Car> carsInCategory = carClient.findCarsByCategoryId(categoryId);
        if (carsInCategory.isEmpty()) {
            return List.of();
        }
        List<Integer> carIds = carsInCategory.stream()
                .map(Car::getId)
                .filter(id -> id != null)
                .collect(Collectors.toList());
        if (carIds.isEmpty()) {
            return List.of();
        }

        HashMap<Integer, CarStat> statsByCarId = new HashMap<>();
        for (Rental r : rentalRepo.findCompletedInRangeForCarIds(from, to, carIds)) {
            mergeRentalIntoStats(statsByCarId, r);
        }

        List<CarStat> result = new ArrayList<>();
        for (Car car : carsInCategory) {
            Integer cid = car.getId();
            CarStat stat = statsByCarId.getOrDefault(cid, newEmptyCarStat(cid));
            stat.setCarName(car.getCarName() != null ? car.getCarName() : "—");
            stat.setLicensePlate(car.getLicensePlate() != null ? car.getLicensePlate() : "—");
            result.add(stat);
        }
        result.sort(Comparator.comparing(CarStat::getTotalRevenue, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
        return result;
    }

    private static void mergeRentalIntoStats(HashMap<Integer, CarStat> statsByCarId, Rental r) {
        Integer carId = r.getCarId();
        CarStat stat = statsByCarId.computeIfAbsent(carId, ContractRentalService::newEmptyCarStat);
        stat.setTotalRentals(stat.getTotalRentals() + 1);
        stat.setTotalRentalDays(stat.getTotalRentalDays() + (r.getTotalDays() != null ? r.getTotalDays() : 0));
        BigDecimal amt = r.getTotalAmount() != null ? r.getTotalAmount() : BigDecimal.ZERO;
        stat.setTotalRevenue(stat.getTotalRevenue().add(amt));
    }

    private static CarStat newEmptyCarStat(Integer carId) {
        CarStat cs = new CarStat();
        cs.setCarId(carId);
        cs.setCarName("—");
        cs.setLicensePlate("—");
        cs.setTotalRentals(0);
        cs.setTotalRentalDays(0);
        cs.setTotalRevenue(BigDecimal.ZERO);
        return cs;
    }

    @Transactional(readOnly = true)
    public List<Rental> getRentalHistoryByCar(Integer carId, LocalDateTime from, LocalDateTime to) {
        List<Rental> list = rentalRepo.findCompletedByCarInRange(carId, from, to);
        for (Rental r : list) {
            if (r.getContractDetail() != null && r.getContractDetail().getContract() != null) {
                r.getContractDetail().getContract().getId();
            }
            if (r.getPenalties() != null) {
                r.getPenalties().size();
            }
        }
        return list;
    }
}
