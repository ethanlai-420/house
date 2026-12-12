package com.finalproject.realestate.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;

import com.finalproject.realestate.dto.PropertySummary;
import com.finalproject.realestate.service.PropertyService;

@RestController
@RequestMapping("/api/properties")
public class PropertyController {
    // 1. 欄位：private final，型別是 PropertyService
    private final PropertyService propertyService;

    // 2. 建構子：參數是 PropertyService，存進欄位
    public PropertyController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    @GetMapping("/summary")
    public PropertySummary getSummary() {
        return propertyService.getSummary();
    }
}