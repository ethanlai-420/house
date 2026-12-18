package com.finalproject.realestate.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import com.finalproject.realestate.entity.PropertyEntity;
import com.finalproject.realestate.entity.PropertyMortgageEntity;

import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
public class PropertyRepositoryTest {
    @Autowired
    private PropertyRepository propertyRepository;

    @Test
    void 使用者1有三間房產() {
        List<PropertyEntity> properties = propertyRepository.findByUserId(1L);
        assertEquals(3, properties.size());
    }

    @Test
    void 板橋有房貸且補登65期() {
        PropertyEntity banqiao = propertyRepository.findById(1L).orElseThrow();
        PropertyMortgageEntity mortgage = banqiao.getMortgage();

        // 驗證有房貸
        assertNotNull(mortgage);

        Integer backfilledPeriods = mortgage.getBackfilledPeriods();

        // 驗證補登 65 期
        assertEquals(65, backfilledPeriods);

        // 繳款紀錄=0次
        assertEquals(0, mortgage.getPayments().size());
    }

    @Test
    void 竹北有房貸且補登103期() {
        PropertyEntity zhubei = propertyRepository.findById(2L).orElseThrow();
        PropertyMortgageEntity mortgage = zhubei.getMortgage();

        // 驗證有房貸
        assertNotNull(mortgage);

        Integer backfilledPeriods = mortgage.getBackfilledPeriods();

        // 驗證補登 103期
        assertEquals(103, backfilledPeriods);

        // 繳款紀錄=0次
        assertEquals(0, mortgage.getPayments().size());
    }

    @Test
    void 台南沒有房貸() {
        PropertyEntity tainan = propertyRepository.findById(3L).orElseThrow();
        PropertyMortgageEntity mortgage = tainan.getMortgage();

        // 驗證無房貸
        assertNull(mortgage);
    }
}
