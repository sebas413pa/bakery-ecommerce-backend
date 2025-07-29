package org.wms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.wms.model.Purchase;

public interface PurchaseRepository extends JpaRepository<Purchase, Integer> {
}
