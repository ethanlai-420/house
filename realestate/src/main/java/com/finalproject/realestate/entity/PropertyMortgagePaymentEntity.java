package com.finalproject.realestate.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "mortgage_payments")
public class PropertyMortgagePaymentEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 繳款 -> 房貸（多對一）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mortgage_id")
    private PropertyMortgageEntity mortgage;

    private Integer period;
    private BigDecimal amount;
    private Long accountId;

    @Column(insertable = false, updatable = false)
    private LocalDateTime paidAt;

    protected PropertyMortgagePaymentEntity() {
    }

    public Long getId() {
        return id;
    }

    public PropertyMortgageEntity getMortgage() {
        return mortgage;
    }

    public Integer getPeriod() {
        return period;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Long getAccountId() {
        return accountId;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }
}