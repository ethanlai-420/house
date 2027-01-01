package com.finalproject.realestate.service.mortgage;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import com.finalproject.realestate.util.MathTools;

/**
 * 房貸計算器：本息平均攤還（銀行算法）的單期公式。
 *
 * <p>
 * 只負責「一期」的計算：月利率、每月應繳、該期利息、該期本金、已繳期數。
 * 把這些組合成完整的攤還表，由 {@link AmortizationTable} 負責。
 *
 * <p>
 * 銀行算法規則（開發附錄 5.1）：
 * <ul>
 * <li>每月應繳 M、每期利息都四捨五入成整數元</li>
 * <li>每期本金 ＝ M − 利息</li>
 * <li>最後一期把剩餘零頭結清（在 {@link AmortizationTable} 處理）</li>
 * </ul>
 *
 * <p>
 * 所有方法都是 static，而且<b>不呼叫 {@code LocalDate.now()}</b>：
 * 「今天」由呼叫的人傳進來，測試時才能固定日期。
 */
public class MortgageCalculator {
    // 不開放建構
    private MortgageCalculator() {
    }

    /**
     * 年利率（%）轉換成月利率：年利率 ÷ 100 ÷ 12。
     *
     * <p>
     * 例：2.2 → 0.00183333333333333333
     *
     * @param annualRate 年利率，單位是 %（2.2 代表 2.2%）
     * @return 月利率（小數，小數 20 位）
     */
    public static BigDecimal monthlyRate(BigDecimal annualRate) {
        return MathTools.divide(annualRate, new BigDecimal("1200"));
    }

    /**
     * 每月應繳金額 M（本息平均攤還），四捨五入成整數元。
     *
     * <pre>
     *          (1+r)^n × r
     * M = P × ──────────────
     *          (1+r)^n − 1
     * </pre>
     *
     * <p>
     * 例：9,600,000、2.2%、360 期 → 36,451
     *
     * <p>
     * 這是一般每期的應繳金額；最後一期會因為結清零頭而不同，
     * 實際金額看攤還表最後一列。
     *
     * @param loanAmount 貸款金額 P（元）
     * @param annualRate 年利率（%），必須大於 0
     * @param periods    總期數 n（年 × 12）
     * @return 每月應繳 M（整數元）
     */
    public static BigDecimal payment(BigDecimal loanAmount, BigDecimal annualRate, int periods) {

        // 轉換為月利率
        BigDecimal r = monthlyRate(annualRate);

        // factor = (1 + r)^n
        BigDecimal factor = BigDecimal.ONE.add(r).pow(periods);

        // 分子
        BigDecimal numerator = factor.multiply(r);

        // 分母
        BigDecimal denominator = factor.subtract(BigDecimal.ONE);

        // 當期應繳金額(四捨五入)
        BigDecimal m = MathTools.roundInt(loanAmount.multiply(MathTools.divide(numerator, denominator)));
        return m;
    }

    /**
     * 該期利息 ＝ 期初本金 × 月利率，四捨五入成整數元。
     *
     * <p>
     * 例：板橋第 1 期，9,600,000 × 0.0018333… → 17,600
     *
     * @param beginningPrincipal 該期的期初本金（上一期的期末本金）
     * @param annualRate         年利率（%）
     * @return 該期利息（整數元）
     */
    public static BigDecimal interest(BigDecimal beginningPrincipal, BigDecimal annualRate) {
        BigDecimal r = monthlyRate(annualRate);
        return beginningPrincipal.multiply(r).setScale(0, RoundingMode.HALF_UP);
    }

    /**
     * 該期本金 ＝ 該期應繳 − 該期利息。
     *
     * <p>
     * 例：板橋第 1 期，36,451 − 17,600 → 18,851
     *
     * @param payment  該期應繳（一般是 M；最後一期是期初本金 ＋ 利息）
     * @param interest 該期利息
     * @return 該期還的本金（整數元）
     */
    public static BigDecimal principal(BigDecimal payment, BigDecimal interest) {
        return payment.subtract(interest).setScale(0, RoundingMode.HALF_UP);
    }

    /**
     * 已繳期數：從貸款開始日期到 today 經過的<b>完整月數</b>，限制在 0～totalPeriods。
     *
     * <p>
     * 繳款日當天就算繳了那一期（例：2021-06-15 開始，2021-07-15 → 1 期，2021-07-14 → 0 期）。
     * 開始日期在未來 → 0；超過總期數 → totalPeriods（已還清）。
     *
     * <p>
     * 例：2021-06-15 → 2026-11-18，360 期 → 65
     *
     * <p>
     * 步驟 4 之後只在<b>新增房產時</b>用來算「補登期數」，
     * 之後的期數由繳款紀錄增加（開發附錄 5.4）。
     *
     * @param startDate    貸款開始日期
     * @param today        今天（由 Service 用台灣時區取得後傳入）
     * @param totalPeriods 總期數 n
     * @return 已繳期數 k（0～n）
     */
    public static int paidPeriods(LocalDate startDate, LocalDate today, int totalPeriods) {
        // 計算2個日期相距幾個月
        long paidPeriods = ChronoUnit.MONTHS.between(startDate, today);

        // 期數需在0～totalPeriods範圍內
        paidPeriods = Math.max(0, Math.min(paidPeriods, totalPeriods));
        return (int) paidPeriods;
    }
}