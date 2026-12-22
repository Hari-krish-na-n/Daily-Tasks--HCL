package com.auctionhub.day30.auctionhub.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Class-level business-rule validator for AuctionScheduleRequest:
 * 1) startTime must be at least 7 days in the future (7-day advance requirement)
 * 2) endTime must be strictly after startTime
 */
@Documented
@Constraint(validatedBy = AuctionScheduleValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidAuctionSchedule {

    String message() default "Auction schedule violates business rules";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
