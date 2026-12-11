package com.finalproject.realestate.service;

import java.math.BigDecimal;

public record PropertyInformation(
        // 基本資訊
        String name, // 房產名稱
        String city, // 城市 
        String district, // 行政區
        int age, // 屋齡
        BigDecimal area, // 坪數

        //價格資訊
        BigDecimal downPayment, // 自備款
        BigDecimal loanAmount, // 房貸金額

        // 房貸條件
        BigDecimal annualRate, // 年利率
        Integer years, // 貸款年數

        // 資產建立時的已繳期數
        Integer paidPeriods) {

    // 總價 ＝ 自備款 ＋ 貸款金額
    public BigDecimal totalPrice() {
        return downPayment.add(loanAmount);
    }

    // 判斷有沒有房貸 ＝ 貸款金額 > 0
    public boolean hasMortgage() {
        return loanAmount.compareTo(BigDecimal.ZERO) > 0;
    }
}
