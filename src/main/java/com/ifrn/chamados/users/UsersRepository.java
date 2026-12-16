package com.ifrn.chamados.users;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ifrn.chamados.common.enums.UserType;

import jakarta.persistence.LockModeType;

public interface UsersRepository extends JpaRepository<Users, Long>{
    @EntityGraph(attributePaths = "department")
    Optional<Users> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);
    boolean existsByRegistrationNumber(String registrationNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM Users u WHERE u.id = :id")
    Optional<Users> findByIdForUpdate(@Param("id") Long id);

    Optional<Users> findByIdAndUserType(Long id, UserType userType);

    @Modifying
    @Query(value = """
        INSERT INTO users (name, email, registration_number, user_type, password)
        VALUES ('Administrador', :email, 'ADMIN01', 'ADMIN', :password)
        ON CONFLICT DO NOTHING
        """, nativeQuery = true)
    void insertAdminIfMissing(@Param("email") String email, @Param("password") String password);

    @Modifying
    @Query("""
        UPDATE Users u SET u.password = :password, u.credentialVersion = u.credentialVersion + 1
        WHERE u.email = :email AND u.userType = :userType AND u.active = true AND u.password IS NULL
        """)
    int provisionLegacyRequester(@Param("email") String email, @Param("password") String password,
            @Param("userType") UserType userType);

    @Query("""
        SELECT u FROM Users u
        WHERE (CAST(:name AS string) IS NULL OR LOWER(u.name) LIKE LOWER(CONCAT('%', CAST(:name AS string), '%')))
          AND (:userType IS NULL OR u.userType = :userType)
          AND (:departmentId IS NULL OR u.department.id = :departmentId)
    """)
    Page<Users> findWithFilters(
        @Param("name") String name,
        @Param("userType") UserType userType,
        @Param("departmentId") Long departmentId,
        Pageable pageable
    );
    boolean existsByDepartmentId(Long departmentId);
}
