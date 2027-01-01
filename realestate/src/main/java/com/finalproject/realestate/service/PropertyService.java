package com.finalproject.realestate.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.finalproject.realestate.dto.AmortizationSchedule;
import com.finalproject.realestate.dto.PropertyBrief;
import com.finalproject.realestate.dto.PropertyDetail;
import com.finalproject.realestate.dto.PropertySummary;
import com.finalproject.realestate.entity.PropertyEntity;
import com.finalproject.realestate.entity.PropertyMortgageEntity;
import com.finalproject.realestate.exception.PropertyNotFoundException;
import com.finalproject.realestate.repository.PropertyRepository;
import com.finalproject.realestate.service.mortgage.AmortizationRow;
import com.finalproject.realestate.service.mortgage.AmortizationTable;
import com.finalproject.realestate.service.mortgage.MortgageCalculator;
import com.finalproject.realestate.service.mortgage.MortgageStatus;
import com.finalproject.realestate.util.MathTools;

/**
 * 房產模組的業務邏輯：從資料庫讀取目前使用者的房產，計算攤還表、房貸狀態與總覽。
 * 
 * <p>1. 取得攤還表：{@link #getAmortizationTable(PropertyInformation)}
 * <p>2. 取得房貸狀態：{@link #getMortgageStatus(PropertyInformation)}
 * <p>3. 計算房產總覽，供總覽頁上方KPI使用：{@link #getSummary()}
 * <p>4. 取得目前使用者的房產列表，供總覽頁下方的表格使用：{@link #getPropertyBriefs()}
 * <p>5. 取得某一間房產的明細，供各別房產頁使用：{@link #getPropertyDetail(long)}
 * <p>6. 取得某一間房產的攤還表，供各別房產頁的長條圖使用：{@link #getAmortizationSchedule(long)}
 */
@Service
public class PropertyService {

    // 欄位：private final 的 PropertyRepository
    private final PropertyRepository propertyRepository;

    // 建構式：接收 PropertyRepository
    public PropertyService(PropertyRepository propertyRepository) {
        this.propertyRepository = propertyRepository;
    }

    /**
     * 取得攤還表：以{@link AmortizationTable#generateTable(BigDecimal, BigDecimal, int)}取得某房產的房貸攤還表，無房貸則回傳null
     * 
     * @param information 房產資訊，包括：基本(名稱、地址..,)、價格(自備款)、房貸(房貸金額、年利率、年數...)
     * @return 全部 n 期的攤還表；沒有房貸時回傳 {@code null}
     */
    public List<AmortizationRow> getAmortizationTable(PropertyInformation information) {
        return information.hasMortgage()
                ? AmortizationTable.generateTable(information.loanAmount(), information.annualRate(),
                        information.years())
                : null;
    }

    /**
     * 取得房貸狀態：以{@link MortgageStatus#of(List, int)}取得某個房產的當下房貸狀態，包括需特別計算的項目，例如：
     * <p>1. 已繳期數 {@link MortgageStatus#paidPeriods()}
     * <p>2. 剩餘本金（房貸餘額）{@link MortgageStatus#remainingPrincipal()}
     * <p>3. 已還本金 {@link MortgageStatus#paidPrincipal()}
     * <p>4. 已繳利息（第 1～k 期加總）{@link MortgageStatus#paidInterest()}
     * <p>5. 已繳款（第 1～k 期應繳加總）{@link MortgageStatus#paidPayment()}
     * 
     * @param information 房產資訊，包括：基本(名稱、地址..,)、價格(自備款)、房貸(房貸金額、年利率、年數...)
     * @return 繳完第 k 期時的房貸狀態；沒有房貸時回傳 {@code null}
     */
    public MortgageStatus getMortgageStatus(PropertyInformation information) {
        // 呼叫getAmortizationTable攤還表 -> 無房貸：取得null；有房貸，取得table
        List<AmortizationRow> table = getAmortizationTable(information);

        // table不是null，則回傳MortgageStatus
        return table != null ? MortgageStatus.of(table, information.paidPeriods()) : null;
    }

    /**
     * 計算房產總覽：根據{@link PropertySummary}的格式計算，項目如下：
     * <p>1. 房產筆數 {@link PropertySummary#count()}
     * <p>2. 房產總金額（各房產的自備款 ＋ 貸款金額加總) {@link PropertySummary#totalPrice()}
     * <p>3. 總房貸餘額（各房產的剩餘本金加總，沒有房貸時是0) {@link PropertySummary#remainingPrincipal()}
     * <p>4. 總淨值(房產總金額 - 總房貸餘額 ) {@link PropertySummary#equity()}
     * <p>5. 貸款成數(總房貸餘額 ÷ 房產總金額) {@link PropertySummary#ltvPercent()}
     * 
     * <p>資料來自資料庫，只包含目前使用者的房產。
     * 沒有房產時：筆數 0、金額都是 0、貸款成數 {@code null}；
     * 有房產但都沒有房貸時：貸款成數 0.0。
     *
     * @return 目前使用者的房產總覽
     */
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

