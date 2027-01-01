package com.finalproject.realestate.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.finalproject.realestate.dto.AmortizationSchedule;
import com.finalproject.realestate.dto.PropertyBrief;
import com.finalproject.realestate.dto.PropertyDetail;
import com.finalproject.realestate.dto.PropertySummary;
import com.finalproject.realestate.exception.PropertyNotFoundException;
import com.finalproject.realestate.service.context.PropertyInformation;
import com.finalproject.realestate.service.mortgage.AmortizationRow;
import com.finalproject.realestate.service.mortgage.MortgageStatus;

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

    @Nested
    class GetPropertyDetail_取得使用者某一筆房產明細測試 {

        int thisYear = LocalDate.now(ZoneId.of("Asia/Taipei")).getYear(); // 取得今年年份

        @Test
        void 板橋_有房貸() {

            // 最外層：id ~ ltvPercent
            PropertyDetail banqiao = propertyService.getPropertyDetail(1L); // 板橋

            assertEquals("板橋溫馨三房", banqiao.name());
            assertEquals("新北市", banqiao.city());
            assertEquals("板橋區", banqiao.district());
            assertEquals(thisYear - 2018, banqiao.age());
            assertThat(banqiao.ping()).isEqualByComparingTo("30.5");
            assertTrue(banqiao.hasMortgage());
            assertThat(banqiao.totalPrice()).isEqualByComparingTo("12000000");
            assertThat(banqiao.remainingPrincipal()).isEqualByComparingTo("8299953");
            assertThat(banqiao.equity()).isEqualByComparingTo("3700047");
            assertThat(banqiao.ltvPercent()).isEqualByComparingTo("69.2");

            // price層級：downPayment ~ startDate
            PropertyDetail.Price price = banqiao.price();

            assertThat(price.downPayment()).isEqualByComparingTo("2400000");
            assertThat(price.loanAmount()).isEqualByComparingTo("9600000");
            assertThat(price.annualRate()).isEqualByComparingTo("2.2");
            assertEquals(30, price.years());
            assertThat(price.startDate()).isEqualTo("2021-06-15");

            // mortgage：monthlyPayment ～ paidPaymentPercent
            PropertyDetail.Mortgage mortgage = banqiao.mortgage();

            assertThat(mortgage.monthlyPayment()).isEqualByComparingTo("36451");
            assertEquals(65, mortgage.paidPeriods());
            assertEquals(360, mortgage.totalPeriods());
            assertThat(mortgage.paidPrincipal()).isEqualByComparingTo("1300047");
            assertThat(mortgage.paidPrincipalPercent()).isEqualByComparingTo("13.5");
            assertThat(mortgage.paidInterest()).isEqualByComparingTo("1069268");
            assertThat(mortgage.totalInterest()).isEqualByComparingTo("3522508");
            assertThat(mortgage.totalInterestPercent()).isEqualByComparingTo("36.7");
            assertThat(mortgage.paidPayment()).isEqualByComparingTo("2369315");
            assertThat(mortgage.totalPayment()).isEqualByComparingTo("13122508");
            assertThat(mortgage.paidPaymentPercent()).isEqualByComparingTo("18.1");

            // next
            PropertyDetail.Next next = banqiao.mortgage().next();

            assertEquals(66, next.period());
            assertThat(next.payment()).isEqualByComparingTo("36451");
            assertThat(next.principal()).isEqualByComparingTo("21234");
            assertThat(next.interest()).isEqualByComparingTo("15217");
        }

        @Test
        void 台南_無房貸() {

            // 最外層：id ~ ltvPercent
            PropertyDetail tainan = propertyService.getPropertyDetail(3L); // 台南

            assertEquals("台南老家透天", tainan.name());
            assertEquals(thisYear - 1996, tainan.age());
            assertThat(tainan.ping()).isEqualByComparingTo("35");
            assertFalse(tainan.hasMortgage());
            assertThat(tainan.remainingPrincipal()).isEqualByComparingTo("0");
            assertThat(tainan.equity()).isEqualByComparingTo("8500000");
            assertNull(tainan.ltvPercent());

            // price層級：downPayment ~ startDate
            PropertyDetail.Price price = tainan.price();

            assertThat(price.downPayment()).isEqualByComparingTo("8500000");
            assertThat(price.loanAmount()).isEqualByComparingTo("0");
            assertNull(price.annualRate());
            assertNull(price.years());
            assertNull(price.startDate());

            // mortgage：monthlyPayment ～ paidPaymentPercent
            PropertyDetail.Mortgage mortgage = tainan.mortgage();
            assertNull(mortgage);
        }

        @Test
        void 找不到_丟例外() {
            assertThrows(PropertyNotFoundException.class, () -> propertyService.getPropertyDetail(999L));
        }
    }

    @Nested
    class GetAmortizationSchedule_取得攤還表測試 {
        @Test
        void 板橋_有房貸() {
            AmortizationSchedule schedule = propertyService.getAmortizationSchedule(1L);

            // currentPeriod、totalPeriods
            assertEquals(65, schedule.currentPeriod());
            assertEquals(360, schedule.totalPeriods());

            // first（第1期）、current（第 65 期）、last（第 360 期
            AmortizationSchedule.Period first = schedule.periods().get(0);
            AmortizationSchedule.Period current = schedule.periods().get(64);
            AmortizationSchedule.Period last = schedule.periods().get(359);

            // 每一期檢查 period、yearMonth、principal、interest、balance
            // 第一期
            assertEquals(1, first.period());
            assertEquals(YearMonth.of(2021, 7), first.yearMonth());
            assertThat(first.principal()).isEqualByComparingTo("18851");
            assertThat(first.interest()).isEqualByComparingTo("17600");
            assertThat(first.balance()).isEqualByComparingTo("9581149");
            // 當期
            assertEquals(65, current.period());
            assertEquals(YearMonth.of(2026, 11), current.yearMonth());
            assertThat(current.principal()).isEqualByComparingTo("21196");
            assertThat(current.interest()).isEqualByComparingTo("15255");
            assertThat(current.balance()).isEqualByComparingTo("8299953");

            // 最後一期
            assertEquals(360, last.period());
            assertEquals(YearMonth.of(2051, 6), last.yearMonth());
            assertThat(last.principal()).isEqualByComparingTo("36532");
            assertThat(last.interest()).isEqualByComparingTo("67");
            assertThat(last.balance()).isEqualByComparingTo("0");
        }

        @Test
        void 台南_無房貸_丟例外() {
            assertThrows(PropertyNotFoundException.class, () -> propertyService.getAmortizationSchedule(3L));
        }
    }
}