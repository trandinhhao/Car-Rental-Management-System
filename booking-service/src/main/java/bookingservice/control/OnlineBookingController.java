package bookingservice.control;

import bookingservice.model.OnlineBooking;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class OnlineBookingController {

    private final OnlineBookingService bookingService;

    @GetMapping
    public List<OnlineBooking> findAll(@RequestParam(required = false) String status) {
        if ("PENDING".equals(status)) {
            return bookingService.findPending();
        }
        return bookingService.findAll();
    }

    @GetMapping("/{id}")
    public OnlineBooking findById(@PathVariable Integer id) {
        return bookingService.findById(id);
    }

    @GetMapping("/search")
    public List<OnlineBooking> search(@RequestParam(required = false) String field,
                                      @RequestParam(required = false) String value) {
        return bookingService.search(field, value);
    }

    @PutMapping("/{id}/status")
    public OnlineBooking updateStatus(@PathVariable Integer id,
                             @RequestParam String status) {
        return bookingService.updateStatus(id, status);
    }
}
