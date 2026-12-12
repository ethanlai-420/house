package com.finalproject.realestate.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 金額計算用的 {@link BigDecimal} 工具：除法、百分比、四捨五入成整數元。
 *
 * <p>
 * 統一整個模組的小數位數與進位方式（{@link RoundingMode#HALF_UP}），
 * 避免每個地方各自寫 {@code divide}、{@code setScale} 而寫得不一致。
 *
 * <p>
 * 工具類別，只有 static 方法，不能建立物件。
 */
public final class MathTools {
    // 工具類別，不開放建構
    private MathTools() {
    }

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    // 小數點精確度
    private static final int SCALE = 20;

    /**
     * 除法，結果保留小數 20 位、四捨五入。
     *
     * <p>
     * {@code BigDecimal} 遇到除不盡（例如 2.2 ÷ 1200）一定要指定位數，
     * 否則會丟出 {@link ArithmeticException}。20 位足夠讓之後乘上貸款金額、
     * 四捨五入成整數時不受誤差影響。
     *
     * <p>
     * 例：{@code divide(2.2, 1200)} → 0.00183333333333333333
     *
     * @param a 被除數
     * @param b 除數，不能是 0
     * @return a ÷ b（小數 20 位）
     * @throws ArithmeticException 除數是 0 時（程式寫錯，應該在呼叫前就排除）
     */
    public static BigDecimal divide(BigDecimal a, BigDecimal b) {
        if (b.compareTo(BigDecimal.ZERO) == 0) {
            throw new ArithmeticException("除數不能為0");
        }
        return a.divide(b, SCALE, RoundingMode.HALF_UP);
    }

    /**
     * 百分比：part ÷ whole × 100，四捨五入到小數 1 位。
     *
     * <p>
     * 例：{@code percent(1300047, 9600000)} → 13.5
     *
     * <p>
     * whole 是 0 代表「這個比例沒有意義」（例如沒有房貸時的還款進度），
     * 這是正常的業務情況，所以回傳 {@code null}（畫面顯示「—」），不丟例外。
     *
     * @param part  部分
     * @param whole 全部
     * @return 百分比（小數 1 位）；whole 是 0 時為 {@code null}
     */
    public static BigDecimal percent(BigDecimal part, BigDecimal whole) {
        if (whole.compareTo(BigDecimal.ZERO) == 0) {
            return null; // whole 是 0 時回傳 null
        }
        return MathTools.divide(part, whole).multiply(HUNDRED).setScale(1, RoundingMode.HALF_UP);
    }

    /**
     * 四捨五入成整數元。
     *
     * <p>
     * 銀行算法中，每月應繳和每期利息都要四捨五入成整數，
     * 這樣攤還表的每個數字都是整數，加總時一定加得起來。
     *
     * <p>
     * 例：29,971.21463 → 29,971；15,216.5 → 15,217
     *
     * @param dollar 金額（可以有小數）
     * @return 四捨五入後的整數金額（小數位數 0）
     */
    public static BigDecimal roundInt(BigDecimal dollar) {
        return dollar.setScale(0, RoundingMode.HALF_UP);
    }
}
