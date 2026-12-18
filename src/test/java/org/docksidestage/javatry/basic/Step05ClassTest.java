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
package org.docksidestage.javatry.basic;

import java.time.LocalTime;

import org.docksidestage.bizfw.basic.buyticket.Ticket;
import org.docksidestage.bizfw.basic.buyticket.TicketBooth;
import org.docksidestage.bizfw.basic.buyticket.TicketBooth.TicketShortMoneyException;
import org.docksidestage.bizfw.basic.buyticket.TicketBuyResult;
import org.docksidestage.bizfw.basic.buyticket.TicketType;
import org.docksidestage.unit.PlainTestCase;

/**
 * The test of class. <br>
 * Operate exercise as javadoc. If it's question style, write your answer before test execution. <br>
 * (javadocの通りにエクササイズを実施。質問形式の場合はテストを実行する前に考えて答えを書いてみましょう) <br>
 * 
 * If ambiguous requirement exists, you can determine specification that seems appropriate. <br>
 * (要件が曖昧なところがあれば、適切だと思われる仕様を決めても良いです)
 * 
 * @author jflute
 * @author your_name_here
 */
public class Step05ClassTest extends PlainTestCase {

    // ===================================================================================
    //                                                                          How to Use
    //                                                                          ==========
    /**
     * What string is sea variable at the method end? <br>
     * (メソッド終了時の変数 sea の中身は？)
     */
    public void test_class_howToUse_basic() {
        TicketBooth booth = new TicketBooth();
        booth.buyOneDayPassport(7400);
        int sea = booth.getQuantity();
        log(sea); // your answer? => 9
    }

    /** Same as the previous method question. (前のメソッドの質問と同じ) */
    public void test_class_howToUse_overpay() {
        TicketBooth booth = new TicketBooth();
        booth.buyOneDayPassport(10000);
        Integer sea = booth.getSalesProceeds();
        log(sea); // your answer? => 7400
    }

    /** Same as the previous method question. (前のメソッドの質問と同じ) */
    public void test_class_howToUse_nosales() {
        TicketBooth booth = new TicketBooth();
        Integer sea = booth.getSalesProceeds();
        log(sea); // your answer? => null
    }

    /** Same as the previous method question. (前のメソッドの質問と同じ) */
    public void test_class_howToUse_wrongQuantity() {
        Integer sea = doTest_class_ticket_wrongQuantity();
        log(sea); // your answer? => 10
    }

    private Integer doTest_class_ticket_wrongQuantity() {
        TicketBooth booth = new TicketBooth();
        int handedMoney = 7399;
        try {
            booth.buyOneDayPassport(handedMoney);
            fail("always exception but none");
        } catch (TicketShortMoneyException continued) {
            log("Failed to buy one-day passport: money=" + handedMoney, continued);
        }
        return booth.getQuantity();
    }

    // ===================================================================================
    //                                                                           Let's fix
    //                                                                           =========
    /**
     * Fix the problem of ticket quantity reduction when short money. (Don't forget to fix also previous exercise answers) <br>
     * (お金不足でもチケットが減る問題をクラスを修正して解決しましょう (以前のエクササイズのanswerの修正を忘れずに))
     */
    public void test_class_letsFix_ticketQuantityReduction() {
        Integer sea = doTest_class_ticket_wrongQuantity();
        log(sea); // should be max quantity, visual check here
    }

    /**
     * Fix the problem of sales proceeds increased by handed money. (Don't forget to fix also previous exercise answers) <br>
     * (受け取ったお金の分だけ売上が増えていく問題をクラスを修正して解決しましょう (以前のエクササイズのanswerの修正を忘れずに))
     */
    public void test_class_letsFix_salesProceedsIncrease() {
        TicketBooth booth = new TicketBooth();
        booth.buyOneDayPassport(10000);
        Integer sea = booth.getSalesProceeds();
        log(sea); // should be same as one-day price, visual check here
    }

