package com.finalproject.realestate.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public record MortgageStatus(
        int paidPeriods, // 已繳期數 k
        int totalPeriods, // 總期數 n

        // 本金區塊
        BigDecimal remainingPrincipal, // 剩餘本金
        BigDecimal paidPrincipal, // 已還本金
        BigDecimal paidPrincipalPercent, // 已還本金佔比（小數 1 位）

        // 利息區塊
        BigDecimal paidInterest, // 已繳利息
        BigDecimal totalInterest, // 總利息
        BigDecimal totalInterestPercent, // 總利息佔比（小數 1 位）

        // 總繳款（本金+利息）
        BigDecimal paidPayment, // 已繳款
        BigDecimal totalPayment, // 預估總繳款
        BigDecimal paidPaymentPercent, // 已繳款佔比（小數 1 位）

        AmortizationRow nextRow // 下一期攤還資訊（已還清時是 null）
) {
    public static MortgageStatus of(List<AmortizationRow> table, int k) {
        // 取得第k期的期數
        int paidPeriods = k;

        // 取得總期數
        int totalPeriods = table.size();

        // 取得總貸款
        BigDecimal loanAmount = table.get(0).beginningPrincipal();

        // 取得第k期的剩餘本金（第0期代表貸款未滿1個月，尚未開始繳納）
        BigDecimal remainingPrincipal = k == 0 ? table.get(k).beginningPrincipal()
                : table.get(k - 1).endingPrincipal();

        // 取得第k期已還本金 = 總貸款 - 第k期剩餘本金
        BigDecimal paidPrincipal = loanAmount.subtract(remainingPrincipal);

        // 加總用變數
        BigDecimal paidInterest = BigDecimal.ZERO; // 第k期的已繳利息
        BigDecimal paidPayment = BigDecimal.ZERO; // 第k期的已繳款
        BigDecimal totalInterest = BigDecimal.ZERO; // 預估總利息
        BigDecimal totalPayment = BigDecimal.ZERO; // 預估總繳款

        // 計算累計值（累計至第k期 & 累計至期末）
        for (int i = 0; i < table.size(); i++) {
            AmortizationRow row = table.get(i);

            // 累計至k期(加總至paidInterest、paidPayment)
            if (i < k) {
                paidInterest = paidInterest.add(row.interest());
                paidPayment = paidPayment.add(row.payment());
            }

            // 累計至期末(加總至totalInterest、totalPayment)
            totalInterest = totalInterest.add(row.interest());
            totalPayment = totalPayment.add(row.payment());
        }

        // 比例：本金還款進度% = 第k期已還本金 / 總貸款
        BigDecimal paidPrincipalPercent = paidPrincipal
                .divide(loanAmount, MortgageCalculator.SCALE, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100")).setScale(1, RoundingMode.HALF_UP);

        // 比例：總利息佔比% = 總利息 / 總貸款
        BigDecimal totalInterestPercent = totalInterest.divide(loanAmount, MortgageCalculator.SCALE,
                RoundingMode.HALF_UP).multiply(new BigDecimal("100")).setScale(1, RoundingMode.HALF_UP);

        // 比例：總繳款進度% = 第k期累計繳款 / 預估總繳款
        BigDecimal paidPaymentPercent = paidPayment
                .divide(totalPayment, MortgageCalculator.SCALE, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100")).setScale(1, RoundingMode.HALF_UP);

        // 下一期攤還資訊（k+1期）
        AmortizationRow nextRow = k <= table.size() - 1 ? table.get(k) : null;

        // 建構record MortgageStatus，帶入上述參數
        return new MortgageStatus(paidPeriods, totalPeriods, remainingPrincipal, paidPrincipal,
                paidPrincipalPercent,
                paidInterest, totalInterest, totalInterestPercent, paidPayment, totalPayment,
                paidPaymentPercent,
                nextRow);
    }
}