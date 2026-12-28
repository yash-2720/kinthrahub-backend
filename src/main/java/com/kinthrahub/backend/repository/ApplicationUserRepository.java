package com.kinthrahub.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.kinthrahub.backend.entity.ApplicationUser;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;

@Repository
public interface ApplicationUserRepository
		extends JpaRepository<ApplicationUser, String>, JpaSpecificationExecutor<ApplicationUser> {
	boolean existsByUsername(String username);

	boolean existsByEmployeeEmployeeId(String employeeId);

	Optional<ApplicationUser> findByUsername(String username);

	@Query("""
			SELECT au.employee.employeeId
			FROM ApplicationUser au
			WHERE au.employee.employeeId IN :employeeIds
			""")
	List<String> findExistingEmployeeIds(@Param("employeeIds") List<String> employeeIds);
	
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT au FROM ApplicationUser au WHERE au.userId = :userId")
	Optional<ApplicationUser> findByUserIdForUpdate(@Param("userId") String userId);

}
