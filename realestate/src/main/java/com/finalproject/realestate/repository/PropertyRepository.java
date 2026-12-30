package com.finalproject.realestate.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.finalproject.realestate.entity.PropertyEntity;

/**
 * 房產的資料存取介面，負責查詢、儲存 {@link PropertyEntity}（{@code properties} 表）。
 * 
 * <p>只需要宣告方法，實作由 Spring Data JPA 依方法名稱自動產生。
 * <p>繼承的內建方法：{@code findAll}、{@code findById}、{@code save}、{@code count} 等。
 */
public interface PropertyRepository extends JpaRepository<PropertyEntity, Long> {

    /**
     * 查詢某個使用者的所有房產。
     * <p>每間房產可再用 {@link PropertyEntity#getMortgage()} 取得房貸。
     * 
     * @param userId 要查詢的使用者 id
     * @return 這個使用者的所有房產；沒有房產時回傳空清單，不會是 {@code null}
     */
    List<PropertyEntity> findByUserId(Long userId);

    /**
     * 查詢某個使用者的某一筆房產
     * <p>每間房產可再用 {@link PropertyEntity#getMortgage()} 取得房貸。
     * 
     * @param id 要查詢的房產 id
     * @param userId 房產所屬的使用者 id
     * @return 符合的房產；id 不存在或不屬於該使用者時，回傳空的 {@code Optional}
     */
    Optional<PropertyEntity> findByIdAndUserId(Long id, Long userId);
}