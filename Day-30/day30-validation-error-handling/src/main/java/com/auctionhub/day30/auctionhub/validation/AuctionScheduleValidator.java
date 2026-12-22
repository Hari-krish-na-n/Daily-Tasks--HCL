package com.auctionhub.day30.auctionhub.validation;

import com.auctionhub.day30.auctionhub.dto.AuctionScheduleRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDateTime;

/**
 * Validates AuctionHub scheduling rules:
 * - startTime must be at least 7 days from now
 * - endTime must be strictly after startTime
 */
public class AuctionScheduleValidator implements ConstraintValidator<ValidAuctionSchedule, AuctionScheduleRequest> {

    @Override
    public boolean isValid(AuctionScheduleRequest request, ConstraintValidatorContext context) {
        if (request == null || request.startTime() == null || request.endTime() == null) {
            return true; // @NotNull handles missing timestamps
        }

        boolean valid = true;
        context.disableDefaultConstraintViolation();

        LocalDateTime minimumStart = LocalDateTime.now().plusDays(7).minusMinutes(1);
        if (request.startTime().isBefore(minimumStart)) {
            context.buildConstraintViolationWithTemplate(
                            "Auction start time must be at least 7 days in advance")
                    .addPropertyNode("startTime")
                    .addConstraintViolation();
            valid = false;
        }

        if (!request.endTime().isAfter(request.startTime())) {
            context.buildConstraintViolationWithTemplate(
                            "Auction end time must be after start time")
                    .addPropertyNode("endTime")
                    .addConstraintViolation();
            valid = false;
        }

        return valid;
    }
}
