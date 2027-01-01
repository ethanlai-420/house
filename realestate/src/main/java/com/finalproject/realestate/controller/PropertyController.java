package com.finalproject.realestate.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finalproject.realestate.dto.AccountSummary;
import com.finalproject.realestate.dto.AmortizationSchedule;
import com.finalproject.realestate.dto.PropertyBrief;
import com.finalproject.realestate.dto.PropertyDetail;
import com.finalproject.realestate.dto.PropertySummary;
import com.finalproject.realestate.service.PropertyPaymentService;
import com.finalproject.realestate.service.PropertyService;

/**
 * 房屋房貸模組的 REST API（{@code /api/properties}）。
 *
 * <p>只負責收發 HTTP 請求，讀取與計算交給 {@link PropertyService}，
 * <p>需要動用帳戶的功能交給 {@link PropertyPaymentService}。
 */
@RestController
@RequestMapping("/api/properties")
public class PropertyController {
    private final PropertyService propertyService;
    private final PropertyPaymentService propertyPaymentService;

    /**
     * 建構子注入：Spring 啟動時把它建立的兩個 Service 傳進來。
     *
     * <p>
     * 只有一個建構子時不需要 {@code @Autowired}。
     *
     * @param propertyService        讀取房產資料與計算
     * @param propertyPaymentService 需要動用帳戶的功能
     */
    public PropertyController(PropertyService propertyService, PropertyPaymentService propertyPaymentService) {
        this.propertyService = propertyService;
        this.propertyPaymentService = propertyPaymentService;
    }

    /**
     * {@code GET /api/properties}：目前使用者的房產列表，給總覽頁下方的表格。
     * 
     * @return 房產列表；沒有房產時回傳空陣列 {@code []}
     */
    @GetMapping
    public List<PropertyBrief> getPropertyBriefs() {
        return propertyService.getPropertyBriefs();
    }

    /**
     * {@code GET /api/properties/summary}：所有房產的加總，給總覽頁 KPI 和總 Dashboard。
     *
     * @return 房屋總覽
     */
    @GetMapping("/summary")
    public PropertySummary getSummary() {
        return propertyService.getSummary();
    }

    /**
     * {@code GET /api/properties/{id}}：單一房產的明細，給各別房產頁。
     *
     * @param id 房產 id，從網址取得
     * @return 房產明細；找不到或不屬於目前使用者時回應 404
     */
    @GetMapping("/{id}")
    public PropertyDetail getPropertyDetail(@PathVariable long id) {
        return propertyService.getPropertyDetail(id);
    }

    /**
     * {@code GET /api/properties/{id}/schedule}：單一房產的攤還表，給各別房產頁的長條圖。
     *
     * @param id 房產 id，從網址取得
     * @return 攤還表；找不到房產或沒有房貸時回應 404
     */
    @GetMapping("/{id}/schedule")
    public AmortizationSchedule getAmortizationSchedule(@PathVariable long id) {
        return propertyService.getAmortizationSchedule(id);
    }

    /**
     * {@code GET /api/properties/payment-accounts}：目前使用者的扣款帳戶，給新增房產、繳房貸的下拉選單。
     *
     * @return 帳戶清單；沒有帳戶時回傳空陣列 {@code []}
     */
    @GetMapping("/payment-accounts")
    public List<AccountSummary> getPaymentAccounts() {
        return propertyPaymentService.getPaymentAccounts();
    }
}