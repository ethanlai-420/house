package com.finalproject.realestate.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.finalproject.realestate.exception.AccountNotFoundException;
import com.finalproject.realestate.exception.InsufficientBalanceException;

@SpringBootTest
@Transactional
public class PropertyAccountServiceImplTest {
    @Autowired
    private AccountService accountService;

    @Test
    void 國泰世華扣100萬_剩200萬() {
        accountService.withdraw(1L, 1L, new BigDecimal("1000000"), "TEST", "no1");
        assertThat(accountService.getBalance(1L, 1L)).isEqualByComparingTo("2000000");
    }

    @Test
    void 台北富邦扣1萬_剩2萬() {
        accountService.withdraw(1L, 2L, new BigDecimal("10000"), "TEST", "no2");
        assertThat(accountService.getBalance(1L, 2L)).isEqualByComparingTo("20000");
    }

    @Test
    void 列出使用者1的兩個帳戶() {
        assertEquals(2, accountService.listAccounts(1L).size());

    }

    @Test
    void 台北富邦扣5萬_丟例外且餘額不變() {
        // 確認丟出 InsufficientBalanceException
        assertThrows(InsufficientBalanceException.class,
                () -> accountService.withdraw(1L, 2L, new BigDecimal("50000"), "TEST", "no3"));

        // 確認餘額還是 30000
        assertThat(accountService.getBalance(1L, 2L)).isEqualByComparingTo("30000");
    }

    @Test
    void 別人的帳戶_丟例外() {
        // 使用者 2 查帳戶 1 的餘額，確認丟出 AccountNotFoundException
        assertThrows(AccountNotFoundException.class, () -> accountService.getBalance(2L, 1L));
    }
}