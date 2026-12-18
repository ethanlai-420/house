package com.finalproject.realestate.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.finalproject.realestate.dto.PropertySummary;
import com.finalproject.realestate.entity.PropertyEntity;
import com.finalproject.realestate.entity.PropertyMortgageEntity;
import com.finalproject.realestate.repository.PropertyRepository;
import com.finalproject.realestate.util.MathTools;

@Service
public class PropertyService {

    // ① 欄位：private final 的 PropertyRepository
    private final PropertyRepository propertyRepository;

    // ② 建構式：接收 PropertyRepository
    public PropertyService(PropertyRepository propertyRepository) {
        this.propertyRepository = propertyRepository;
    }

    // ③ 方法：取得攤還表
    public List<AmortizationRow> getAmortizationTable(PropertyInformation information) {
        // 有房貸：建立攤還表；無房貸：回傳null
        return information.hasMortgage()
                ? AmortizationTable.generateTable(information.loanAmount(), information.annualRate(),
                        information.years())
                : null;
    }

    // ④ 方法：取得房貸狀態
    public MortgageStatus getMortgageStatus(PropertyInformation information) {
        // 呼叫getAmortizationTable攤還表 -> 無房貸：取得null；有房貸，取得table
        List<AmortizationRow> table = getAmortizationTable(information);

        // table不是null，則回傳MortgageStatus
        return table != null ? MortgageStatus.of(table, information.paidPeriods()) : null;
    }

    // ⑤ 方法：計算房產總覽
    @Transactional(readOnly = true)
    public PropertySummary getSummary() {

        // 今天（台灣時間）
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Taipei"));

        // 取得使用者userId的房產清單propertyEntities
        List<PropertyEntity> propertyEntities = propertyRepository.findByUserId(currentUserId());

        // 項目1：房產筆數
        int count = propertyEntities.size();

        BigDecimal totalPrice = BigDecimal.ZERO;
        BigDecimal remainingPrincipal = BigDecimal.ZERO;

        for (PropertyEntity entity : propertyEntities) {
            PropertyInformation information = toInformation(entity, today);

            // 項目2：房產總金額 ＝所有房產（自備款 ＋ 貸款）加總
            totalPrice = totalPrice.add(information.totalPrice());

            // 取得各個房產第k期的房貸狀態MortgageStatus
            MortgageStatus status = getMortgageStatus(information);

            // 項目3：總房貸餘額 = 有房貸則加總本金餘額，無房貸則為0
            if (status != null) {
                remainingPrincipal = remainingPrincipal.add(status.remainingPrincipal());
            }
        }

        // 項目4：總淨值
        BigDecimal equity = totalPrice.subtract(remainingPrincipal);

        // 項目5：貸款成數 = 房貸餘額 / 房產總金額
        BigDecimal ltvPercent = MathTools.percent(remainingPrincipal, totalPrice);

        // return new PropertySummary(…);
        return new PropertySummary(count, totalPrice, remainingPrincipal, equity, ltvPercent);
    }

    // TODO 先固定使用者帳號id=1
    private Long currentUserId() {
        return 1L;
    }

    private PropertyInformation toInformation(PropertyEntity house, LocalDate today) {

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