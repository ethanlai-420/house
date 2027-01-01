package com.finalproject.realestate.service.mortgage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

public class MortgageStatusTest {
    @Nested
    class 板橋溫馨三房 {
        // 貸款金額：9,600,000元
        // 年利率：2.2%
        // 期數：30年(360期)
        // 每期應繳金額：36,451元
        BigDecimal loanAmount = new BigDecimal("9600000");
        BigDecimal annualRate = new BigDecimal("2.2");
        int years = 30;

        // 建立整個攤還表
        List<AmortizationRow> table = AmortizationTable.generateTable(loanAmount, annualRate, years);

        @Test
        void 第0期() {
            int k = 0;
            // 1. 建立第0期房貸資訊
            MortgageStatus status = MortgageStatus.of(table, k);

            // 2. 比對
            assertEquals(k, status.paidPeriods()); // 已繳期數 k
            assertEquals(years * 12, status.totalPeriods()); // 總期數 n

            assertEquals(new BigDecimal("9600000"), status.remainingPrincipal()); // 第0期剩餘本金
            assertEquals(new BigDecimal("0"), status.paidPrincipal()); // 第0期已還本金
            assertEquals(new BigDecimal("0.0"), status.paidPrincipalPercent()); // 已還本金佔比（小數 1 位）

            assertEquals(new BigDecimal("0"), status.paidInterest()); // 第0期已繳利息
            assertEquals(new BigDecimal("3522508"), status.totalInterest()); // 預估總利息
            assertEquals(new BigDecimal("36.7"), status.totalInterestPercent()); // 總利息佔比（小數 1 位）

            assertEquals(new BigDecimal("0"), status.paidPayment()); // 第0期已繳款
            assertEquals(new BigDecimal("13122508"), status.totalPayment()); // 預估總繳款
            assertEquals(new BigDecimal("0.0"), status.paidPaymentPercent()); // 已繳款佔比（小數 1 位）

            assertEquals(k + 1, status.nextRow().period()); // 下一期期數
            assertEquals(new BigDecimal("36451"), status.nextRow().payment()); // 下一期應繳金額
            assertEquals(new BigDecimal("18851"), status.nextRow().principal()); // 下一期應繳本金
            assertEquals(new BigDecimal("17600"), status.nextRow().interest()); // 下一期應繳利息
        }

        @Test
        void 第65期() {
            int k = 65;
            // 1. 建立第65期房貸資訊
            MortgageStatus status = MortgageStatus.of(table, k);

            // 2. 比對
            assertEquals(k, status.paidPeriods()); // 已繳期數 k
            assertEquals(years * 12, status.totalPeriods()); // 總期數 n

            assertEquals(new BigDecimal("8299953"), status.remainingPrincipal()); // 第65期剩餘本金
            assertEquals(new BigDecimal("1300047"), status.paidPrincipal()); // 第65期已還本金
            assertEquals(new BigDecimal("13.5"), status.paidPrincipalPercent()); // 已還本金佔比（小數 1 位）

            assertEquals(new BigDecimal("1069268"), status.paidInterest()); // 第65期已繳利息
            assertEquals(new BigDecimal("3522508"), status.totalInterest()); // 預估總利息
            assertEquals(new BigDecimal("36.7"), status.totalInterestPercent()); // 總利息佔比（小數 1 位）

            assertEquals(new BigDecimal("2369315"), status.paidPayment()); // 第65期已繳款
            assertEquals(new BigDecimal("13122508"), status.totalPayment()); // 預估總繳款
            assertEquals(new BigDecimal("18.1"), status.paidPaymentPercent()); // 已繳款佔比（小數 1 位）

            assertEquals(k + 1, status.nextRow().period()); // 下一期期數
            assertEquals(new BigDecimal("36451"), status.nextRow().payment()); // 下一期應繳金額
            assertEquals(new BigDecimal("21234"), status.nextRow().principal()); // 下一期應繳本金
            assertEquals(new BigDecimal("15217"), status.nextRow().interest()); // 下一期應繳利息
        }

        @Test
        void 第360期() {
            int k = 360;
            // 1. 建立第360期房貸資訊
            MortgageStatus status = MortgageStatus.of(table, k);

            // 2. 比對
            assertEquals(k, status.paidPeriods()); // 已繳期數 k
            assertEquals(years * 12, status.totalPeriods()); // 總期數 n

            assertEquals(new BigDecimal("0"), status.remainingPrincipal()); // 第360期剩餘本金
            assertEquals(new BigDecimal("9600000"), status.paidPrincipal()); // 第360期已還本金
            assertEquals(new BigDecimal("100.0"), status.paidPrincipalPercent()); // 已還本金佔比（小數 1 位）

            assertEquals(new BigDecimal("3522508"), status.paidInterest()); // 第360期已繳利息
            assertEquals(new BigDecimal("3522508"), status.totalInterest()); // 預估總利息
            assertEquals(new BigDecimal("36.7"), status.totalInterestPercent()); // 總利息佔比（小數 1 位）

            assertEquals(new BigDecimal("13122508"), status.paidPayment()); // 第360期已繳款
            assertEquals(new BigDecimal("13122508"), status.totalPayment()); // 預估總繳款
            assertEquals(new BigDecimal("100.0"), status.paidPaymentPercent()); // 已繳款佔比（小數 1 位）

            assertNull(status.nextRow()); // 已還清，沒有下一期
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

        // 建立整個攤還表
        List<AmortizationRow> table = AmortizationTable.generateTable(loanAmount, annualRate, years);

        @Test
        void 第103期() {
            int k = 103;
            // 1. 建立第103期房貸資訊
            MortgageStatus status = MortgageStatus.of(table, k);

            // 2. 比對
            assertEquals(k, status.paidPeriods()); // 已繳期數 k
            assertEquals(years * 12, status.totalPeriods()); // 總期數 n

            assertEquals(new BigDecimal("4317569"), status.remainingPrincipal()); // 第103期剩餘本金
            assertEquals(new BigDecimal("2682431"), status.paidPrincipal()); // 第103期已還本金
            assertEquals(new BigDecimal("38.3"), status.paidPrincipalPercent()); // 已還本金佔比（小數 1 位）

            assertEquals(new BigDecimal("930912"), status.paidInterest()); // 第103期已繳利息
            assertEquals(new BigDecimal("1419511"), status.totalInterest()); // 預估總利息
            assertEquals(new BigDecimal("20.3"), status.totalInterestPercent()); // 總利息佔比（小數 1 位）

            assertEquals(new BigDecimal("3613343"), status.paidPayment()); // 第103期已繳款
            assertEquals(new BigDecimal("8419511"), status.totalPayment()); // 預估總繳款
            assertEquals(new BigDecimal("42.9"), status.paidPaymentPercent()); // 已繳款佔比（小數 1 位）

            assertEquals(k + 1, status.nextRow().period()); // 下一期期數
            assertEquals(new BigDecimal("35081"), status.nextRow().payment()); // 下一期應繳金額
            assertEquals(new BigDecimal("28245"), status.nextRow().principal()); // 下一期應繳本金
            assertEquals(new BigDecimal("6836"), status.nextRow().interest()); // 下一期應繳利息
        }
    }
}