package com.finalproject.realestate.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import com.finalproject.realestate.dto.PropertySummary;

public class PropertyService {

    // TODO 1：三筆示範房產的資料
    int count = 0;
    private static final List<PropertyInformation> DEMO_HOUSES = List.of(
            new PropertyInformation("板橋溫馨三房", "新北市", "板橋區", 8, BigDecimal.valueOf(30.5),
                    BigDecimal.valueOf(2_400_000), BigDecimal.valueOf(9_600_000), BigDecimal.valueOf(2.2), 30, 65),
            new PropertyInformation("竹北電梯華廈", "新竹縣", "竹北市", 12, BigDecimal.valueOf(26),
                    BigDecimal.valueOf(3_000_000), BigDecimal.valueOf(7_000_000), BigDecimal.valueOf(1.9), 20, 103),
            new PropertyInformation("台南老家透天", "台南市", "東區", 30, BigDecimal.valueOf(35), BigDecimal.valueOf(8_500_000),
                    BigDecimal.ZERO, null, null, null));

    // public PropertySummary getSummary() {

    //     BigDecimal totalPrice = BigDecimal.ZERO;
    //     BigDecimal remainingPrincipal = BigDecimal.ZERO;

    //     for (PropertyInformation house : DEMO_HOUSES) {

    //         // TODO 2：房產總金額 ＝ 三間的（自備款 ＋ 貸款）加總
    //         totalPrice = totalPrice.add(house.totalPrice());

    //         // TODO 3：總房貸餘額 & 貸款成數（小數 1 位）
    //         if (house.loanAmount() != BigDecimal.ZERO) {
    //             // 每一個有房貸的房產，建立攤還表
    //             List<AmortizationRow> table = AmortizationTable.generateTable(house.loanAmount(), house.annualRate(),
    //                     house.years());
    //             // MortgageStatus.of(表, k) → 剩餘本金加總
    //             remainingPrincipal = remainingPrincipal
    //                     .add(MortgageStatus.of(table, house.paidPeriods()).remainingPrincipal());
    //         }

    //         // 計算貸款成數
    //         BigDecimal ltvPercent = remainingPrincipal
    //                 .divide(totalPrice, MortgageCalculator.SCALE, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
    //                 .setScale(1, RoundingMode.HALF_UP);

    //     }

    //     // TODO 4：總淨值
    //     BigDecimal equity = totalPrice.subtract(remainingPrincipal);

    //     // 計算貸款成數

    //     // TODO 5：return new PropertySummary(…);

    // }

}