    /**
     * 取得目前使用者的房產列表，供總覽頁下方的表格使用。
     *
     * <p>流程與 {@link #getSummary()} 相同，但不加總，每間房產各組成一筆：
     * <p>{@link PropertyRepository#findByUserId(Long)} 讀取房產 →
     * {@link #toInformation(PropertyEntity, LocalDate)} 轉成計算用資料 →
     * 有房貸時以 {@link #getMortgageStatus(PropertyInformation)} 取得房貸狀態 →
     * 組成 {@link PropertyBrief}。
     *
     * <p>沒有房貸的房產：
     * <ul>
     * <li>{@link PropertyBrief#remainingPrincipal()} 為 0</li>
     * <li>{@link PropertyBrief#paidPrincipalPercent()} 為 {@code null}</li>
     * <li>{@link PropertyBrief#equity()} 等於總價</li>
     * </ul>
     * 畫面上的「—」由前端依 {@link PropertyBrief#hasMortgage()} 決定。
     *
     * @return 房產列表；沒有房產時回傳空清單
     */
    @Transactional(readOnly = true)
    public List<PropertyBrief> getPropertyBriefs() {

        // 宣告空briefs清單
        List<PropertyBrief> briefs = new ArrayList<>();

        // 今天（台灣時間）
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Taipei"));

        // 取得使用者userId的房產清單propertyEntities
        List<PropertyEntity> propertyEntities = propertyRepository.findByUserId(currentUserId());

        // 依照PropertyBrief項目，依序取得並且填入
        for (PropertyEntity entity : propertyEntities) {

            // 將這筆房產轉成計算用的 PropertyInformation
            PropertyInformation information = toInformation(entity, today);

            long id = entity.getId();
            String name = information.name();
            String city = information.city();
            String district = information.district();
            BigDecimal totalPrice = information.totalPrice();
            boolean hasMortgage = information.hasMortgage();
            BigDecimal remainingPrincipal, paidPrincipalPercent;

            if (hasMortgage) {
                // 取得房貸狀態
                MortgageStatus status = getMortgageStatus(information);

                remainingPrincipal = status.remainingPrincipal();
                paidPrincipalPercent = status.paidPrincipalPercent();
            } else {
                remainingPrincipal = BigDecimal.ZERO;
                paidPrincipalPercent = null;
            }

            BigDecimal equity = totalPrice.subtract(remainingPrincipal);

            briefs.add(new PropertyBrief(id, name, city, district, totalPrice, hasMortgage, remainingPrincipal, equity,
                    paidPrincipalPercent));
        }
        return briefs;
    }

    /**
     * 取得目前使用者某一間房產的明細，供各別房產頁使用。
     *
     * <p>沒有房貸的房產：
     * <ul>
     * <li>{@link PropertyDetail#remainingPrincipal()} 為 0，{@link PropertyDetail#equity()} 等於總價</li>
     * <li>{@link PropertyDetail#ltvPercent()}、{@link PropertyDetail#mortgage()} 為 {@code null}</li>
     * <li>{@link PropertyDetail#price()} 的貸款金額為 0，年利率、年數、開始日期為 {@code null}</li>
     * </ul>
     *
     * @param id 房產 id
     * @return 房產明細
     * @throws PropertyNotFoundException id 不存在，或房產不屬於目前使用者
     */
    @Transactional(readOnly = true)
    public PropertyDetail getPropertyDetail(long id) {
        // 用 findByIdAndUserId 查詢，找不到就丟 PropertyNotFoundException
        PropertyEntity entity = propertyRepository.findByIdAndUserId(id, currentUserId())
                .orElseThrow(() -> new PropertyNotFoundException(id));

        // 取得今天（台灣時間），用 toInformation 轉成 PropertyInformation
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Taipei"));
        PropertyInformation information = toInformation(entity, today);

        // 沒有房貸時的預設值
        BigDecimal remainingPrincipal = BigDecimal.ZERO;
        BigDecimal ltvPercent = null;
        LocalDate startDate = null;
        PropertyDetail.Mortgage mortgage = null;

        if (information.hasMortgage()) {
            // 取得房貸狀態 status
            MortgageStatus status = getMortgageStatus(information);

            // 換掉 remainingPrincipal
            remainingPrincipal = status.remainingPrincipal();

            // 換掉 ltvPercent
            ltvPercent = MathTools.percent(remainingPrincipal, information.totalPrice());

            // 換掉 startDate
            startDate = entity.getMortgage().getStartDate();

            // 換掉 mortgage
            mortgage = toMortgage(information, status);
        }

        // 計算淨值 equity
        BigDecimal equity = information.totalPrice().subtract(remainingPrincipal);

        // 建立 price
        PropertyDetail.Price price = new PropertyDetail.Price(information.downPayment(), information.loanAmount(),
                information.annualRate(), information.years(), startDate);

        // return new PropertyDetail(...)
        return new PropertyDetail(id, information.name(), information.age(), information.city(),
                information.district(), information.area(), information.totalPrice(), information.hasMortgage(),
                remainingPrincipal, equity,
                ltvPercent, price, mortgage);
    }

