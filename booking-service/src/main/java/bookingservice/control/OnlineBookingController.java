package bookingservice.control;

import bookingservice.model.OnlineBooking;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class OnlineBookingController {

    private final OnlineBookingService bookingService;

    // Module 2.1: Get all bookings, optionally filtered by status
    @GetMapping
    public List<OnlineBooking> findAll(@RequestParam(required = false) String status) {
        log.info("Module 2.1: Lấy danh sách đơn đặt — trạng thái (lọc): {}", status);
        if ("PENDING".equals(status)) {
            return bookingService.findPending();
        }
        return bookingService.findAll();
    }

    // Module 2.1: Get booking by id
    @GetMapping("/{id}")
    public OnlineBooking findById(@PathVariable Integer id) {
        log.info("Module 2.1: Lấy chi tiết đơn đặt — id: {}", id);
        return bookingService.findById(id);
    }

    // Module 2.1: Search bookings by field and value
    @GetMapping("/search")
    public List<OnlineBooking> search(@RequestParam(required = false) String field,
                                      @RequestParam(required = false) String value) {
        log.info("Module 2.1: Tìm đơn đặt — field: {}, value: {}", field, value);
        return bookingService.search(field, value);
    }

    // Module 2.2: Đơn được cập nhật sau khi tạo hợp đồng (API nội bộ booking-service)
    @PutMapping("/internal/{id}/status")
    public OnlineBooking updateStatus(@PathVariable Integer id,
                                      @RequestParam String status) {
        log.info("Module 2.2: Cập nhật trạng thái đơn đặt (internal) — id đơn: {}, trạng thái mới: {}", id, status);
        return bookingService.updateStatus(id, status);
    }
}
