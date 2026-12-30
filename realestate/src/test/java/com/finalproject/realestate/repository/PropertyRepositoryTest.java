package com.finalproject.realestate.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.finalproject.realestate.entity.PropertyEntity;
import com.finalproject.realestate.entity.PropertyMortgageEntity;

@SpringBootTest
@Transactional
public class PropertyRepositoryTest {
    @Autowired
    private PropertyRepository propertyRepository;

    @Nested
    class 測試查詢某個使用者的所有房產_findByUserId {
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

    @Nested
    class 測試查詢某個使用者的某一筆房產_findByIdAndUserId {
        @Test
        void findByIdAndUserId_自己的房產_找得到() {
            Optional<PropertyEntity> result = propertyRepository.findByIdAndUserId(3L, 1L);

            // 確認 result 有值
            assertTrue(result.isPresent());

            // 確認名稱是「台南老家透天」
            assertEquals("台南老家透天", result.get().getName());
        }

        @Test
        void id不存在_回傳空的() {
            Optional<PropertyEntity> result = propertyRepository.findByIdAndUserId(999L, 1L);

            // 確認 Optional為空
            assertTrue(result.isEmpty());
        }

        @Test
        void 別人的房產_回傳空的() {
            Optional<PropertyEntity> result = propertyRepository.findByIdAndUserId(3L, 2L);

            // 確認 Optional為空
            assertTrue(result.isEmpty());
        }
    }
}
