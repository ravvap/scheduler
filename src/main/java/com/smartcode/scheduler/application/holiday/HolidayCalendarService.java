// application/holiday/HolidayCalendarService.java
package com.smartcode.scheduler.application.holiday;

import com.smartcode.scheduler.domain.irepository.IFederalHolidayRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

@Service
public class HolidayCalendarService {

    @Autowired
    @Qualifier("federalHolidayRepository")
    private IFederalHolidayRepository holidayRepository;

    /**
     * Returns true if the given date is a federal holiday OR a weekend.
     */
    public boolean isNonBusinessDay(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
            return true;
        }
        return holidayRepository.existsByHolidayDate(date);
    }

    public boolean isNonBusinessDay(Date date) {
        return isNonBusinessDay(toLocalDate(date));
    }

    /**
     * Adjustment rule:
     *   1. Try the day BEFORE the holiday first.
     *   2. If that day is also a non-business day (weekend / holiday),
     *      move FORWARD from the original date instead.
     *
     * Examples:
     *   Friday  holiday → Thursday          (back 1, Thursday is valid)
     *   Monday  holiday → Tuesday           (back 1 = Sunday → switch to forward)
     *   Saturday holiday (manual trigger) → Friday
     */
    public LocalDate getAdjustedBusinessDay(LocalDate holidayDate) {

        // ── try going BACK first ──────────────────────────────────────────
        LocalDate candidate = holidayDate.minusDays(1);
        if (!isNonBusinessDay(candidate)) {
            return candidate;               // e.g., Friday holiday → Thursday
        }

        // Back-step hit a weekend or another holiday → go FORWARD instead
        candidate = holidayDate.plusDays(1);
        while (isNonBusinessDay(candidate)) {
            candidate = candidate.plusDays(1);  // skip consecutive holidays
        }
        return candidate;                   // e.g., Monday holiday → Tuesday
    }

    public Date getAdjustedBusinessDay(Date date) {
        LocalDate adjusted = getAdjustedBusinessDay(toLocalDate(date));
        return Date.from(adjusted.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    // ── helpers ──────────────────────────────────────────────────────────
    public LocalDate toLocalDate(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}