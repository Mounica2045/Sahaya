package com.sahaya.repository;

import com.sahaya.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface AttendanceRepository extends JpaRepository<Attendance, UUID> {
    boolean existsByRegistration_Id(UUID registrationId);
    boolean existsByRegistration_IdAndIdNot(UUID registrationId, UUID id);
    Page<Attendance> findAllBy(Pageable pageable);
}
