package com.finalproject.realestate.service.mortgage;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

public class MortgageCalculatorTest {
    @Test
    void payment_板橋溫馨三房() {
        // 板橋溫馨三房
        // 貸款金額：9,600,000元
        // 年利率：2.2%
        // 期數：30年(360期)
        // 每期應繳金額：36,451元

        // 1. 準備
        BigDecimal loanAmount = new BigDecimal("9600000");
        BigDecimal annualRate = new BigDecimal("2.2");
        int periods = 360;

        // 2. 執行
        BigDecimal payment = MortgageCalculator.payment(loanAmount, annualRate, periods);

        // 3. 比對
        assertEquals(new BigDecimal("36451"), payment);
    }

    @Test
    void payment_竹北電梯華廈() {
        // 竹北電梯華廈
        // 貸款金額：7,000,000元
        // 年利率：1.9%
        // 期數：20年(240期)
        // 每期應繳金額：35,081元

        // 1. 準備
        BigDecimal loanAmount = new BigDecimal("7000000");
        BigDecimal annualRate = new BigDecimal("1.9");
        int periods = 240;

        // 2. 執行
        BigDecimal payment = MortgageCalculator.payment(loanAmount, annualRate, periods);

        // 3. 比對
        assertEquals(new BigDecimal("35081"), payment);
    }

    @Nested
    class 日期間隔期數測試 {
        /*
        paidPeriods 測試案例：從貸款開始日期到今天，經過的完整月數（夾在 0～n）
        測試             開始日期      今天          n     預期
        一般             2018-04-15   2026-11-18   240   103
        繳款日前一天      2018-04-15   2026-11-14   240   102   （還差一天才滿 103 個月）
        繳款日當天        2018-04-15   2026-11-15   240   103   （繳款日當天就算）
        今天剛開始        2026-12-08   2026-12-08   360   0     （還沒滿一個月）
        開始日期在未來     2027-03-15   2026-11-18   360   0     （between 是負數，夾成 0）
        很久以前、已繳完   2000-01-15   2026-11-18   240   240   （between 是 322，夾成 n）
        */

        @Test
        void 一般() {
            assertEquals(103,
                    MortgageCalculator.paidPeriods(LocalDate.of(2018, 4, 15), LocalDate.of(2026, 11, 18), 240));
        }

        @Test
        void 繳款日前一天() {
            assertEquals(102,
                    MortgageCalculator.paidPeriods(LocalDate.of(2018, 4, 15), LocalDate.of(2026, 11, 14), 240));
        }

        @Test
        void 繳款日當天() {
            assertEquals(103,
                    MortgageCalculator.paidPeriods(LocalDate.of(2018, 4, 15), LocalDate.of(2026, 11, 15), 240));
        }

        @Test
        void 今天剛開始() {
            assertEquals(0,
                    MortgageCalculator.paidPeriods(LocalDate.of(2026, 12, 8), LocalDate.of(2026, 12, 8), 360));
        }

        @Test
        void 開始日期在未來() {
            assertEquals(0,
                    MortgageCalculator.paidPeriods(LocalDate.of(2027, 3, 15), LocalDate.of(2026, 11, 18), 360));
        }

        @Test
        void 已繳完() {
            assertEquals(240,
                    MortgageCalculator.paidPeriods(LocalDate.of(2000, 1, 15), LocalDate.of(2026, 11, 18), 240));
        }
    }
}