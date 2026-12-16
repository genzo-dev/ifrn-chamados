package com.ifrn.chamados.ticket;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ifrn.chamados.common.enums.Priority;
import com.ifrn.chamados.common.enums.Status;

import jakarta.persistence.LockModeType;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    boolean existsByCategoryId(Long categoryId);
    boolean existsByCategoryDepartmentId(Long departmentId);


    @EntityGraph(attributePaths = {"requester", "category", "technician"})
    @Query("""
        SELECT t FROM Ticket t
        LEFT JOIN t.technician tech
        WHERE (:status IS NULL OR t.status = :status)
          AND (:priority IS NULL OR t.priority = :priority)
          AND (:departmentId IS NULL OR t.category.department.id = :departmentId)
          AND (:categoryId IS NULL OR t.category.id = :categoryId)
          AND (:requesterId IS NULL OR t.requester.id = :requesterId)
          AND (:technicianId IS NULL OR tech.id = :technicianId)
          AND (:allowedRequesterId IS NULL OR t.requester.id = :allowedRequesterId)
          AND (:allowedDepartmentId IS NULL OR t.category.department.id = :allowedDepartmentId)
          AND (CAST(:dataInicio AS timestamp) IS NULL OR t.openingDate >= :dataInicio)
          AND (CAST(:dataFim AS timestamp) IS NULL OR t.openingDate <= :dataFim)
    """)
    Page<Ticket> findWithFilters(
        @Param("status") Status status,
        @Param("priority") Priority priority,
        @Param("departmentId") Long departmentId,
        @Param("categoryId") Long categoryId,
        @Param("requesterId") Long requesterId,
        @Param("technicianId") Long technicianId,
        @Param("allowedRequesterId") Long allowedRequesterId,
        @Param("allowedDepartmentId") Long allowedDepartmentId,
        @Param("dataInicio") LocalDateTime dataInicio,
        @Param("dataFim") LocalDateTime dataFim,
        Pageable pageable
    );

    @Query("SELECT t.category.id FROM Ticket t WHERE t.id = :id")
    Optional<Long> findCategoryId(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Ticket t WHERE t.id = :id")
    Optional<Ticket> findByIdForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Ticket> findByTechnicianIdAndStatusOrderById(Long technicianId, Status status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Ticket> findByCategoryIdAndStatusOrderById(Long categoryId, Status status);
}
