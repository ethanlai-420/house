package com.finalproject.realestate.dto;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

/**
 * 房貸攤還表，供各別房產頁的「每月本金與利息」長條圖使用。
 *
 * @param currentPeriod 已繳到第幾期（k），0 代表還沒開始繳
 * @param totalPeriods  總期數（n）
 * @param periods       第 1～n 期
 */
public record AmortizationSchedule(
        int currentPeriod,
        int totalPeriods,
        List<Period> periods) {

    /** 一期的資料；{@code month} 是繳款月份，{@code balance} 是繳完這期的房貸餘額。 */
    public record Period(
            int period,
            YearMonth yearMonth,
            BigDecimal principal,
            BigDecimal interest,
            BigDecimal balance) {
    }
}