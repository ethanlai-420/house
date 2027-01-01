package com.finalproject.realestate.service.context;

import java.math.BigDecimal;

/**
 * 房產資訊：計算用的房產資料，由資料庫的房產與房貸轉換而來
 * <p>計算房產總價 = {@code downPayment} + {@code loanAmount}
 * <p>沒有房貸時：{@code loanAmount} 是 0，{@code annualRate}、{@code years}、{@code paidPeriods} 是 {@code null}。
 * 
 * @param name          房產名稱
 * @param city          城市
 * @param district      行政區
 * @param age           屋齡
 * @param area          坪數（坪）
 * @param downPayment   自備款（元）
 * @param loanAmount    房貸金額（元），沒有房貸為0
 * @param annualRate    年利率（%），例：{@code 2.2}代表 2.2%
 * @param years         貸款年數
 * @param paidPeriods   已繳期數 k ＝ 補登期數 ＋ 繳款紀錄筆數
 */
public record PropertyInformation(
        // 基本資訊
        String name,
        String city,
        String district,
        int age,
        BigDecimal area,

        //價格資訊
        BigDecimal downPayment,
        BigDecimal loanAmount,

        // 房貸條件
        BigDecimal annualRate,
        Integer years,
        Integer paidPeriods) {

    /** 總價 ＝ 自備款 ＋ 貸款金額（元）。 */
    public BigDecimal totalPrice() {
        return downPayment.add(loanAmount);
    }

    /** 貸款金額大於 0 就是有房貸。 */
    public boolean hasMortgage() {
        return loanAmount.compareTo(BigDecimal.ZERO) > 0;
    }
}