    // #1on1: バグの種類 (典型的な二つのバグ) (2026/10/16)
    // o お金不足でもチケットが減る問題: 複数行の流れのバグ (若干見つけづらい)
    // o 受け取ったお金の分だけ売上が増えていく問題: 単行のロジックのバグ (比較的見つけやすい)
    //
    // レビューワーになったときに、気づけるか？
    // 実装者としても、流れのバグの方が置き去りにされやすいので意識して自己レビュー。
    // しかも今回は、異常系(ShortMoney)が発生しないと、バグが顕在化しない。(テストでも見つけづらい)
    //
    // 実際は業務だと構造化されていて、流れ(前後関係)もわかりにくくなってる可能性もある。
    // (逆に言うと、実装者は構造化したとしても流れはわかりやすいように工夫しておくと良い) 
    //
    // $AIで単行バグは見つけやすくなってるかも!?
    // $チームの認識違いなどで流れのバグとかも!?
    // 良いヒントありがとうございます。
    //
    // $人間同士の認識合わせのためのレビュー、今後も必要になるかどうか？
    // 「人間同士の認識合わせ」の対象の抽象度が上がってくると思う。
    // そのチームの認識違いのレビューで得られるものはたくさんあると思う(長続きするスキル)。
    //
    // 火の鳥の話。マザーコンピューター。
    //
    // よもやま: 人間としての活動のスキルを、プログラミングから学びやすい(だろう)。
    //

    // done jflute 次回れびゅーここから (2026/10/16)
    /**
     * Make method for buying two-day passport (price is 13200). (which can return change as method return value)
     * (TwoDayPassport (金額は13200) も買うメソッドを作りましょう (戻り値でお釣りをちゃんと返すように))
     */
    public void test_class_letsFix_makeMethod_twoday() {
        // uncomment after making the method
        TicketBooth booth = new TicketBooth();
        int money = 14000;
        int change = booth.buyTwoDayPassport(money).getChange();
        Integer sea = booth.getSalesProceeds() + change;
        log(sea); // should be same as money

        // and show two-day passport quantity here
        log(booth.getQuantity()); // 9
    }

    /**
     * Recycle duplicate logics between one-day and two-day by e.g. private method in class. (And confirm result of both before and after) <br>
     * (OneDayとTwoDayで冗長なロジックがあったら、クラス内のprivateメソッドなどで再利用しましょう (修正前と修正後の実行結果を確認))
     */
    public void test_class_letsFix_refactor_recycle() {
        TicketBooth booth = new TicketBooth();
        booth.buyOneDayPassport(10000);
        log(booth.getQuantity(), booth.getSalesProceeds()); // should be same as before-fix
    }

    // ===================================================================================
    //                                                                           Challenge
    //                                                                           =========
    /**
     * Now you cannot get ticket if you buy one-day passport, so return Ticket class and do in-park. <br>
     * (OneDayPassportを買ってもチケットをもらえませんでした。戻り値でTicketクラスを戻すようにしてインしましょう)
     */
    public void test_class_moreFix_return_ticket() {
        // uncomment out after modifying the method
        TicketBooth booth = new TicketBooth();
        Ticket oneDayPassport = booth.buyOneDayPassport(10000).getTicket();
        log(oneDayPassport.getDisplayPrice()); // should be same as one-day price
        log(oneDayPassport.isExhausted()); // should be false
        oneDayPassport.doInPark();
        log(oneDayPassport.isExhausted()); // should be true
    }

    // 第6週は一旦ここまで！

    /**
     * Now also you cannot get ticket if two-day passport, so return class that has ticket and change. <br>
     * (TwoDayPassportもチケットをもらえませんでした。チケットとお釣りを戻すクラスを作って戻すようにしましょう)
     */
    public void test_class_moreFix_return_whole() {
        // uncomment after modifying the method
        TicketBooth booth = new TicketBooth();
        int handedMoney = 20000;
        TicketBuyResult buyResult = booth.buyTwoDayPassport(handedMoney);
        Ticket twoDayPassport = buyResult.getTicket();
        int change = buyResult.getChange();
        log(twoDayPassport.getDisplayPrice() + change); // should be same as money
    }

