package com.finalproject.realestate.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.math.BigDecimal;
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
}
