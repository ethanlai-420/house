package com.finalproject.realestate.service;

import java.io.InputStream;
import java.math.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.InputMismatchException;

import org.xml.sax.InputSource;

public class MortgageCalculator {
    // 小數點精確度
    static final int SCALE = 20;

    // 利率轉換方法
    public static BigDecimal monthlyRate(BigDecimal annualRate) {
        return annualRate.divide(new BigDecimal("1200"), SCALE, RoundingMode.HALF_UP);
    }

    // 計算當期應繳金額
    public static BigDecimal payment(BigDecimal loanAmount, BigDecimal annualRate, int periods) {

        // 轉換為月利率
        BigDecimal r = monthlyRate(annualRate);

        // 每期應繳金額
        // factor = (1 + r)^n
        BigDecimal factor = BigDecimal.ONE.add(r).pow(periods);

        // 分子
        BigDecimal numerator = factor.multiply(r);

        // 分母
        BigDecimal denominator = factor.subtract(BigDecimal.ONE);

        // 當期應繳金額(四捨五入)
        BigDecimal m = loanAmount.multiply(numerator.divide(denominator, SCALE, RoundingMode.HALF_UP)).setScale(0,
                RoundingMode.HALF_UP);
        return m;
    }

    // 當期應繳利息=期初本金*月利率
    public static BigDecimal interest(BigDecimal beginningPrincipal, BigDecimal annualRate) {
        BigDecimal r = monthlyRate(annualRate);
        return beginningPrincipal.multiply(r).setScale(0, RoundingMode.HALF_UP);
    }

    // 當期應繳本金=當期應繳金額-當期應繳利息
    public static BigDecimal principal(BigDecimal payment, BigDecimal interest) {
        return payment.subtract(interest).setScale(0, RoundingMode.HALF_UP);
    }

    // 已繳期數：從貸款開始日期到今天，經過的完整月數（0～n）
    public static int paidPeriods(LocalDate startDate, LocalDate today, int totalPeriods) {
        // 計算2個日期相距幾個月
        long paidPeriods = ChronoUnit.MONTHS.between(startDate, today);

        // 期數需在0～totalPeriods範圍內
        paidPeriods = Math.max(0, Math.min(paidPeriods, totalPeriods));
        return (int) paidPeriods;
    }
}
