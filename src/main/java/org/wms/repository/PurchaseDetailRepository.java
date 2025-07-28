package org.wms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.wms.model.PurchaseDetail;

public interface PurchaseDetailRepository extends JpaRepository<PurchaseDetail, Integer> {
}
