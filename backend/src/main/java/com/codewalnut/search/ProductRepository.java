package com.codewalnut.search;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, String> {

    @Query("""
        SELECT p FROM Product p
        WHERE p.active = true
          AND (:category IS NULL OR p.category = :category)
          AND (:prefixPattern IS NULL OR p.nameKey LIKE :prefixPattern ESCAPE '\\')
        ORDER BY p.nameKey ASC, p.id ASC
        """)
    Page<Product> searchActive(
        @Param("category") Category category,
        @Param("prefixPattern") String prefixPattern,
        Pageable pageable
    );
}
