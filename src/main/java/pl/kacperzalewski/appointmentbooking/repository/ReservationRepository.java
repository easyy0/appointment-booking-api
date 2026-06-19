package pl.kacperzalewski.appointmentbooking.repository;

import pl.kacperzalewski.appointmentbooking.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    boolean existsByAppointmentSlotId(Long appointmentSlotId);
}