package com.finalproject.realestate.dto;

import java.math.BigDecimal;

/**
 * 一個銀行帳戶的摘要，供扣款帳戶的下拉選單使用。
 *
 * <p>暫時自訂，合併時改用組員的版本。
 *
 * @param id      帳戶 id
 * @param name    帳戶名稱，例如「國泰世華銀行」
 * @param balance 目前餘額，單位是元
 */
public record AccountSummary(long id, String name, BigDecimal balance) {

}
