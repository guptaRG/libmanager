package model.enums;

import util.DateUtil;

import java.time.Duration;
import java.util.Date;

public enum BorrowPeriod {
    ONE_WEEK(Duration.ofDays(7)),
    TWO_WEEKS(Duration.ofDays(14)),
    THREE_WEEKS(Duration.ofDays(21)),
    ONE_MONTH(Duration.ofDays(30)),
    THREE_MONTHS(Duration.ofDays(90));

    private final Duration duration;

    BorrowPeriod(Duration duration) {
        this.duration = duration;
    }

    public Date apply(Date date) {
        return DateUtil.addDuration(date, duration);
    }
}
