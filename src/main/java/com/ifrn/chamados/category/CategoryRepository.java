package com.ifrn.chamados.category;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

public interface CategoryRepository extends JpaRepository<Category, Long> {
  boolean existsByNameIgnoreCase(String name);
  boolean existsByDescriptionIgnoreCase(String description);
  boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
  boolean existsByDescriptionIgnoreCaseAndIdNot(String description, Long id);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT c FROM Category c WHERE c.id = :id")
  Optional<Category> findByIdForUpdate(@Param("id") Long id);

  @Query("""
      SELECT c FROM Category c
      WHERE (:name IS NULL OR :name = '' OR LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%')))
        AND (:departmentId IS NULL OR c.department.id = :departmentId)
  """)
  Page<Category> findWithFilters(
      @Param("name") String name,
      @Param("departmentId") Long departmentId,
      Pageable pageable
  );
  boolean existsByDepartmentId(Long departmentId);
}
