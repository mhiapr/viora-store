package ir.platform.catalog.infrastructure.persistence;

import ir.platform.catalog.domain.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryJpaRepository extends JpaRepository<Category, UUID> {

    List<Category> findByActiveTrueAndDeletedAtIsNullOrderByDisplayOrderAsc();

    Optional<Category> findBySlugAndDeletedAtIsNull(String slug);
}
