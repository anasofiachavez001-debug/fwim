package com.fwim.util;

import com.fwim.model.ExpirationStatus;
import com.fwim.model.FoodItem;
import com.fwim.model.ReminderRule;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class DateAlertCalculator {

    public static long getDaysUntilExpiration(LocalDate expirationDate) {
        return ChronoUnit.DAYS.between(LocalDate.now(), expirationDate);
    }

    public static ExpirationStatus calculateStatus(FoodItem item, List<ReminderRule> customRules) {
        long daysLeft = getDaysUntilExpiration(item.getExpirationDate());

        // 1. Expired (Day of or past expiration date -> Grey)
        if (daysLeft <= 0) {
            return ExpirationStatus.GREY;
        }

        // Default thresholds: Red <= 7 days (1 week), Yellow <= 21 days (2-3 weeks)
        int redThreshold = 7;
        int yellowThreshold = 21;

        // 2. Check personalized reminder overrides
        if (customRules != null) {
            for (ReminderRule rule : customRules) {
                if ("COLOR".equalsIgnoreCase(rule.getTargetType())) {
                    if ("RED".equalsIgnoreCase(rule.getTargetValue())) {
                        redThreshold = rule.getLeadTimeDays();
                    } else if ("YELLOW".equalsIgnoreCase(rule.getTargetValue())) {
                        yellowThreshold = rule.getLeadTimeDays();
                    }
                } else if ("CATEGORY".equalsIgnoreCase(rule.getTargetType())
                        && rule.getTargetValue().equalsIgnoreCase(item.getCategory())) {
                    yellowThreshold = rule.getLeadTimeDays();
                }
            }
        }

        if (daysLeft <= redThreshold) {
            return ExpirationStatus.RED;
        } else if (daysLeft <= yellowThreshold) {
            return ExpirationStatus.YELLOW;
        } else {
            return ExpirationStatus.GREEN;
        }
    }
}