    /**
     * 將房貸狀態轉成明細 API 的房貸摘要，並補上每月應繳。
     *
     * <p>只用在有房貸的房產。例：板橋（k = 65）的每月應繳為 36,451，下一期為第 66 期。
     *
     * @param information 房產資訊，用來計算每月應繳
     * @param status      繳完第 k 期時的房貸狀態
     * @return 房貸摘要；已還清時 {@link PropertyDetail.Mortgage#next()} 為 {@code null}
     */
    private PropertyDetail.Mortgage toMortgage(PropertyInformation information, MortgageStatus status) {

        // 每月應繳
        BigDecimal monthlyPayment = MortgageCalculator.payment(information.loanAmount(), information.annualRate(),
                status.totalPeriods());

        // 已繳期數
        int paidPeriods = status.paidPeriods();

        // 總期數
        int totalPeriods = status.totalPeriods();

        // 已還本金
        BigDecimal paidPrincipal = status.paidPrincipal();

        // 已還本金 ÷ 貸款金額（%，小數 1 位）
        BigDecimal paidPrincipalPercent = status.paidPrincipalPercent();

        // 已繳利息（第 1～k 期加總）
        BigDecimal paidInterest = status.paidInterest();

        // 總利息（第 1～n 期加總）
        BigDecimal totalInterest = status.totalInterest();

        // 總利息 ÷ 貸款金額（%，小數 1 位）
        BigDecimal totalInterestPercent = status.totalInterestPercent();

        // 已繳款（第 1～k 期應繳加總）
        BigDecimal paidPayment = status.paidPayment();

        // 總繳款（第 1～n 期應繳加總）
        BigDecimal totalPayment = status.totalPayment();

        // 已繳款 ÷ 總繳款（%，小數 1 位）
        BigDecimal paidPaymentPercent = status.paidPaymentPercent();

        // 組成下一期 next，已還清時是 null
        AmortizationRow nextRow = status.nextRow();

        PropertyDetail.Next next = nextRow != null
                ? new PropertyDetail.Next(nextRow.period(), nextRow.payment(), nextRow.principal(),
                        nextRow.interest())
                : null;

        // return new PropertyDetail.Mortgage(...)
        return new PropertyDetail.Mortgage(monthlyPayment, paidPeriods, totalPeriods, paidPrincipal,
                paidPrincipalPercent,
                paidInterest, totalInterest, totalInterestPercent, paidPayment, totalPayment, paidPaymentPercent, next);
    }

    /**
     * 取得某一間房產的攤還表，供各別房產頁的「每月本金與利息」長條圖使用。
     *
     * <p>第 1 期的繳款月份是貸款開始的下個月。例：2021-06-15 開始，第 1 期為 2021-07。
     *
     * @param id 房產 id
     * @return 目前期數、總期數，以及第 1～n 期的本金、利息、房貸餘額
     * @throws PropertyNotFoundException id 不存在、房產不屬於目前使用者，或沒有房貸
     */
    @Transactional(readOnly = true)
    public AmortizationSchedule getAmortizationSchedule(long id) {
        // 取得 entity、today、information（和 getPropertyDetail 開頭一樣）
        PropertyEntity entity = propertyRepository.findByIdAndUserId(id, currentUserId())
                .orElseThrow(() -> new PropertyNotFoundException(id));

        LocalDate today = LocalDate.now(ZoneId.of("Asia/Taipei"));

        PropertyInformation information = toInformation(entity, today);

        // 沒有房貸就沒有攤還表，也回 404
        if (!information.hasMortgage()) {
            throw new PropertyNotFoundException(id);
        }

        List<AmortizationRow> table = getAmortizationTable(information);

        // 每一期轉成 Period
        YearMonth startMonth = YearMonth.from(entity.getMortgage().getStartDate());
        List<AmortizationSchedule.Period> periods = new ArrayList<>();

        for (AmortizationRow row : table) {
            int period = row.period(); // 當期期數
            YearMonth yearMonth = startMonth.plusMonths(row.period()); // 當期年/月
            BigDecimal principal = row.principal(); // 當期應繳本金
            BigDecimal interest = row.interest(); // 當期應繳利息
            BigDecimal balance = row.endingPrincipal(); // 期末本金

            periods.add(new AmortizationSchedule.Period(period, yearMonth, principal, interest, balance));
        }

        return new AmortizationSchedule(information.paidPeriods(), table.size(), periods);
    }

    /**
     * 目前使用者的 id。
     *
     * <p>個人版還沒有登入功能，固定回傳 1；合併時改成從登入狀態取得，其他地方不用改。
     */
    private Long currentUserId() {
        return 1L;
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