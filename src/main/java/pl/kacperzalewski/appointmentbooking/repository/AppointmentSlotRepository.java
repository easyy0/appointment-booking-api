package pl.kacperzalewski.appointmentbooking.repository;

import pl.kacperzalewski.appointmentbooking.entity.AppointmentSlot;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface AppointmentSlotRepository extends JpaRepository<AppointmentSlot, Long> {
    @Query("""
        SELECT
            s
        FROM
            AppointmentSlot s
        WHERE NOT EXISTS (
            SELECT
               r
            FROM
                Reservation r
            WHERE
                r.appointmentSlot = s
        )
    """)
    Page<AppointmentSlot> findAvailableSlots(Pageable pageable);

    @Query("""
        SELECT
            s
        FROM
            AppointmentSlot s
        WHERE NOT EXISTS (
            SELECT
               r
            FROM
                Reservation r
            WHERE
                r.appointmentSlot = s
        ) AND s.specialist.id = :specialistId
    """)
    Page<AppointmentSlot> findAvailableSlotsBySpecialistId(
            @Param("specialistId") Long specialistId,
            Pageable pageable
    );

    @Query("""
        SELECT COUNT(s) > 0
        FROM AppointmentSlot s
        WHERE s.specialist.id = :specialistId
        AND s.startTime < :endTime
        AND s.endTime > :startTime
    """)
    boolean existsOverlappingSlot(
            @Param("specialistId") Long specialistId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    boolean existsBySpecialistId(Long specialistId);
}