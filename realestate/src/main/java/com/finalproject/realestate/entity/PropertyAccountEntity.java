package com.finalproject.realestate.entity;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * 暫時的銀行帳戶，對應 {@code accounts} 表。
 *
 * <p>只用來測試扣款；合併時刪除，改用組員的帳戶。
 * <p>建立後只有餘額會改變，所以只有 {@link #setBalance(BigDecimal)} 一個 setter。
 */
@Entity
@Table(name = "accounts")
public class PropertyAccountEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private String name;
    private BigDecimal balance;

    protected PropertyAccountEntity() {
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    /**
     * 設定新的餘額；直接取代原本的餘額，不是增減。
     *
     * @param balance 新的餘額，單位是元
     */
    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
