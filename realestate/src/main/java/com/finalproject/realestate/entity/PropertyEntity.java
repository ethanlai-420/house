package com.finalproject.realestate.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "properties")
public class PropertyEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private String name;
    private Integer buildYear;
    private String city;
    private String district;
    private BigDecimal ping;
    private BigDecimal downPayment;

    @Column(insertable = false, updatable = false)
    private LocalDateTime createdAt;

    // 房產 -> 房貸
    @OneToOne(mappedBy = "property")
    private PropertyMortgageEntity mortgage;

    protected PropertyEntity() {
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

    public Integer getBuildYear() {
        return buildYear;
    }

    public String getCity() {
        return city;
    }

    public String getDistrict() {
        return district;
    }

    public BigDecimal getPing() {
        return ping;
    }

    public BigDecimal getDownPayment() {
        return downPayment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public PropertyMortgageEntity getMortgage() {
        return mortgage;
    }
}