package com.finalproject.realestate.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.finalproject.realestate.dto.PropertySummary;

public class PropertyServiceTest {
    // 有房貸房產
    PropertyInformation houseWithLoan = new PropertyInformation("板橋溫馨三房", "新北市", "板橋區", 8, BigDecimal.valueOf(30.5),
            BigDecimal.valueOf(2_400_000), BigDecimal.valueOf(9_600_000), BigDecimal.valueOf(2.2), 30, 65);

    // 無房貸房產
    PropertyInformation houseWithoutLoan = new PropertyInformation("台南老家透天", "台南市", "東區", 30, BigDecimal.valueOf(35),
            BigDecimal.valueOf(8_500_000),
            BigDecimal.ZERO, null, null, null);

    PropertyService propertyService = new PropertyService();

    @Nested
    class 取得攤還表測試 {
        @Test
        void 台南老家透天_無房貸() {
            List<AmortizationRow> table = propertyService.getAmortizationTable(houseWithoutLoan);
            assertNull(table);
        }

        @Test
        void 板橋溫馨三房_有房貸() {
            List<AmortizationRow> table = propertyService.getAmortizationTable(houseWithLoan);
            assertEquals(360, table.size());
        }
    }

    @Nested
    class 取得房貸狀態測試 {
        @Test
        void 台南老家透天_無房貸() {
            MortgageStatus status = propertyService.getMortgageStatus(houseWithoutLoan);
            assertNull(status);
        }

        @Test
        void 板橋溫馨三房_有房貸_第65期() {
            MortgageStatus status = propertyService.getMortgageStatus(houseWithLoan);

            // 取得剩餘本金，houseWithLoan的資料中，已經包含k=65
            assertEquals(new BigDecimal("8299953"), status.remainingPrincipal());
        }
    }

    @Nested
    class 總覽測試 {
        @Test
        void 三間示範房產() {
            PropertySummary summary = propertyService.getSummary();

            assertEquals(3, summary.count());
            assertEquals(new BigDecimal("30500000"), summary.totalPrice()); // 房產總金額
            assertEquals(new BigDecimal("12617522"), summary.remainingPrincipal()); // 總房貸餘額
            assertEquals(new BigDecimal("17882478"), summary.equity()); // 總淨值
            assertEquals(new BigDecimal("41.4"), summary.ltvPercent());
        }
    }
}