package com.green.cloud.ai.service.postReport.support;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;

/**
 * 完整年截取：以数据最大时间所在月为基准，往前取 12 个整月（不含最大月）。
 * <p>例：max=2026-11-15，取 [2025-11-01, 2026-10-31]。
 * <p>若数据最小时间晚于起始月，按实际最小时间所在月起点开始（不足 12 个月）。
 */
public final class FullYearTruncator {

    private FullYearTruncator() {
    }

    public static Range truncate(LocalDateTime minTime, LocalDateTime maxTime) {
        if (maxTime == null) {
            throw new IllegalArgumentException("数据最大时间为空");
        }
        YearMonth end = YearMonth.from(maxTime).minusMonths(1);
        YearMonth start = end.minusMonths(11);
        LocalDate startDate = start.atDay(1);
        LocalDate endDate = end.atEndOfMonth();
        if (minTime != null) {
            LocalDate actualStart = minTime.toLocalDate().withDayOfMonth(1);
            if (actualStart.isAfter(startDate)) {
                startDate = actualStart;
            }
        }
        return new Range(startDate, endDate);
    }

    public static final class Range {
        private final LocalDate start;
        private final LocalDate end;

        public Range(LocalDate start, LocalDate end) {
            this.start = start;
            this.end = end;
        }

        public LocalDate getStart() {
            return start;
        }

        public LocalDate getEnd() {
            return end;
        }

        public boolean contains(LocalDateTime time) {
            if (time == null) {
                return false;
            }
            LocalDate d = time.toLocalDate();
            return !d.isBefore(start) && !d.isAfter(end);
        }

        @Override
        public String toString() {
            return "[" + start + ", " + end + "]";
        }
    }
}