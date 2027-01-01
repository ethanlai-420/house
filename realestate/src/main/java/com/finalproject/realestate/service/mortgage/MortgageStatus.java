package com.finalproject.realestate.service.mortgage;

import java.math.BigDecimal;
import java.util.List;

import com.finalproject.realestate.util.MathTools;

/**
 * 房貸狀態：繳完第 k 期之後的快照。
 *
 * <p>
 * 從攤還表取值或加總得到，所有金額都是整數，所以一定加得起來：
 * <ul>
 * <li>已還本金 ＋ 剩餘本金 ＝ 貸款金額</li>
 * <li>已還本金 ＋ 已繳利息 ＝ 已繳款</li>
 * <li>貸款金額 ＋ 總利息 ＝ 總繳款</li>
 * </ul>
 *
 * <p>
 * 用在 summary 的房貸餘額、各別房產頁的房貸摘要與下一期應繳。
 * 要看全部期數請用 {@link AmortizationTable#generateTable}。
 *
 * @param paidPeriods          已繳期數 k（0～n）
 * @param totalPeriods         總期數 n
 * @param remainingPrincipal   剩餘本金（房貸餘額）
 * @param paidPrincipal        已還本金
 * @param paidPrincipalPercent 已還本金 ÷ 貸款金額（%，小數 1 位）
 * @param paidInterest         已繳利息（第 1～k 期加總）
 * @param totalInterest        總利息（第 1～n 期加總）
 * @param totalInterestPercent 總利息 ÷ 貸款金額（%，小數 1 位）
 * @param paidPayment          已繳款（第 1～k 期應繳加總）
 * @param totalPayment         總繳款（第 1～n 期應繳加總）
 * @param paidPaymentPercent   已繳款 ÷ 總繳款（%，小數 1 位）
 * @param nextRow              下一期（第 k+1 期）；已還清時為 {@code null}
 */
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
        /**
         * 從攤還表算出繳完第 k 期的房貸狀態。
         *
         * <p>
         * 例：板橋溫馨三房（9,600,000、2.2%、30 年），k = 65
         * → 剩餘本金 8,299,953、已繳利息 1,069,268、下一期本金 21,234 ＋ 利息 15,217。
         *
         * @param table 完整的攤還表（第 1～n 期），由 {@link AmortizationTable#generateTable} 產生
         * @param k     已繳期數，0～n；0 表示還沒開始繳，n 表示已還清
         * @return 繳完第 k 期的房貸狀態
         */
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
                BigDecimal paidPrincipalPercent = MathTools.percent(paidPrincipal, loanAmount);

                // 比例：總利息佔比% = 總利息 / 總貸款
                BigDecimal totalInterestPercent = MathTools.percent(totalInterest, loanAmount);

                // 比例：總繳款進度% = 第k期累計繳款 / 預估總繳款
                BigDecimal paidPaymentPercent = MathTools.percent(paidPayment, totalPayment);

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