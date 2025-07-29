package org.wms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.wms.model.Category;

public interface CategoryRepository extends JpaRepository <Category, Integer> {
}
