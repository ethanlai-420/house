package com.finalproject.realestate.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;

/**
 * 一間房產的基本資訊與自備款，對應 {@code properties} 表。
 *
 * <p>總價、屋齡都不存：總價 ＝ 自備款 ＋ 貸款金額，屋齡 ＝ 今年 − {@link #getBuildYear()}。
 *
 * <p>房產與房貸是一對一關係，由 {@link #getMortgage()} 取得；回傳 {@code null} 表示沒有房貸。
 */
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

    @OneToOne(mappedBy = "property")
    private PropertyMortgageEntity mortgage;

    protected PropertyEntity() {
    }

    public Long getId() {
        return id;
    }

    /** 這間房產屬於哪個使用者。 */
    public Long getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    /**
     * 建成年份（西元年），不是屋齡。
     *
     * @return 建成年份，例如 {@code 2018}
     */
    public Integer getBuildYear() {
        return buildYear;
    }

    public String getCity() {
        return city;
    }

    public String getDistrict() {
        return district;
    }

    /** 單位是坪，最多小數 2 位。 */
    public BigDecimal getPing() {
        return ping;
    }

    /** 單位是元，整數。 */
    public BigDecimal getDownPayment() {
        return downPayment;
    }

    /** MySQL 自動填入，時間是 UTC。 */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * 這間房產的房貸條件。
     *
     * @return 房貸條件；沒有房貸時回傳 {@code null}
     */
    public PropertyMortgageEntity getMortgage() {
        return mortgage;
    }
}