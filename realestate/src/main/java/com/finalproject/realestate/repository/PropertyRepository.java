package com.finalproject.realestate.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.finalproject.realestate.entity.PropertyEntity;

public interface PropertyRepository extends JpaRepository<PropertyEntity, Long> {

    List<PropertyEntity> findByUserId(Long userId);
}
