package com.preciazo.platform.merchant.infrastructure.persistence.jpa.repositories;

import com.preciazo.platform.merchant.infrastructure.persistence.jpa.entities.MerchantPromotionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MerchantPromotionRepository extends JpaRepository<MerchantPromotionEntity, Long> {
    Optional<MerchantPromotionEntity> findByIdAndStoreId(long id, long storeId);

    List<MerchantPromotionEntity> findAllByStoreIdOrderByIdDesc(long storeId);
}
