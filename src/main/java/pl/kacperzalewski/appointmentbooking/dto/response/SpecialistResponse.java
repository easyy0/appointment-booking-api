package pl.kacperzalewski.appointmentbooking.dto.response;

public record SpecialistResponse(
        Long id,
        String firstName,
        String lastName,
        String profession
) {}
