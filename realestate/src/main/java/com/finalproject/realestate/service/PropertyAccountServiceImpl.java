package com.finalproject.realestate.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.finalproject.realestate.dto.AccountSummary;
import com.finalproject.realestate.entity.PropertyAccountEntity;
import com.finalproject.realestate.exception.AccountNotFoundException;
import com.finalproject.realestate.exception.InsufficientBalanceException;
import com.finalproject.realestate.repository.PropertyAccountRepository;

/**
 * {@link AccountService} 的暫時實作，操作 {@code accounts} 表；合併時刪除，改用組員的實作。
 *
 * <p>{@code refType}、{@code refId} 目前不記錄。
 */
@Service
public class PropertyAccountServiceImpl implements AccountService {
    // 欄位 PropertyAccountRepository ＋ 建構子注入
    private final PropertyAccountRepository propertyAccountRepository;

    public PropertyAccountServiceImpl(PropertyAccountRepository propertyAccountRepository) {
        this.propertyAccountRepository = propertyAccountRepository;
    }

    /**
     * {@inheritDoc}
     *
     * <p>每個 {@link PropertyAccountEntity} 轉成一筆 {@link AccountSummary}。
     */
    @Override
    @Transactional(readOnly = true)
    public List<AccountSummary> listAccounts(long userId) {
        List<AccountSummary> summaries = new ArrayList<>();
        List<PropertyAccountEntity> accountEntities = propertyAccountRepository.findByUserId(userId);

        // 取得每一個account屬性後再new AccountSummary，並放入List
        for (PropertyAccountEntity entity : accountEntities) {
            summaries.add(new AccountSummary(entity.getId(), entity.getName(), entity.getBalance()));
        }
        return summaries;
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getBalance(long userId, long accountId) {
        PropertyAccountEntity propertyAccountEntity = findAccount(userId, accountId);
        return propertyAccountEntity.getBalance();
    }

    /**
     * {@inheritDoc}
     *
     * <p>餘額剛好等於扣款金額時可以扣，扣完為 0。
     * <p>在呼叫者的交易裡執行時，丟出例外會讓整個交易一起取消。
     */
    @Override
    @Transactional
    public void withdraw(long userId, long accountId, BigDecimal amount, String refType, String refId) {
        PropertyAccountEntity entity = findAccount(userId, accountId);

        BigDecimal currentBalance = entity.getBalance();

        // 餘額不足，拋出InsufficientBalanceException訊息
        if (currentBalance.compareTo(amount) < 0) {
            throw new InsufficientBalanceException();
        }

        // 帳戶扣款、設定新餘額
        entity.setBalance(currentBalance.subtract(amount));
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public void deposit(long userId, long accountId, BigDecimal amount, String refType, String refId) {
        PropertyAccountEntity entity = findAccount(userId, accountId);

        entity.setBalance(entity.getBalance().add(amount));
    }

    /**
     * 找出某個使用者的某一個帳戶。
     *
     * <p>注意：Repository 的參數順序是（帳戶 id, 使用者 id），和這裡相反。
     *
     * @param userId    使用者 id
     * @param accountId 帳戶 id
     * @return 帳戶，不會是 {@code null}
     * @throws AccountNotFoundException 帳戶不存在，或不屬於該使用者
     */
    private PropertyAccountEntity findAccount(long userId, long accountId) {
        return propertyAccountRepository.findByIdAndUserId(accountId, userId).orElseThrow(
                () -> new AccountNotFoundException(accountId));
    }
}