package pl.kacperzalewski.appointmentbooking.exception;

public class SpecialistNotFoundException extends RuntimeException {
    public SpecialistNotFoundException(Long id) {
        super("Specialist with id " + id + " not found");
    }
}
