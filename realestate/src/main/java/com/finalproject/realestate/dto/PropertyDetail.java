package com.finalproject.realestate.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 單一房產的明細，供各別房產頁使用。
 *
 * <p>沒有房貸時：{@code remainingPrincipal} 是 0，{@code ltvPercent} 和 {@code mortgage} 是 {@code null}。
 */
public record PropertyDetail(
        long id,
        String name,
        int age,
        String city,
        String district,
        BigDecimal ping,
        BigDecimal totalPrice,
        boolean hasMortgage,
        BigDecimal remainingPrincipal,
        BigDecimal equity,
        BigDecimal ltvPercent,
        Price price,
        Mortgage mortgage) {

    /** 價格資訊；沒有房貸時貸款金額是 0，利率、年限、開始日期是 {@code null}。 */
    public record Price(
            BigDecimal downPayment,
            BigDecimal loanAmount,
            BigDecimal annualRate,
            Integer years,
            LocalDate startDate) {
    }

    /** 房貸摘要；已還清時 {@code next} 是 {@code null}。 */
    public record Mortgage(
            BigDecimal monthlyPayment,
            int paidPeriods,
            int totalPeriods,
            BigDecimal paidPrincipal, // 已還本金
            BigDecimal paidPrincipalPercent, // 已還本金佔比（小數 1 位）
            BigDecimal paidInterest,
            BigDecimal totalInterest, // 總利息
            BigDecimal totalInterestPercent, // 總利息佔比（小數 1 位）
            BigDecimal paidPayment, // 已繳款
            BigDecimal totalPayment, // 預估總繳款
            BigDecimal paidPaymentPercent, // 已繳款佔比（小數 1 位）
            Next next) {
    }

    /** 下一期應繳。 */
    public record Next(
            int period,
            BigDecimal payment,
            BigDecimal principal,
            BigDecimal interest) {
    }
}
