package com.finalproject.realestate.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;

@Entity
@Table(name = "mortgages")
public class PropertyMortgageEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;
    private BigDecimal loanAmount;
    private BigDecimal annualRate;
    private Integer years;
    private LocalDate startDate;
    private Integer backfilledPeriods;

    // 房貸 -> 房產
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id")
    private PropertyEntity property;

    // 房貸 -> 繳款（一對多）
    @OneToMany(mappedBy = "mortgage")
    private List<PropertyMortgagePaymentEntity> payments = new ArrayList<>();

    protected PropertyMortgageEntity() {
    }

    public Long getId() {
        return id;
    }

    public PropertyEntity getProperty() {
        return property;
    }

    public BigDecimal getLoanAmount() {
        return loanAmount;
    }

    public BigDecimal getAnnualRate() {
        return annualRate;
    }

    public Integer getYears() {
        return years;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public Integer getBackfilledPeriods() {
        return backfilledPeriods;
    }

    public List<PropertyMortgagePaymentEntity> getPayments() {
        return payments;
    }
}