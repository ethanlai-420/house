package com.finalproject.realestate.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;

/**
 * 一筆房貸繳款紀錄，對應 {@code mortgage_payments} 表。
 *
 * <p>使用者每按一次「繳房貸」就新增一筆，一次繳一期。補登的期數不會產生紀錄。
 * 一筆房貸可以有很多筆繳款紀錄（多對一）；同一筆房貸的同一期不能繳兩次
 * （資料庫的 {@code UNIQUE (mortgage_id, period)}）。
 *
 * <p>刪除房貸時，它的繳款紀錄會一起被刪除（{@code ON DELETE CASCADE}）。
 */
@Entity
@Table(name = "mortgage_payments")
public class PropertyMortgagePaymentEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 繳款 -> 房貸（多對一）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mortgage_id")
    private PropertyMortgageEntity mortgage;

    private Integer period;
    private BigDecimal amount;
    private Long accountId;

    @Column(insertable = false, updatable = false)
    private LocalDateTime paidAt;

    protected PropertyMortgagePaymentEntity() {
    }

    public Long getId() {
        return id;
    }

    /**
     * 這筆繳款屬於哪一筆房貸。
     *
     * <p>延遲載入：要在交易（{@code @Transactional}）裡呼叫。
     *
     * @return 所屬的房貸
     */
    public PropertyMortgageEntity getMortgage() {
        return mortgage;
    }

    /**
     * 繳的是第幾期，從 1 開始。
     *
     * <p>等於繳款之前的已繳期數 k ＋ 1。例：板橋 k = 65 時按「繳房貸」，這筆紀錄是第 66 期。
     *
     * @return 期數
     */
    public Integer getPeriod() {
        return period;
    }

    /**
     * 這一期實際扣款的金額，單位是元，整數。
     *
     * <p>取自攤還表第 {@link #getPeriod()} 期的應繳金額（最後一期會和每月應繳不同）。
     * 雖然可以從攤還表算出來，仍然存下來當作扣款的歷史紀錄，像發票一樣：
     * 之後計算規則就算改變，過去實際扣過的金額也不會跟著變。
     *
     * @return 扣款金額
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * 從哪個銀行帳戶扣款的帳戶 id。
     *
     * <p>只存編號，不建立關聯（資料表也沒有外鍵），因為目前的帳戶表是暫時的，
     * 合併時會換成組員的帳戶表。
     *
     * @return 扣款帳戶的 id
     */
    public Long getAccountId() {
        return accountId;
    }

    /**
     * 繳款時間，新增紀錄時由 MySQL 自動填入，時間是 UTC。
     *
     * @return 繳款時間（UTC）
     */
    public LocalDateTime getPaidAt() {
        return paidAt;
    }
}