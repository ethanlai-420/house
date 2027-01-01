package com.finalproject.realestate.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * 一筆房貸的原始條件，對應 {@code mortgages} 表。
 *
 * <p>一間房產最多一筆房貸（一對一）；沒有房貸的房產在這張表沒有資料。
 * 每期應繳、剩餘本金等數字不存在這裡，由 {@link com.finalproject.realestate.service.AmortizationTable}
 * 依這些條件算出來。
 *
 * <p>已繳期數 k ＝ {@link #getBackfilledPeriods()} ＋ {@link #getPayments()} 的筆數。
 */
@Entity
@Table(name = "mortgages")
public class PropertyMortgageEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private BigDecimal loanAmount;
    private BigDecimal annualRate;
    private Integer years;
    private LocalDate startDate;
    private Integer backfilledPeriods;

    // 房貸 -> 房產
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id")
    private PropertyEntity property;

    // 房貸 -> 繳款（一對多）
    @OneToMany(mappedBy = "mortgage")
    private List<PropertyMortgagePaymentEntity> payments = new ArrayList<>();

    protected PropertyMortgageEntity() {
    }

    public Long getId() {
        return id;
    }

    /** 這筆房貸是屬於哪一個房產。 */
    public PropertyEntity getProperty() {
        return property;
    }

    /** 貸款金額，單位是元，整數。 */
    public BigDecimal getLoanAmount() {
        return loanAmount;
    }

    /**
     * 年利率，以百分比的數字表示。
     *
     * <p>例：{@code 2.200} 代表 2.2%，不是 0.022。
     *
     * @return 年利率（%）
     */
    public BigDecimal getAnnualRate() {
        return annualRate;
    }

    /** 貸款年數；總期數 ＝ 貸款年數 × 12。 */
    public Integer getYears() {
        return years;
    }

    /**
     * 貸款開始日期，由使用者輸入，可以是過去的日期。
     *
     * <p>第 1 期的繳款月份是開始日期的下一個月。
     *
     * @return 貸款開始日期
     */
    public LocalDate getStartDate() {
        return startDate;
    }

    /**
     * 補登期數：新增房產時，從貸款開始日期算到當天已經過的期數，不扣款。
     *
     * <p>新增後就固定不變；之後只有按「繳房貸」會讓已繳期數增加。
     * <p>以 {@link com.finalproject.realestate.service.mortgage.MortgageCalculator#paidPeriods} 計算。
     *
     * @return 補登期數，0 以上
     */
    public Integer getBackfilledPeriods() {
        return backfilledPeriods;
    }

    /**
     * 這筆房貸的所有繳款紀錄（使用者按「繳房貸」產生的）。
     *
     * <p>延遲載入：要在交易（{@code @Transactional}）裡呼叫。
     *
     * @return 繳款紀錄；沒有繳過時回傳空清單，不會是 {@code null}
     */
    public List<PropertyMortgagePaymentEntity> getPayments() {
        return payments;
    }
}