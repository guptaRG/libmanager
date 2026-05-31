package model.enums;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public enum BorrowedBookStatus {
    BORROWED,
    RETURNED,
    DEFAULTED,
    PAST_DUE;

    private final static Map<BorrowedBookStatus, List<BorrowedBookStatus>> statusMap =
            new EnumMap<>(BorrowedBookStatus.class);

    static {
        statusMap.put(BORROWED, List.of(BORROWED, RETURNED, DEFAULTED, PAST_DUE));
        statusMap.put(PAST_DUE, List.of(DEFAULTED));
    }

    public static boolean isValidStatusUpdate(BorrowedBookStatus fromStatus, BorrowedBookStatus toStatus) {
        return statusMap.getOrDefault(fromStatus, new ArrayList<>()).contains(toStatus);
    }
}
