package org.docksidestage.bizfw.basic.buyticket;

// TODO sunamoto UsableTimeSlotはコメントいっぱいだけどこっち寂しい by jflute (2026/12/18)
// #1on1: チケット種別(TicketType)という業務概念を表しているだろうか？ (2026/12/18)
// チケット種別を一つに特定するとしたら、何が必要？
// いまJavaDoc書くとしたら、e.g. チケット種別のいち要素、日数を表現
// ってなるんじゃないかと。
// であれば、クラス名がもうすでに違うのかも。
// もしくは、時間帯を入れるか。
// TODO sunamoto ↑のジレンマを解決。業務概念を大切に。 by jflute (2026/12/18)
public enum TicketType {
    ONE_DAY(1),
    TWO_DAY(2),
    FOUR_DAY(4);

    private final int usableDays;

    TicketType(int usableDays) {
        this.usableDays = usableDays;
    }

    public int getUsableDays() {
        return usableDays;
    }
}
