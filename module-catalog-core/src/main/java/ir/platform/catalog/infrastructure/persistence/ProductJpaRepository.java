package ir.platform.catalog.infrastructure.persistence;

import ir.platform.catalog.domain.model.Product;
import ir.platform.catalog.domain.model.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;
import java.util.UUID;

public interface ProductJpaRepository extends JpaRepository<Product, UUID> {

    Optional<Product> findByIdAndDeletedAtIsNull(UUID id);

    Optional<Product> findBySlugAndDeletedAtIsNull(String slug);

    @Query("""
            select p from Product p
            where p.deletedAt is null
              and (:status is null or p.status = :status)
              and (:categoryId is null or p.categoryId = :categoryId)
              and (:search is null or lower(p.title) like lower(concat('%', :search, '%')))
            """)
    Page<Product> search(@Param("status") ProductStatus status,
                         @Param("categoryId") UUID categoryId,
                         @Param("search") String search,
                         Pageable pageable);

    @Query("""
            select p from Product p
            where p.deletedAt is null
              and p.status = ir.platform.catalog.domain.model.ProductStatus.PUBLISHED
              and (:categoryId is null or p.categoryId = :categoryId)
              and (:brandId is null or p.brandId = :brandId)
              and (:search is null or lower(p.title) like lower(concat('%', :search, '%')))
            """)
    Page<Product> searchPublished(@Param("categoryId") UUID categoryId,
                                  @Param("brandId") UUID brandId,
                                  @Param("search") String search,
                                  Pageable pageable);

    @Query("""
            select p from Product p
            where p.deletedAt is null
              and p.status = ir.platform.catalog.domain.model.ProductStatus.PUBLISHED
              and (:categoryId is null or p.categoryId = :categoryId)
              and (:brandId is null or p.brandId = :brandId)
            """)
    List<Product> findAllPublished(@Param("categoryId") UUID categoryId,
                                   @Param("brandId") UUID brandId);

    long countByDeletedAtIsNull();

    long countByStatusAndDeletedAtIsNull(ProductStatus status);
}
