/*
 * Copyright 2019-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language
 * governing permissions and limitations under the License.
 */
package org.docksidestage.bizfw.basic.buyticket;

// #1on1: AIの書いたコードはいっぱつOK？ (2026/12/18)
// $基本０。
// $いったん雑に投げてセルフレビューして、スパイラルに作り上げているスタイルでもある
// $一発OKを狙おうとしてプロンプトを書こうとすると、そのプロンプト書くのに時間が掛かりそう
// $新しいモデルが出るので、モデルの性能にまずは任せてみるというのも
// $まだまだがっつりコード読む、人にも説明する
// 80点97点を採点できるスキルはまだ必要。
//
// スパイラルに作り上げているスタイルは、ものづくりの本質を捉えていると思いました。
// いいね！
// プロトタイピングしてるって感じ。
/**
 * @author jflute
 */
public class TicketBooth {

    // ===================================================================================
    //                                                                          Definition
    //                                                                          ==========
    private static final int MAX_QUANTITY = 10;
    private static final int ONE_DAY_PRICE = 7400; // when 2019/06/15
    private static final int TWO_DAY_PRICE = 13200;
    private static final int FOUR_DAY_PRICE = 22400;
    private static final int NIGHT_ONLY_TWO_DAY_PRICE = 7400; //料金に対して時間帯という概念を持たせたくない...
    // #1on1: 時間単価とか日数単価とかにして計算で求めるとかであれば確かにって感じだけど... (2026/12/03)
    // まあただjavatryのデフォルトでは、チケットの種類に対してザクッと金額を設定している。
    // なのでチケットの種類に対する料金であって、時間帯が入ってるかどうかは種類の内訳の中の話。
    // と解釈するしかない。。。そういう業務設計になっている。
    // (時間帯が汎用的なオプションとかで設計すれば、時間帯を排除できるかも)

    // ===================================================================================
    //                                                                           Attribute
    //                                                                           =========
    // #1on1: $在庫は共有でいいのか？どうすればいいのか？迷った (2026/10/30)
    private int quantity = MAX_QUANTITY;
    private Integer salesProceeds; // null allowed: until first purchase

    // ===================================================================================
    //                                                                         Constructor
    //                                                                         ===========
    public TicketBooth() {
    }

    // ===================================================================================
    //                                                                          Buy Ticket
    //                                                                          ==========
    // you can rewrite comments for your own language by jflute
    // e.g. Japanese
    // /**
    // * 1Dayパスポートを買う、パークゲスト用のメソッド。
    // * @param handedMoney パークゲストから手渡しされたお金(金額) (NotNull, NotMinus)
    // * @throws TicketSoldOutException ブース内のチケットが売り切れだったら
    // * @throws TicketShortMoneyException 買うのに金額が足りなかったら
    // */
    // done sunamoto JavaDoc, 戻り値が追加されたので @return を追加で by jflute (2026/10/30)
    // 既存のJavaDocに注目、必要になったら修正。
    // TwoDayにJavaDocつけるか？付ける方がベターだけど、代表選手としてOneDayのみもアリ。
    // e.g. cb.query().setMemberStatusCode_Equal_AsMemberStatus(cdef) の例
    /**
     * Buy one-day passport, method for park guest.
     * @param handedMoney The money (amount) handed over from park guest. (NotNull, NotMinus)
     * @return The purchase result containing the one-day passport and change. (NotNull)
     * @throws TicketSoldOutException When ticket in booth is sold out.
     * @throws TicketShortMoneyException When the specified money is short for purchase.
     */
    public TicketBuyResult buyOneDayPassport(Integer handedMoney) {
        // TODO sunamoto ONE_, ONE_ が二回出てこないようにしたい by jflute (2026/12/18)
        // だいぶ最適化されているけど、ここまで来たら、行けるところまで行ってみよう。
        // 現実、そこまでやるかどうかは、ケースバイケースで、時間の兼ね合いとかあるけど、
        // 行き着くところがどこまでなのか？を知ることも大事。
        return doBuyPassport(handedMoney, ONE_DAY_PRICE, TicketType.ONE_DAY, UsableTimeSlot.ALL_DAY);
    }

