package com.finalproject.realestate.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

public class MathToolsTest {
    @Nested
    class 除法 {
        @Test
        void 小數除以整數() {
            // 2.2 ÷ 1200
            assertEquals(new BigDecimal("0.00183333333333333333"),
                    MathTools.divide(new BigDecimal("2.2"), new BigDecimal("1200")));
        }

        @Test
        void 整數相除() {
            // 9600000 ÷ 1200
            assertEquals(new BigDecimal("8000.00000000000000000000"),
                    MathTools.divide(new BigDecimal("9600000"), new BigDecimal("1200")));
        }

        @Test
        void 除數是0_丟出例外() {
            // 1 ÷ 0
            assertThrows(ArithmeticException.class, () -> MathTools.divide(BigDecimal.ONE, BigDecimal.ZERO));
        }
    }

    @Nested
    class 百分比 {
        @Test
        void 一般() {
            // 1,300,047 ÷ 9,600,000 
            assertEquals(new BigDecimal("13.5"),
                    MathTools.percent(new BigDecimal("1300047"), new BigDecimal("9600000")));
        }

        @Test
        void 分子是0() {
            // 0 ÷ 9,600,000
            assertEquals(new BigDecimal("0.0"),
                    MathTools.percent(new BigDecimal("0"), new BigDecimal("9600000")));
        }

        @Test
        void 分母是0_回傳null() {
            // 任何數 ÷ 0
            assertNull(MathTools.percent(new BigDecimal("9600000"), BigDecimal.ZERO));
        }
    }

    @Nested
    class 四捨五入成整數元 {
        @Test
        void 小於5_捨去() {
            // 36,451.28
            assertEquals(new BigDecimal("36451"), MathTools.roundInt(new BigDecimal("36451.28")));
        }

        @Test
        void 剛好5_進位() {
            // 0.5
            assertEquals(new BigDecimal("1"), MathTools.roundInt(new BigDecimal("0.5")));
        }
    }
}