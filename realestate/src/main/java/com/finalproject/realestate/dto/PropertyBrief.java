package com.finalproject.realestate.dto;

import java.math.BigDecimal;

/**
 * 
 * PropertyBrief
 * @param id
 * @param name
 * @param city
 * @param district
 * @param totalPrice
 * @param hasMortgage
 * @param remainingPrincipal
 * @param equity
 * @param paidPrincipalPercent
 */
public record PropertyBrief(
        long id,
        String name,
        String city,
        String district,
        BigDecimal totalPrice,
        boolean hasMortgage,
        BigDecimal remainingPrincipal,
        BigDecimal equity,
        BigDecimal paidPrincipalPercent) {
}