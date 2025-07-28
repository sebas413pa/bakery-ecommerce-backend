package org.wms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.wms.model.Product;

public interface ProductRepository extends JpaRepository<Product, Integer> {
}
