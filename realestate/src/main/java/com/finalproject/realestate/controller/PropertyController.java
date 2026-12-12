package com.finalproject.realestate.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;

import com.finalproject.realestate.dto.PropertySummary;
import com.finalproject.realestate.service.PropertyService;

/**
 * 房屋房貸模組的 REST API（{@code /api/properties}）。
 *
 * <p>
 * 只負責收發 HTTP 請求，計算一律交給 {@link PropertyService}。
 */
@RestController
@RequestMapping("/api/properties")
public class PropertyController {
    private final PropertyService propertyService;

    /**
     * 建構子注入：Spring 啟動時把它建立的 {@link PropertyService} 傳進來。
     *
     * <p>
     * 只有一個建構子時不需要 {@code @Autowired}。
     *
     * @param propertyService 由 Spring 管理的 PropertyService
     */
    public PropertyController(PropertyService propertyService) {
        this.propertyService = propertyService;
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
}