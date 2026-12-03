package org.docksidestage.bizfw.basic.buyticket;

import java.time.LocalTime;

// #1on1: slotというsuffixいいね (2026/12/03)
// UsableTimeでもよくあるけど、slotって付けることで、候補が決められてる感が表現されている。
// TODO sunamoto javadocお願い by jflute (2026/12/03)
public enum UsableTimeSlot {
    ALL_DAY(LocalTime.MIDNIGHT),
    NIGHT_ONLY(LocalTime.of(18, 0));

    private final LocalTime startTime;

    UsableTimeSlot(LocalTime startTime) {
        this.startTime = startTime;
    }

    // TODO sunamoto publicを入れておきましょう。packageスコープでアクセスしてしまっている。 by jflute (2026/12/03)
    // (Javaは、publicなどを省略すると、packageスコープになる: 同じpackageだったらアクセスできる)
    // (物理依存するってところからも、Javaではpackageスコープは避けられがち)
    boolean isUsableAt(LocalTime entryTime) {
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
