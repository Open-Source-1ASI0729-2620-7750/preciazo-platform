package com.preciazo.platform.merchant.infrastructure.persistence.jpa.repositories;

import com.preciazo.platform.merchant.infrastructure.persistence.jpa.entities.MerchantInventoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MerchantInventoryRepository extends JpaRepository<MerchantInventoryEntity, Long> {
    Optional<MerchantInventoryEntity> findByIdAndStoreId(long id, long storeId);

    List<MerchantInventoryEntity> findAllByStoreIdOrderByIdAsc(long storeId);
}
