package com.finalproject.realestate.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.finalproject.realestate.dto.AccountSummary;
import com.finalproject.realestate.service.context.PropertyContext;

/**
 * 需要動用銀行帳戶的功能：列出扣款帳戶；之後加入新增房產、繳房貸。
 *
 * <p>帳戶一律透過 {@link AccountService} 操作，不直接修改帳戶的資料表。
 * 只讀取房產資料的功能在 {@link PropertyService}。
 */
@Service
public class PropertyPaymentService {

    private final AccountService accountService;
    private final PropertyContext propertyContext;

    public PropertyPaymentService(AccountService accountService, PropertyContext propertyContext) {
        this.accountService = accountService;
        this.propertyContext = propertyContext;
    }

    /**
     * 列出目前使用者可以用來扣款的帳戶，供新增房產、繳房貸的下拉選單使用。
     *
     * @return 帳戶清單（id、名稱、餘額）；沒有帳戶時回傳空清單
     */
    public List<AccountSummary> getPaymentAccounts() {
        return accountService.listAccounts(propertyContext.currentUserId());
    }
}