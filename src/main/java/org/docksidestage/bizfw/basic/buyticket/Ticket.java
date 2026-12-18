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

import java.time.LocalTime;

/**
 * @author jflute
 */
public class Ticket {

    // ===================================================================================
    //                                                                           Attribute
    //                                                                           =========
    // #1on1: スーパーいいね、remainingDaysという名前Good (2026/11/20)
    // $最初に、"残り日数" という単語が出てきた。他にも良いものがあるかも？
    // いや、良い。"残り日数" という概念が適しているので、それをそのまま変数にするのが良い。
    // 変数名を考えるというのは、プログラム上の名前を考えるというより、業務概念を考えているに等しい。
    // 仕事仲間との会話で、通じる概念の名前(日本語)があれば、それをそのまま適用するだけ。
    // コメント日本語話。コメントは何言語で書く？
    // OSSの話とか、国際化チームの話とか。昔のサービスの話とか。
    private final int displayPrice; // written on ticket, park guest can watch this
    private final TicketType ticketType;
    private final UsableTimeSlot usableTimeSlot;
    private int remainingDays; // one doInPark() call consumes one day

    // ===================================================================================
    //                                                                         Constructor
    //                                                                         ===========
    // TODO sunamoto すでに、誰も呼んでいないコンストラクター by jflute (2026/12/18)
    // そして、これを消すと、AllDay用コンストラクターが今度は誰からも呼ばれなくなる。
    public Ticket(int displayPrice) {
        this(displayPrice, TicketType.ONE_DAY);
    }

    // #1on1: AllDay用コンストラクターはなくてもいいかも話 (呼びわけ間違いのおそれ) (2026/12/03)
    // $互換性を維持、既存コードをあまり修正しないように気にしていた。
    // まあ匙加減、パッと直せる程度なら、直しちゃったほうが、コードの総合的な見やすさは得られる。
    // $最後のエクササイズでリファクタリングもあるので、そっちに取ってある。

    // こっちがAllDay用コンストラクター。
    public Ticket(int displayPrice, TicketType ticketType) {
        this(displayPrice, ticketType, UsableTimeSlot.ALL_DAY);
    }

    // こっちがNight用コンストラクター。
    // TODO sunamoto Night用と書いてあるけど、すでにdoBuyから呼ばれる汎用コンストラクターになっている by jflute (2026/12/18)
    public Ticket(int displayPrice, TicketType ticketType, UsableTimeSlot usableTimeSlot) {
        this.displayPrice = displayPrice;
        this.ticketType = ticketType;
        this.usableTimeSlot = usableTimeSlot;
        this.remainingDays = ticketType.getUsableDays();
    }

    // ===================================================================================
    //                                                                             In Park
    //                                                                             =======
    // #1on1: ここの互換性維持は一番大事Good, publicで色々な人が呼ぶ可能性高いので (2026/12/03)
    public void doInPark() { //互換性維持
        doInPark(LocalTime.now());
    }

    // #1on1: テスト用のメソッドであることをコメントで明示しているGood (2026/12/03)
    // #1on1: へんな使われ方を軽減する策 (2026/12/18)
    // o コメントはJavaDocで書く
    // o メソッド名をへんてこりんにする
    // o 非推奨にする
    // TODO sunamoto 修行#: テスト用のメソッドをpublicで残しておきたくない by jflute (2026/12/18)
    // コメントがあっても結局使われちゃってへんてこりんな実装をされてしまう可能性がある。
    // (もちろん、こういうやり方はよくあって、なんとかうまく乗り切ってるところはあるけど、時々やっぱり変なことも起きる)
    // ただ、UnitTestでは、実行時間に依存せずに安定した動作確認ができるようにしたい。
    // 二兎を追う者になりましょう。二兎追いたい！
    public void doInPark(LocalTime entryTime) { //テストできるように任意の時間を指定できるメソッドも
        if (isExhausted()) {
            throw new IllegalStateException("Already in park by this ticket: displayedPrice=" + displayPrice);
        }
        if (!usableTimeSlot.isUsableAt(entryTime)) {
            // #1on1: いいね、例外メッセージにデバッグ情報を入れているので素晴らしい (2026/12/03)
            // 例外メッセージ、敬語で満足でもロスロスパターン
            // https://jflute.hatenadiary.jp/entry/20170804/explossloss
            // 本番環境だったら、逃すと二度と手に入らない情報かもしれない意識。
            // throw実装するときに、常にデバッグする人を想像して例外メッセージを設計する。
            // (続きは、step7にて)
            //
            // $セキュリティ面で出しちゃいけないものは？
            // 個人情報は極力出さないようにって話が一般的。
            // 識別できるIDみたいなものだけ出す。それで済むのであれば最小限。
            // 何を見てデバッグするのか？の解像度を上げてピンポイントで出せるのがベター。
            // 一方で、ログ自体の暗号化やセキュリティのお話とも絡んでくる。
            // ログもDBと同じようなデータとして考えるやり方もある。
            //
            // デバッグの利便性とセキュリティでトレードオフになりがち。
            // 組織的な話も。本番見れる人を限らせるか？
            //
            // なんにせよ、個人がthrowするときに
            // 「何がデバッグに必要か？」と「何が個人情報か？」を考えること。
            // これが大事。両方をバランスよく常に考える。これがベスト。
            throw new IllegalStateException("Ticket cannot be used at this time: entryTime=" + entryTime + ", usableTimeSlot=" + usableTimeSlot);
        }
        --remainingDays;
    }

    // ===================================================================================
    //                                                                            Accessor
    //                                                                            ========
    public int getDisplayPrice() {
        return displayPrice;
    }

    public TicketType getTicketType() {
        return ticketType;
    }

    public UsableTimeSlot getUsableTimeSlot() {
        return usableTimeSlot;
    }

    // #1on1: いいね、isAlreadyIn()は残している、互換性のため (2026/11/20)
    // isAlreadyIn()を今すぐ直すかどうか？はチームポリシー次第。
    // リファクタリングをどこでやるか？のポリシー。
    // $最初現場で一緒に直したいと思ったが、ちーむぽりしーがしっかりある。
    // 一番つらいのはチームポリシーがないケース、曖昧でやっていいのかだめなのか迷う。
    // 別Issueにしたとき、そのIssueいつやる？
    // $そこなんですよね。別Issueにするのはレビューしやすいし賛成にはなったけど...ジレンマ課題感
    // $リファクタリングチケットだけが増えていっている
    // 日々の業務開発が怒涛のように押し寄せるので、どうしてもリファクタリングチケット置き去りにされる。
    // チームの法律みたいにしないとなかなか成り立たない。(他の業種のお話を踏まえて)
    // セキュリティのお話、似たジレンマ。
    // セキュリティ対策とリファクタリングの関係性。
    //
    // // リファクタリングという行為が好きか？ 
    // https://jflute.hatenadiary.jp/entry/20220328/loverefactor
    //
    /**
     * Checks whether all entries allowed by this ticket have been used.
     * @return {@code true} if the ticket has no entries remaining.
     */
    public boolean isExhausted() {
        return remainingDays <= 0;
    }
}
