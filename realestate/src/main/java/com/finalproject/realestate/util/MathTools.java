package com.finalproject.realestate.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class MathTools {
    // 工具類別，不開放建構
    private MathTools() {
    }

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    // 小數點精確度
    private static final int SCALE = 20;

    // 除法：保留 SCALE 位小數，四捨五入
    public static BigDecimal divide(BigDecimal a, BigDecimal b) {
        if (b.compareTo(BigDecimal.ZERO) == 0) {
            throw new ArithmeticException("除數不能為0");
        }
        return a.divide(b, SCALE, RoundingMode.HALF_UP);
    }

    // 百分比：（a / b * 100；一律取小數點第1位）
    public static BigDecimal percent(BigDecimal part, BigDecimal whole) {
        if (whole.compareTo(BigDecimal.ZERO) == 0) {
            return null; // whole 是 0 時回傳 null
        }
        return MathTools.divide(part, whole).multiply(HUNDRED).setScale(1, RoundingMode.HALF_UP);
    }

    // 四捨五入成整數元
    public static BigDecimal roundInt(BigDecimal dollar) {
        return dollar.setScale(0, RoundingMode.HALF_UP);
    }
}
