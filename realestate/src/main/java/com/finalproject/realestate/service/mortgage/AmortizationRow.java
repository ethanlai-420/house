package com.finalproject.realestate.service.mortgage;

import java.math.BigDecimal;

/**
 * 攤還表的一列：某一期的本金、利息、應繳與餘額。
 *
 * <p>
 * 所有金額都是整數元，而且一定符合：
 * <ul>
 * <li>本金 ＋ 利息 ＝ 應繳</li>
 * <li>期初本金 − 本金 ＝ 期末本金</li>
 * </ul>
 *
 * <p>
 * 例：板橋溫馨三房第 1 期
 * → 期初 9,600,000、利息 17,600、應繳 36,451、本金 18,851、期末 9,581,149
 *
 * @param period             第幾期（1～n）
 * @param beginningPrincipal 期初本金（上一期的期末本金；第 1 期是貸款金額）
 * @param interest           該期利息
 * @param payment            該期應繳（一般是 M；最後一期結清零頭，會和 M 不同）
 * @param principal          該期還的本金
 * @param endingPrincipal    期末本金（繳完這一期後的剩餘本金；最後一期是 0）
 */
public record AmortizationRow(
                int period, // 期數
                BigDecimal beginningPrincipal, // 期初本金
                BigDecimal interest, // 當期應繳利息
                BigDecimal payment, // 每期應繳金額
                BigDecimal principal, // 當期應繳本金
                BigDecimal endingPrincipal // 期末本金
) {
}