    // done jflute 次回1on1このへんから (2026/10/30)
    /**
     * Now you can use only one in spite of two-day passport, so fix Ticket to be able to handle plural days. <br>
     * (TwoDayPassportなのに一回しか利用できません。複数日数に対応できるようにTicketを修正しましょう)
     */
    public void test_class_moreFix_usePluralDays() {
        TicketBooth booth = new TicketBooth();
        Ticket twoDayPassport = booth.buyTwoDayPassport(14000).getTicket();
        log(twoDayPassport.isExhausted()); // should be false

        twoDayPassport.doInPark(); // first day
        log(twoDayPassport.isExhausted()); // should be false

        twoDayPassport.doInPark(); // second day
        log(twoDayPassport.isExhausted()); // should be true

        Ticket oneDayPassport = booth.buyOneDayPassport(10000).getTicket();
        log(oneDayPassport.isExhausted()); // should be false
        oneDayPassport.doInPark();
        log(oneDayPassport.isExhausted()); // should be true
    }

    /**
     * Accurately determine whether type of bought ticket is two-day passport or not by if-statement. (fix Ticket classes if needed) <br>
     * (買ったチケットの種別がTwoDayPassportなのかどうかをif文で正確に判定してみましょう。(必要ならTicketクラスたちを修正))
     */
    public void test_class_moreFix_whetherTicketType() {
        TicketBooth booth = new TicketBooth();
        Ticket oneDayPassport = booth.buyOneDayPassport(10000).getTicket();
        showTicketIfNeeds(oneDayPassport); // should be other
        TicketBuyResult buyResult = booth.buyTwoDayPassport(14000);
        Ticket twoDayPassport = buyResult.getTicket();
        showTicketIfNeeds(twoDayPassport); // should be two-day passport

        twoDayPassport.doInPark();
        twoDayPassport.doInPark();
        showTicketIfNeeds(twoDayPassport); // should be two-day passport
    }

    private void showTicketIfNeeds(Ticket ticket) {
        // #1on1: nightOnlyTwoDayがここに入ってしまう (2026/12/18)
        // 正解があるわけではないが、実装者として nightOnly をどうするつもりだったのか？の意図があることが大事。
        // $typeとして判定しているならよろしくない気がする
        // 日数で見るifであることを意図するならそれはそれで良い。
        // TODO sunamoto 決めとして、TwoDayPassport というピンポイントのチケットだけがヒットするようにお願いします by jflute (2026/12/18)
        // なので、nightOnlyのtwoDayはヒットしちゃいけない、というように。
        // (種別で考えた時に、普通のtwoDayとnightOnlyのtwoDayは別種別、という決め)
        if (ticket.getTicketType() == TicketType.TWO_DAY) {
            log("two-day passport");
        } else {
            log("other");
        }
    }

    // ===================================================================================
    //                                                                           Good Luck
    //                                                                           =========
    /**
     * Fix it to be able to buy four-day passport (price is 22400). <br>
     * (FourDayPassport (金額は22400) のチケットも買えるようにしましょう)
     */
    public void test_class_moreFix_wonder_four() {
        TicketBooth booth = new TicketBooth();
        TicketBuyResult buyResult = booth.buyFourDayPassport(30000);
        Ticket fourDayPassport = buyResult.getTicket();
        log(fourDayPassport.getTicketType()); // should be FOUR_DAY
        log(fourDayPassport.getDisplayPrice()); // should be 22400
        log(buyResult.getChange()); // should be 7600
        log(booth.getSalesProceeds()); // should be 22400
        log(booth.getQuantity()); // should be 9

        fourDayPassport.doInPark(); // first day
        log(fourDayPassport.isExhausted()); // should be false
        fourDayPassport.doInPark(); // second day
        log(fourDayPassport.isExhausted()); // should be false
        fourDayPassport.doInPark(); // third day
        log(fourDayPassport.isExhausted()); // should be false
        fourDayPassport.doInPark(); // fourth day
        log(fourDayPassport.isExhausted()); // should be true
    }

