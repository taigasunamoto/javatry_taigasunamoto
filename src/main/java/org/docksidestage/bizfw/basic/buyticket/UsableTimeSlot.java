package org.docksidestage.bizfw.basic.buyticket;

import java.time.LocalTime;

// #1on1: slotというsuffixいいね (2026/12/03)
// UsableTimeでもよくあるけど、slotって付けることで、候補が決められてる感が表現されている。
/**
 * The daily time slot during which a ticket can be used for park entry.
 * Each slot includes its start time and runs through the end of the day.
 */
public enum UsableTimeSlot {
    /** Allows entry at any time of day. */
    ALL_DAY(LocalTime.MIDNIGHT),

    // #1on1: コメント内に実際の値は、あまり入れない方が良いかな (2026/12/18)
    // e.g. Allows entry from the hour through the end of the day.
    // 実際の値を入れないとあまりにわかりにくいって場面もあるのでケースバイケースだけど、
    // 基本姿勢はコメントに実際の値は入れずに、指し示す形(the hour)で表現した方が無難。
    // TODO sunamoto 18がコメント入らないように by jflute (2026/12/18)
    /** Allows entry from 18:00 through the end of the day. */
    NIGHT_ONLY(LocalTime.of(18, 0));

    private final LocalTime startTime;

    UsableTimeSlot(LocalTime startTime) {
        this.startTime = startTime;
    }

    // done sunamoto publicを入れておきましょう。packageスコープでアクセスしてしまっている。 by jflute (2026/12/03)
    // (Javaは、publicなどを省略すると、packageスコープになる: 同じpackageだったらアクセスできる)
    // (物理依存するってところからも、Javaではpackageスコープは避けられがち)
    /**
     * Checks whether the given park entry time falls within this slot.
     * @param entryTime The local time of park entry. (NotNull)
     * @return {@code true} if the entry time is at or after the slot's start time.
     */
    public boolean isUsableAt(LocalTime entryTime) {
        return entryTime.equals(startTime) || entryTime.isAfter(startTime); //!isBeforeよりこっちの方がわかりやすい
        // #1on1: $チームでもbooleanの反転させるのが避けよう話 (2026/12/03)
        // $条件文は長くなってもシンプルに
        // 人間の直感的な表現にするということ大切。jfluteも大好き。
        //
        // 一方で、isAfterEqual()は用意されていない。英語の文法的に変になるので。
        // 一方で一方で、O/Rマッパーの世界だと、GreaterEqual, LessEqual って造語が浸透してる。
        // SQLの条件の <=, >= がよく出てくるので、そこに簡単に対応できるようにって感じで。
        // (ちなみに、HTMLでは、&gt; (>)  &lt; (<), greater, less という言葉出てくる)
    }
}
