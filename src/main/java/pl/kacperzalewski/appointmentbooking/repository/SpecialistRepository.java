package pl.kacperzalewski.appointmentbooking.repository;

import pl.kacperzalewski.appointmentbooking.entity.Specialist;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpecialistRepository extends JpaRepository<Specialist, Long> {

}