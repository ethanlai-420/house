package com.finalproject.realestate.service.mortgage;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 攤還表產生器：依銀行算法產生第 1～n 期的完整攤還表。
 *
 * <p>
 * 房貸的所有數字（剩餘本金、已繳利息、總利息、下一期…）
 * 都從這張表取值或加總，由 {@link MortgageStatus#of} 負責。
 */
public class AmortizationTable {
    // 不開放建構
    private AmortizationTable() {
    }

    /**
     * 產生完整的攤還表，一期一列，共 years × 12 列。
     *
     * <p>
     * 每一期的算法（開發附錄 5.1）：
     * <ol>
     * <li>期初本金 ＝ 上一期的期末本金（第 1 期是貸款金額）</li>
     * <li>利息 ＝ 期初本金 × 月利率，四捨五入成整數</li>
     * <li>應繳 ＝ M；<b>最後一期</b> ＝ 期初本金 ＋ 利息（結清零頭）</li>
     * <li>本金 ＝ 應繳 − 利息</li>
     * <li>期末本金 ＝ 期初本金 − 本金（最後一期一定是 0）</li>
     * </ol>
     *
     * <p>
     * 例：9,600,000、2.2%、30 年 → 360 列；
     * 第 360 期本金 36,532 ＋ 利息 67 ＝ 應繳 36,599（比 M 的 36,451 多，是結清的零頭）。
     *
     * @param loanAmount 貸款金額（元），必須大於 0
     * @param annualRate 年利率（%），必須大於 0
     * @param years      貸款年限
     * @return 攤還表，第 0 個元素是第 1 期
     */
    public static List<AmortizationRow> generateTable(BigDecimal loanAmount, BigDecimal annualRate, int years) {
        // 宣告空白rows，放入AmortizationRow
        List<AmortizationRow> table = new ArrayList<>();

        // 期數
        int periods = years * 12;

        // 每期應繳金額
        BigDecimal monthlyPayment = MortgageCalculator.payment(loanAmount, annualRate, periods);

        // 期末本金：初始值設定為貸款金額，放在迴圈外
        BigDecimal endingPrincipal = loanAmount;

        // 迴圈計算每期的攤還資訊
        for (int i = 1; i <= periods; i++) {
            // 期數
            int period = i;

            // 期初本金：第一期期初本金 = 第0期的期末本金（貸款金額）；其他期數 = 前期的期末本金
            BigDecimal beginningPrincipal = endingPrincipal;

            // 當期應繳利息
            BigDecimal interest = MortgageCalculator.interest(beginningPrincipal, annualRate);

            // 當期應繳金額：其他期數則使用公式計算；最後一期應繳金額 = 期初本金 + 當期應繳利息
            BigDecimal payment = i != periods ? monthlyPayment : beginningPrincipal.add(interest);

            // 當期應繳本金
            BigDecimal principal = MortgageCalculator.principal(payment, interest);

            // 期末本金：期初本金 - 當期應繳本金
            endingPrincipal = beginningPrincipal.subtract(principal);

            // 將每期的攤還資訊加入rows
            table.add(new AmortizationRow(period, beginningPrincipal, interest, payment, principal, endingPrincipal));
        }
        return table;
    }
}