    public TicketBuyResult buyTwoDayPassport(Integer handedMoney) {
        return doBuyPassport(handedMoney, TWO_DAY_PRICE, TicketType.TWO_DAY, UsableTimeSlot.ALL_DAY);
    }

    public TicketBuyResult buyFourDayPassport(Integer handedMoney) {
        return doBuyPassport(handedMoney, FOUR_DAY_PRICE, TicketType.FOUR_DAY, UsableTimeSlot.ALL_DAY);
    }

    public TicketBuyResult buyNightOnlyTwoDayPassport(Integer handedMoney) {
        return doBuyPassport(handedMoney, NIGHT_ONLY_TWO_DAY_PRICE, TicketType.TWO_DAY, UsableTimeSlot.NIGHT_ONLY);
    }

    // done sunamoto publicのbuyとprivateのbuyを区別するテクニック by jflute (2026/10/30)
    // (些細だけど)単純なメソッド一覧で混ざって区別しづらい、会話上区別しづらいので...
    // 仮に業務で、buyとpurchaseって区分けされているのであればもうそれを使う。
    // だけど業務ではbuyという言葉しかない。
    // e.g. doBuyPassport(), internalBuyPassport()
    // (jfluteはdoBuy好き)
    private TicketBuyResult doBuyPassport(Integer handedMoney, int price, TicketType ticketType, UsableTimeSlot usableTimeSlot) {
        if (quantity <= 0) {
            throw new TicketSoldOutException("Sold out");
        }
        if (handedMoney < price) {
            throw new TicketShortMoneyException("Short money: " + handedMoney);
        }
        --quantity;
        if (salesProceeds != null) {
            salesProceeds = salesProceeds + price;
        } else {
            salesProceeds = price;
        }
        // done sunamoto お釣り、文脈でわかるにせよ、ストレートにわかりたい by jflute (2026/10/30)
        // o 変数に置く (名前付けのための変数)
        // o 横のすらすらコメントでお釣りって書く
        // o JavaDocちゃんと書く (ベター)
        //  i ちょっと面倒さが入る、しかも、privateメソッド、費用対効果は？
        //  i JavaDocの費用対効果、publicだったら大きい
        //  i privateメソッドは比較的小さくなる
        //  i ただこの場合は非常に存在感の大きいprivateメソッド
        //  i そういう場合は費用対効果も高くなるのでJavaDoc書くことも多い
        int change = handedMoney - price;
        Ticket ticket = new Ticket(price, ticketType, usableTimeSlot);
        return new TicketBuyResult(ticket, change);
    }

    // #1on1: コメントどこまで書く？AIとの関連 (2026/10/30)
    // 良いコメントがあれば、AIもそれを読んでくれるし、真似てくれる。(体感)
    // $なかなか現場でもコメントできていない。規約も特にない。
    //
    // コメント書くの面倒という言い訳は言えなくなった。
    // ただ必要なことは、どんなコメント書けばいいのか？の理想像を持ってるかどうか？
    // (AIにどんなコメントを書かせればいいのか？につながる)
    //
    // 細かいフォーマットは置いておいて、「コードから読み取れないことを書く」
    // というシンプルなテーマでも良いのかなと。

    public static class TicketSoldOutException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        public TicketSoldOutException(String msg) {
            super(msg);
        }
    }

    public static class TicketShortMoneyException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        public TicketShortMoneyException(String msg) {
            super(msg);
        }
    }

    // ===================================================================================
    //                                                                            Accessor
    //                                                                            ========
    public int getQuantity() {
        return quantity;
    }

    public Integer getSalesProceeds() {
        return salesProceeds;
    }
}
