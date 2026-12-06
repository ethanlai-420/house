package com.finalproject.realestate.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

public class AmortizationTableTest {

    @Nested
    class 板橋溫馨三房 {
        // 貸款金額：9,600,000元
        // 年利率：2.2%
        // 期數：30年(360期)
        // 每期應繳金額：36,451元
        BigDecimal loanAmount = new BigDecimal("9600000");
        BigDecimal annualRate = new BigDecimal("2.2");
        int years = 30;

        @Test
        void 第1期() {
            // 1. 執行
            List<AmortizationRow> table = AmortizationTable.generateTable(loanAmount, annualRate, years);
            AmortizationRow row = table.get(0); // 取得第1期的攤還資訊

            // 2. 比對
            assertEquals(1, row.period()); // 期數
            assertEquals(new BigDecimal("9600000"), row.beginningPrincipal()); // 期初本金
            assertEquals(new BigDecimal("17600"), row.interest()); // 當期應繳利息
            assertEquals(new BigDecimal("36451"), row.payment()); // 每期應繳金額
            assertEquals(new BigDecimal("18851"), row.principal()); // 當期應繳本金
            assertEquals(new BigDecimal("9581149"), row.endingPrincipal()); // 期末本金
        }

        @Test
        void 第180期() {
            // 1. 執行
            List<AmortizationRow> table = AmortizationTable.generateTable(loanAmount, annualRate, years);
            AmortizationRow row = table.get(179); // 取得第180期的攤還資訊

            // 2. 比對
            assertEquals(180, row.period()); // 期數
            assertEquals(new BigDecimal("5610414"), row.beginningPrincipal()); // 期初本金
            assertEquals(new BigDecimal("10286"), row.interest()); // 當期應繳利息
            assertEquals(new BigDecimal("36451"), row.payment()); // 每期應繳金額
            assertEquals(new BigDecimal("26165"), row.principal()); // 當期應繳本金
            assertEquals(new BigDecimal("5584249"), row.endingPrincipal()); // 期末本金
        }

        @Test
        void 第65期_房貸餘額() {
            // 1. 執行
            List<AmortizationRow> table = AmortizationTable.generateTable(loanAmount, annualRate, years);
            AmortizationRow row = table.get(64); // 取得第65期的攤還資訊

            // 2. 比對
            assertEquals(new BigDecimal("8299953"), row.endingPrincipal()); // 期末本金
        }

        @Test
        void 第360期_期末結清() {
            // 1. 執行
            List<AmortizationRow> table = AmortizationTable.generateTable(loanAmount, annualRate, years);
            AmortizationRow row = table.get(359); // 取得第360期的攤還資訊

            // 2. 比對
            assertEquals(360, row.period()); // 期數
            assertEquals(new BigDecimal("36532"), row.beginningPrincipal()); // 期初本金
            assertEquals(new BigDecimal("67"), row.interest()); // 當期應繳利息
            assertEquals(new BigDecimal("36599"), row.payment()); // 每期應繳金額
            assertEquals(new BigDecimal("36532"), row.principal()); // 當期應繳本金
            assertEquals(BigDecimal.ZERO, row.endingPrincipal()); // 期末本金
        }

        @Test
        void 跨期測試() {
            // 1. 執行
            List<AmortizationRow> table = AmortizationTable.generateTable(loanAmount, annualRate, years);

            // 2. 每期應繳金額、期末本金
            for (AmortizationRow row : table) {
                // 每期應繳金額 ＝ 當期應繳本金 ＋ 當期應繳利息
                assertEquals(row.payment(), row.principal().add(row.interest()));

                // 期末本金 ＝ 期初本金 − 當期應繳本金
                assertEquals(row.endingPrincipal(), row.beginningPrincipal().subtract(row.principal()));
            }

            // 3. 全部的本金加起來 ＝ 貸款金額
            BigDecimal totalPrincipal = BigDecimal.ZERO;
            for (AmortizationRow row : table) {
                totalPrincipal = totalPrincipal.add(row.principal());
            }
            assertEquals(loanAmount, totalPrincipal);

            // 4. 鄰近2期
            for (int i = 0; i < table.size(); i++) {
                // 這一期的期末本金 ＝ 下一期的期初本金
                if (i < table.size() - 1) {
                    AmortizationRow currentRow = table.get(i);
                    AmortizationRow nextRow = table.get(i + 1);
                    assertEquals(currentRow.endingPrincipal(), nextRow.beginningPrincipal());
                } else {
                    // 最後一期的期末本金 ＝ 0
                    assertEquals(BigDecimal.ZERO, table.get(i).endingPrincipal());
                }
            }
        }
    }

