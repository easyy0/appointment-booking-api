package pl.kacperzalewski.appointmentbooking.dto.response;

import java.time.LocalDateTime;

public record AppointmentSlotResponse(
        Long id,
        SpecialistResponse specialist,
        LocalDateTime startTime,
        LocalDateTime endTime
) {
}
