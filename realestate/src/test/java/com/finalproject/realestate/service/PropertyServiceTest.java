package com.finalproject.realestate.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.finalproject.realestate.dto.PropertyBrief;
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
    class GetAmortizationTable_取得攤還表測試 {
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
    class GetMortgageStatus_取得房貸狀態 {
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
    class GetSummary_取得房產總覽測試 {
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

    @Nested
    class GetPropertyBriefs_取得使用者房產一覽測試 {

        // 索引id找到該筆房產(變成資料流 -> 過濾條件id -> 找到首個 -> 沒有就拋例外)
        private PropertyBrief findById(List<PropertyBrief> briefs, long id) {
            PropertyBrief brief = briefs.stream().filter(b -> b.id() == id).findFirst().orElseThrow();
            return brief;
        }

        @Test
        void 測試筆數() {
            List<PropertyBrief> briefs = propertyService.getPropertyBriefs();
            assertEquals(3, briefs.size());
        }

        @Test
        void 以id取得正確的房產資訊_板橋() {
            List<PropertyBrief> briefs = propertyService.getPropertyBriefs();
            PropertyBrief banqiao = findById(briefs, 1L);

            assertEquals(1L, banqiao.id());
            assertEquals("板橋溫馨三房", banqiao.name());
            assertEquals("新北市", banqiao.city());
            assertEquals("板橋區", banqiao.district());
            assertThat(banqiao.totalPrice()).isEqualByComparingTo("12000000");
            assertTrue(banqiao.hasMortgage());
            assertThat(banqiao.remainingPrincipal()).isEqualByComparingTo("8299953");
            assertThat(banqiao.paidPrincipalPercent()).isEqualByComparingTo("13.5");
            assertThat(banqiao.equity()).isEqualByComparingTo("3700047");
        }

        @Test
        void 以id取得正確的房產資訊_台南() {
            List<PropertyBrief> briefs = propertyService.getPropertyBriefs();
            PropertyBrief tainan = findById(briefs, 3L);

            assertEquals(3L, tainan.id());
            assertEquals("台南老家透天", tainan.name());
            assertEquals("台南市", tainan.city());
            assertEquals("東區", tainan.district());
            assertThat(tainan.totalPrice()).isEqualByComparingTo("8500000");
            assertFalse(tainan.hasMortgage());
            assertThat(tainan.remainingPrincipal()).isEqualByComparingTo("0");
            assertNull(tainan.paidPrincipalPercent());
            assertThat(tainan.equity()).isEqualByComparingTo("8500000");
        }
    }
}