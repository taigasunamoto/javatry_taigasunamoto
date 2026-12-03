package org.docksidestage.bizfw.basic.buyticket;

import java.time.LocalTime;

public enum UsableTimeSlot {
    ALL_DAY(LocalTime.MIDNIGHT),
    NIGHT_ONLY(LocalTime.of(18, 0));

    private final LocalTime startTime;

    UsableTimeSlot(LocalTime startTime) {
        this.startTime = startTime;
    }

    boolean isUsableAt(LocalTime entryTime) {
        return entryTime.equals(startTime) || entryTime.isAfter(startTime); //!isBeforeよりこっちの方がわかりやすい
    }
}
