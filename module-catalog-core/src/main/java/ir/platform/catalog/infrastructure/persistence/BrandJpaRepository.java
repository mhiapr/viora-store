package ir.platform.catalog.infrastructure.persistence;

import ir.platform.catalog.domain.model.Brand;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BrandJpaRepository extends JpaRepository<Brand, UUID> {

    List<Brand> findByActiveTrueAndDeletedAtIsNullOrderByNameAsc();

    Optional<Brand> findBySlugAndDeletedAtIsNull(String slug);
}
