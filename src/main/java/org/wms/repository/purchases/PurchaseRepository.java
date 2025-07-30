package org.wms.repository.purchases;

import org.springframework.data.jpa.repository.JpaRepository;
import org.wms.model.purchases.Purchase;

public interface PurchaseRepository extends JpaRepository<Purchase, Integer> {
}
