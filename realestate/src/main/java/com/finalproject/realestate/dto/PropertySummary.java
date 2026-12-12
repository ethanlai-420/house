package com.finalproject.realestate.dto;

import java.math.BigDecimal;

/**
 * 房屋總覽（所有房產加總），{@code GET /api/properties/summary} 回傳的 JSON。
 *
 * <p>
 * 總覽頁 KPI 和總 Dashboard 都讀這支 API。
 * 總 Dashboard：資產加 {@code totalPrice}、負債加 {@code remainingPrincipal}。
 *
 * <p>
 * 例（三筆示範房產）：
 * {@code {"count":3,"totalPrice":30500000,"remainingPrincipal":12617522,"equity":17882478,"ltvPercent":41.4}}
 *
 * @param count              房產筆數
 * @param totalPrice         房產總金額（各房產的自備款 ＋ 貸款金額加總，元）
 * @param remainingPrincipal 總房貸餘額（各房產的剩餘本金加總，元）；沒有房貸時是 0
 * @param equity             總淨值 ＝ totalPrice − remainingPrincipal（元）
 * @param ltvPercent         貸款成數 ＝ remainingPrincipal ÷ totalPrice（%，小數 1 位）；
 *                           沒有房貸時 0.0，沒有房產時 {@code null}
 */
public record PropertySummary(
        int count,
        BigDecimal totalPrice,
        BigDecimal remainingPrincipal,
        BigDecimal equity,
        BigDecimal ltvPercent) {
}