package com.todo.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class DateUtils {
    private static final DateTimeFormatter DISPLAY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static String formatDate(LocalDate date) {
        if (date == null) {
            return "";
        }
        return date.format(DISPLAY_FORMATTER);
    }

    public static String getRelativeDateString(LocalDate date) {
        return getRelativeDateString(date, false);
    }
    
    public static String getRelativeDateString(LocalDate date, boolean isCompleted) {
        if (date == null) {
            return "无截止日期";
        }

        LocalDate today = LocalDate.now();
        long daysBetween = ChronoUnit.DAYS.between(today, date);

        if (daysBetween == 0) {
            return "今天";
        } else if (daysBetween == 1) {
            return "明天";
        } else if (daysBetween == -1) {
            return "昨天";
        } else if (daysBetween > 1 && daysBetween <= 7) {
            return daysBetween + "天后";
        } else if (daysBetween < -1) {
            // 如果已完成，不显示"逾期"，直接显示日期
            if (isCompleted) {
                return formatDate(date);
            } else {
                return "逾期" + Math.abs(daysBetween) + "天";
            }
        } else {
            return formatDate(date);
        }
    }

    public static boolean isToday(LocalDate date) {
        return date != null && date.equals(LocalDate.now());
    }

    public static boolean isThisWeek(LocalDate date) {
        if (date == null) {
            return false;
        }
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.minusDays(today.getDayOfWeek().getValue() - 1);
        LocalDate weekEnd = weekStart.plusDays(6);
        return !date.isBefore(weekStart) && !date.isAfter(weekEnd);
    }

    public static boolean isOverdue(LocalDate date) {
        return date != null && date.isBefore(LocalDate.now());
    }
}

