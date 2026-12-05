package com.finalproject.realestate.service;
import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;

public class AmortizationTable {
    
    // 生成攤還表
    public static List<AmortizationRow> generateTable(BigDecimal mortgagePrincipal, BigDecimal annualRate, int years) {
        // 宣告空白rows，放入AmortizationRow
        List<AmortizationRow> rows = new ArrayList<>();

        // 期數
        int periods = years * 12;

        // 每期應繳金額
        BigDecimal monthlyPayment = MortgageCalculator.payment(mortgagePrincipal, annualRate, periods);

        // 期末本金：初始值設定為貸款金額，放在迴圈外
        BigDecimal endingPrincipal = mortgagePrincipal;
        
        // 迴圈計算每期的攤還資訊
        for (int i = 1; i <= periods; i++) {
            // 期數
            int period = i;

            // 期初本金：第一期期初本金 = 第0期的期末本金（貸款金額）；其他期數 = 前期的期末本金
            BigDecimal beginningPrincipal = endingPrincipal;

            // 當期應繳利息
            BigDecimal interest = MortgageCalculator.interest(beginningPrincipal, annualRate);

            // 當期應繳金額：其他期數則使用公式計算；最後一期應繳金額 = 期初本金 + 當期應繳利息
            BigDecimal payment = i != periods ? monthlyPayment : beginningPrincipal.add(interest);

            // 當期應繳本金
            BigDecimal principal = MortgageCalculator.principal(payment, interest);
            
            // 期末本金：期初本金 - 當期應繳本金
            endingPrincipal = beginningPrincipal.subtract(principal);

            // 將每期的攤還資訊加入rows          
            rows.add(new AmortizationRow(period, beginningPrincipal, interest, payment, principal, endingPrincipal));
        }
        return rows;
    }
}
