package pl.kacperzalewski.appointmentbooking.dto.create;

import jakarta.validation.constraints.NotBlank;

public record CreateSpecialistRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank String profession
) {}
