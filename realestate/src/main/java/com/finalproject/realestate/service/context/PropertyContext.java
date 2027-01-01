package com.finalproject.realestate.service.context;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;

import org.springframework.stereotype.Component;

import com.finalproject.realestate.entity.PropertyEntity;
import com.finalproject.realestate.entity.PropertyMortgageEntity;

/**
 * 房產模組各個 Service 共用的方法：目前使用者、今天的日期、Entity 轉成計算用資料。
 */
@Component
public class PropertyContext {
    /**
     * 目前使用者的 id。
     *
     * <p>個人版還沒有登入功能，固定回傳 1；合併時改成從登入狀態取得，其他地方不用改。
     */
    public Long currentUserId() {
        return 1L;
    }

    /** 今天的日期（台灣時間）。 */
    public LocalDate today() {
        return LocalDate.now(ZoneId.of("Asia/Taipei"));
    }

    /**
     * 某房產資料的轉換(資料庫格式 -> 房產資訊)：{@code PropertyEntity}轉換為{@code PropertyInformation}
     * <p>要計算的欄位：
     * <ul>
     *   <li>屋齡 ＝ {@code today} 的年份 − 建成年份</li>
     *   <li>已繳期數 k ＝ 補登期數 ＋ 繳款紀錄筆數</li>
     * </ul>
     *
     * <p>沒有房貸時：{@code loanAmount} 是 0，{@code annualRate}、{@code years}、{@code paidPeriods} 是 {@code null}。
     * 
     * <p>欄位對照（資料庫 → PropertyInformation）：
     * <ul>
     *   <li>{@link PropertyEntity#getName()} → {@link PropertyInformation#name()}</li>
     *   <li>{@link PropertyEntity#getDownPayment()} → {@link PropertyInformation#downPayment()}</li>
     *   <li>{@link PropertyMortgageEntity#getLoanAmount()} → {@link PropertyInformation#loanAmount()}</li>
     *   <li>{@link PropertyMortgageEntity#getAnnualRate()} → {@link PropertyInformation#annualRate()}</li>
     *   <li>{@link PropertyMortgageEntity#getYears()} → {@link PropertyInformation#years()}</li>
     *   <li>{@link PropertyMortgageEntity#getBackfilledPeriods()} + {@link PropertyMortgageEntity#getPayments()}次數 → {@link PropertyInformation#paidPeriods()}</li>
     * </ul>
     * 
     * @param house 房產資料庫{@link PropertyEntity}
     * @param today 今天日期，以計算屋齡
     * @return 轉換後的房產資訊{@code PropertyInformation}
     */
    public PropertyInformation toInformation(PropertyEntity house, LocalDate today) {

        // 對照基本資訊
        String name = house.getName(); // 房產名稱
        String city = house.getCity(); // 城市名稱
        String district = house.getDistrict(); // 行政區
        int age = today.getYear() - house.getBuildYear(); // 屋齡
        BigDecimal area = house.getPing(); // 坪數

        // 對照價格資訊
        BigDecimal downPayment = house.getDownPayment(); // 自備款

        // 對照房貸資訊
        PropertyMortgageEntity mortgage = house.getMortgage();

        // 有房貸則計算，無房貸則null(除了loanAmount = 0)
        if (mortgage == null) {
            return new PropertyInformation(name, city, district, age, area, downPayment, BigDecimal.ZERO, null, null,
                    null);
        }

        BigDecimal loanAmount = mortgage.getLoanAmount(); // 房貸金額
        BigDecimal annualRate = mortgage.getAnnualRate(); // 年利率
        Integer years = mortgage.getYears(); // 貸款年數
        Integer paidPeriods = mortgage.getBackfilledPeriods() + mortgage.getPayments().size(); // 已繳期數 = 補登期數 + 後來繳納期數

        return new PropertyInformation(name, city, district, age, area, downPayment, loanAmount, annualRate, years,
                paidPeriods);
    }
}