    @Nested
    class 竹北電梯華廈 {
        // 貸款金額：7,000,000元
        // 年利率：1.9%
        // 期數：20年(240期)
        // 每期應繳金額：35,081元
        BigDecimal loanAmount = new BigDecimal("7000000");
        BigDecimal annualRate = new BigDecimal("1.9");
        int years = 20;

        @Test
        void 第1期() {
            // 1. 執行
            List<AmortizationRow> table = AmortizationTable.generateTable(loanAmount, annualRate, years);
            AmortizationRow row = table.get(0); // 取得第1期的攤還資訊

            // 2. 比對
            assertEquals(1, row.period()); // 期數
            assertEquals(new BigDecimal("7000000"), row.beginningPrincipal()); // 期初本金
            assertEquals(new BigDecimal("11083"), row.interest()); // 當期應繳利息
            assertEquals(new BigDecimal("35081"), row.payment()); // 每期應繳金額
            assertEquals(new BigDecimal("23998"), row.principal()); // 當期應繳本金
            assertEquals(new BigDecimal("6976002"), row.endingPrincipal()); // 期末本金
        }

        @Test
        void 第180期() {
            // 1. 執行
            List<AmortizationRow> table = AmortizationTable.generateTable(loanAmount, annualRate, years);
            AmortizationRow row = table.get(179); // 取得第180期的攤還資訊

            // 2. 比對
            assertEquals(180, row.period()); // 期數
            assertEquals(new BigDecimal("2038378"), row.beginningPrincipal()); // 期初本金
            assertEquals(new BigDecimal("3227"), row.interest()); // 當期應繳利息
            assertEquals(new BigDecimal("35081"), row.payment()); // 每期應繳金額
            assertEquals(new BigDecimal("31854"), row.principal()); // 當期應繳本金
            assertEquals(new BigDecimal("2006524"), row.endingPrincipal()); // 期末本金
        }

        @Test
        void 第65期_房貸餘額() {
            // 1. 執行
            List<AmortizationRow> table = AmortizationTable.generateTable(loanAmount, annualRate, years);
            AmortizationRow row = table.get(64); // 取得第65期的攤還資訊

            // 2. 比對
            assertEquals(new BigDecimal("5358426"), row.endingPrincipal()); // 期末本金
        }

        @Test
        void 第240期_期末結清() {
            // 1. 執行
            List<AmortizationRow> table = AmortizationTable.generateTable(loanAmount, annualRate, years);
            AmortizationRow row = table.get(239); // 取得第360期的攤還資訊

            // 2. 比對
            assertEquals(240, row.period()); // 期數
            assertEquals(new BigDecimal("35096"), row.beginningPrincipal()); // 期初本金
            assertEquals(new BigDecimal("56"), row.interest()); // 當期應繳利息
            assertEquals(new BigDecimal("35152"), row.payment()); // 每期應繳金額
            assertEquals(new BigDecimal("35096"), row.principal()); // 當期應繳本金
            assertEquals(BigDecimal.ZERO, row.endingPrincipal()); // 期末本金
        }

        @Test
        void 跨期測試() {
            // 1. 執行
            List<AmortizationRow> table = AmortizationTable.generateTable(loanAmount, annualRate, years);

            // 2. 每期應繳金額、期末本金
            for (AmortizationRow row : table) {
                // 每期應繳金額 ＝ 當期應繳本金 ＋ 當期應繳利息
                assertEquals(row.payment(), row.principal().add(row.interest()));

                // 期末本金 ＝ 期初本金 − 當期應繳本金
                assertEquals(row.endingPrincipal(), row.beginningPrincipal().subtract(row.principal()));
            }

            // 3. 全部的本金加起來 ＝ 貸款金額
            BigDecimal totalPrincipal = BigDecimal.ZERO;
            for (AmortizationRow row : table) {
                totalPrincipal = totalPrincipal.add(row.principal());
            }
            assertEquals(loanAmount, totalPrincipal);

            // 4. 鄰近2期
            for (int i = 0; i < table.size(); i++) {
                // 這一期的期末本金 ＝ 下一期的期初本金
                if (i < table.size() - 1) {
                    AmortizationRow currentRow = table.get(i);
                    AmortizationRow nextRow = table.get(i + 1);
                    assertEquals(currentRow.endingPrincipal(), nextRow.beginningPrincipal());
                } else {
                    // 最後一期的期末本金 ＝ 0
                    assertEquals(BigDecimal.ZERO, table.get(i).endingPrincipal());
                }
            }
        }
    }
}