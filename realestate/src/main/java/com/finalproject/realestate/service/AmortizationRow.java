package com.finalproject.realestate.service;
import java.math.BigDecimal;

public record AmortizationRow(
    int period,  // 期數
    BigDecimal beginningPrincipal,  // 期初本金
    BigDecimal interest,  // 當期應繳利息
    BigDecimal payment,  // 每期應繳金額
    BigDecimal principal, // 當期應繳本金
    BigDecimal endingPrincipal  // 期末本金
) {}
