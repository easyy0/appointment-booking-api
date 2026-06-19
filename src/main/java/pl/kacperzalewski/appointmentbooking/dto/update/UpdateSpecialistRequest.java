package pl.kacperzalewski.appointmentbooking.dto.update;

import jakarta.validation.constraints.NotBlank;

public record UpdateSpecialistRequest(
    String firstName,
    String lastName,
    String profession
) {
}
