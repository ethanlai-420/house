package com.finalproject.realestate.service;

import java.math.BigDecimal;
import java.util.List;

import com.finalproject.realestate.dto.AccountSummary;

/**
 * 銀行帳戶的操作介面：扣款、存款、查詢餘額、列出帳戶。
 *
 * <p>由組員的銀行模組提供，個人版照抄，方法不改。
 * 房產模組只透過這個介面動用帳戶，不直接修改帳戶的資料表。
 */
public interface AccountService {
    /**
     * 從帳戶扣款。
     *
     * <p>例：餘額 3,000,000，扣 1,000,000 後剩 2,000,000。
     *
     * @param userId    使用者 id
     * @param accountId 要扣款的帳戶 id
     * @param amount    扣款金額，單位是元
     * @param refType   扣款原因，例如 {@code "PROPERTY_PURCHASE"}、{@code "MORTGAGE_PAYMENT"}
     * @param refId     扣款原因對應的資料 id，例如房產 id
     * @throws com.finalproject.realestate.exception.AccountNotFoundException     帳戶不存在，或不屬於該使用者
     * @throws com.finalproject.realestate.exception.InsufficientBalanceException 餘額小於扣款金額；餘額不變
     */
    void withdraw(long userId, long accountId, BigDecimal amount, String refType, String refId);

    /**
     * 存入帳戶。
     *
     * @param userId    使用者 id
     * @param accountId 要存入的帳戶 id
     * @param amount    存入金額，單位是元
     * @param refType   存入原因
     * @param refId     存入原因對應的資料 id
     * @throws com.finalproject.realestate.exception.AccountNotFoundException 帳戶不存在，或不屬於該使用者
     */
    void deposit(long userId, long accountId, BigDecimal amount, String refType, String refId);

    /**
     * 查詢帳戶目前的餘額。
     *
     * @param userId    使用者 id
     * @param accountId 帳戶 id
     * @return 餘額，單位是元
     * @throws com.finalproject.realestate.exception.AccountNotFoundException 帳戶不存在，或不屬於該使用者
     */
    BigDecimal getBalance(long userId, long accountId);

    /**
     * 列出使用者的所有帳戶。
     *
     * @param userId 使用者 id
     * @return 所有帳戶的摘要；沒有帳戶時回傳空清單
     */
    List<AccountSummary> listAccounts(long userId);
}
