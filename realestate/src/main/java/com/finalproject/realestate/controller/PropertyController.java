package com.finalproject.realestate.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;

import com.finalproject.realestate.dto.PropertySummary;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/properties")
public class PropertyController {
    @GetMapping("/summary")
    public PropertySummary getSummary() {
        return new PropertySummary(3, BigDecimal.valueOf(12_000_000), BigDecimal.valueOf(8_299_953),
                BigDecimal.valueOf(3_700_047), BigDecimal.valueOf(62.9));
    }
}
