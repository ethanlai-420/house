package com.finalproject.realestate.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.finalproject.realestate.dto.PropertySummary;
import com.finalproject.realestate.util.MathTools;

@Service
public class PropertyService {
    // 三筆示範房產的資料
    private static final List<PropertyInformation> DEMO_HOUSES = List.of(
            new PropertyInformation("板橋溫馨三房", "新北市", "板橋區", 8, BigDecimal.valueOf(30.5),
                    BigDecimal.valueOf(2_400_000), BigDecimal.valueOf(9_600_000), BigDecimal.valueOf(2.2), 30, 65),
            new PropertyInformation("竹北電梯華廈", "新竹縣", "竹北市", 12, BigDecimal.valueOf(26),
                    BigDecimal.valueOf(3_000_000), BigDecimal.valueOf(7_000_000), BigDecimal.valueOf(1.9), 20, 103),
            new PropertyInformation("台南老家透天", "台南市", "東區", 30, BigDecimal.valueOf(35), BigDecimal.valueOf(8_500_000),
                    BigDecimal.ZERO, null, null, null));

    // 建立攤還表
    public List<AmortizationRow> getAmortizationTable(PropertyInformation house) {
        // 有房貸：建立攤還表；無房貸：回傳null
        return house.hasMortgage()
                ? AmortizationTable.generateTable(house.loanAmount(), house.annualRate(), house.years())
                : null;
    }

    // 建立房貸狀態
    public MortgageStatus getMortgageStatus(PropertyInformation house) {
        // 呼叫getAmortizationTable攤還表 -> 無房貸：取得null；有房貸，取得table
        List<AmortizationRow> table = getAmortizationTable(house);

        // table不是null，則回傳MortgageStatus
        return table != null ? MortgageStatus.of(table, house.paidPeriods()) : null;
    }

    public PropertySummary getSummary() {

        BigDecimal totalPrice = BigDecimal.ZERO;
        BigDecimal remainingPrincipal = BigDecimal.ZERO;

        for (PropertyInformation house : DEMO_HOUSES) {

            // TODO 1：房產總金額 ＝ 三間的（自備款 ＋ 貸款）加總
            totalPrice = totalPrice.add(house.totalPrice());

            // TODO 2：總房貸餘額(剩餘本金加總)
            MortgageStatus status = getMortgageStatus(house);

            // 有房貸則加總本金餘額，無房貸則為0
            if (status != null) {
                remainingPrincipal = remainingPrincipal.add(status.remainingPrincipal());
            }
        }

        // TODO 3：貸款成數 = 房貸餘額 / 房產總金額
        BigDecimal ltvPercent = MathTools.percent(remainingPrincipal, totalPrice);

        // TODO 4：總淨值
        BigDecimal equity = totalPrice.subtract(remainingPrincipal);

        // TODO 5：return new PropertySummary(…);
        return new PropertySummary(DEMO_HOUSES.size(), totalPrice, remainingPrincipal, equity, ltvPercent);
    }
}