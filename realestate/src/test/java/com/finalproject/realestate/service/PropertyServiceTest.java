package com.finalproject.realestate.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.assertj.core.api.Assertions.assertThat;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import com.finalproject.realestate.dto.PropertySummary;

@SpringBootTest
@Transactional
public class PropertyServiceTest {

    @Autowired
    private PropertyService propertyService;

    // 有房貸房產
    PropertyInformation houseWithLoan = new PropertyInformation("板橋溫馨三房", "新北市", "板橋區", 8, BigDecimal.valueOf(30.5),
            BigDecimal.valueOf(2_400_000), BigDecimal.valueOf(9_600_000), BigDecimal.valueOf(2.2), 30, 65);

    // 無房貸房產
    PropertyInformation houseWithoutLoan = new PropertyInformation("台南老家透天", "台南市", "東區", 30, BigDecimal.valueOf(35),
            BigDecimal.valueOf(8_500_000),
            BigDecimal.ZERO, null, null, null);

    @Nested
    class getAmortizationTable_取得攤還表測試 {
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
    class getMortgageStatus_取得房貸狀態 {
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
    class getSummary_取得房產總覽測試 {
        @Test
        void 使用者userId_1的所有房產總覽() {
            PropertySummary summary = propertyService.getSummary();

            assertThat(summary.count()).isEqualTo(3); // 房產筆數
            assertThat(summary.totalPrice()).isEqualByComparingTo("30500000"); // 房產總金額
            assertThat(summary.remainingPrincipal()).isEqualByComparingTo("12617522"); // 總房貸餘額
            assertThat(summary.equity()).isEqualByComparingTo("17882478"); // 總淨值
            assertThat(summary.ltvPercent()).isEqualByComparingTo("41.4"); // 貸款成數
        }
    }
}