    /**
     * Fix it to be able to buy night-only two-day passport (price is 7400), which can be used at only night. <br>
     * (NightOnlyTwoDayPassport (金額は7400) のチケットも買えるようにしましょう。夜しか使えないようにしましょう)
     */
    public void test_class_moreFix_wonder_night() {
        TicketBooth booth = new TicketBooth();
        TicketBuyResult buyResult = booth.buyNightOnlyTwoDayPassport(10000);
        Ticket nightOnlyTwoDayPassport = buyResult.getTicket();
        log(nightOnlyTwoDayPassport.getTicketType()); // should be TWO_DAY
        log(nightOnlyTwoDayPassport.getUsableTimeSlot()); // should be NIGHT_ONLY
        log(nightOnlyTwoDayPassport.getDisplayPrice()); // should be 7400
        log(buyResult.getChange()); // should be 2600
        log(booth.getSalesProceeds()); // should be 7400
        log(booth.getQuantity()); // should be 9

        try {
            nightOnlyTwoDayPassport.doInPark(LocalTime.of(17, 59));
            fail("Night-only passport should be rejected before 18:00");
        } catch (IllegalStateException continued) {
            log(continued.getMessage()); // should be rejected because of the entry time
        }

        nightOnlyTwoDayPassport.doInPark(LocalTime.of(18, 0)); // first day
        log(nightOnlyTwoDayPassport.isExhausted()); // should be false
        nightOnlyTwoDayPassport.doInPark(LocalTime.of(19, 0)); // second day
        log(nightOnlyTwoDayPassport.isExhausted()); // should be true
        //現状同じ日に2回入ることができる仕様

        try {
            nightOnlyTwoDayPassport.doInPark(LocalTime.of(19, 0)); // third day
            fail("Night-only passport should be rejected after two uses");
        } catch (IllegalStateException continued) {
            log(continued.getMessage()); // should be rejected because both days were used
        }
    }

    // ===================================================================================
    //                                                                         Bonus Stage
    //                                                                         ===========
    /**
     * Refactor the code to the best readable code you can think of. <br>
     * (自分の中で思う最高に可読性の高いコードにリファクタリングしてみましょう)
     */
    public void test_class_moreFix_yourRefactoring() {
        // your confirmation code here
        // #1on1: リファクタリングをやれるところまでやりきってみる体験 (2026/12/18)
        // 実業務だと色々なしがらみから少し妥協したコードでリリースしがち。
        // だけど、その妥協が正しいって自信持って言えるか？
        // 期待値(フル状態)を知ってるからこそ、正しい妥協ができる。
        // 全体像をわかってるから、一つ一つの要素を省くことができる。
        //
        // リファクタリングをやれるところまでやりきったら、コードってどうなるのか？
        // やりきった後に何が得られるのか？
        // これを想像できるかどうか？で、正しい妥協判断につながる。
        //
        // でも、その体験がなかなか得られない。
        // なので、javatryみたいな研修とか、個人の開発とかがその代わりの体験になる。
        // コメントも同じ。本気のコメントを一度がっつり書いてみて、実際はうまく妥協する。
    }

    /**
     * Write intelligent JavaDoc comments seriously on the public classes/constructors/methods of the Ticket class. <br>
     * (Ticketクラスのpublicなクラス/コンストラクター/メソッドに、気の利いたJavaDocコメントを本気で書いてみましょう) <br>
     * <br>
     * Seriously → With the intention that the Ticket class (for example) becomes open source and is used by hundreds of people. <br>
     * (本気で → Ticketクラスが(例えば)オープンソースになって何百人の人から利用される想定のつもりで。)
     */
    public void test_class_moreFix_yourSuperJavaDoc() {
        // your confirmation code here
    }

    // ===================================================================================
    //                                                                         Devil Stage
    //                                                                         ===========
    /**
     * If your specification is to share inventory (quantity) between OneDay/TwoDay/...,
     * change the specification to separate inventory for each OneDay/TwoDay/.... <br>
     * (もし、OneDay/TwoDay/...で在庫(quantity)を共有する仕様になってたら、
     * OneDay/TwoDay/...ごとに在庫を分ける仕様に変えてみましょう)
     */
    public void test_class_moreFix_zonedQuantity() {
        // your confirmation code here
    }
}
