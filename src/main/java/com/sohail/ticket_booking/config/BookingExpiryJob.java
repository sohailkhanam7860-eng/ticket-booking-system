package com.sohail.ticket_booking.config;

import com.sohail.ticket_booking.service.BookingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
public class BookingExpiryJob {

    private static final Logger log = LoggerFactory.getLogger(BookingExpiryJob.class);

    private final BookingService bookingService;
    private final long holdMinutes;

    public BookingExpiryJob(BookingService bookingService,
                            @Value("${booking.hold-minutes}") long holdMinutes) {
        this.bookingService = bookingService;
        this.holdMinutes = holdMinutes;
    }

    @Scheduled(fixedDelayString = "${booking.release-interval-ms:60000}")
    public void releaseExpired() {
        int released = bookingService.releaseExpiredBookings(holdMinutes);
        if (released > 0) {
            log.info("Released {} expired booking(s)", released);
        }
    }
}