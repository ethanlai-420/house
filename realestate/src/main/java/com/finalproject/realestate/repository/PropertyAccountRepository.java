package com.finalproject.realestate.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.finalproject.realestate.entity.PropertyAccountEntity;

/** 暫時的銀行帳戶的資料存取介面（{@code accounts} 表）；合併時刪除。 */
public interface PropertyAccountRepository extends JpaRepository<PropertyAccountEntity, Long> {
    /**
     * 查詢某個使用者的所有帳戶。
     *
     * @param userId 使用者 id
     * @return 這個使用者的所有帳戶；沒有帳戶時回傳空清單
     */
    List<PropertyAccountEntity> findByUserId(Long userId);

    /**
     * 查詢某個使用者的某一個帳戶。
     *
     * @param id     帳戶 id
     * @param userId 帳戶所屬的使用者 id
     * @return 符合的帳戶；id 不存在或不屬於該使用者時，回傳空的 {@code Optional}
     */
    Optional<PropertyAccountEntity> findByIdAndUserId(Long id, Long userId);
}
