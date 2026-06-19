package pl.kacperzalewski.appointmentbooking.exception;

public class SpecialistHasAppointmentSlotsException extends RuntimeException {
    public SpecialistHasAppointmentSlotsException(Long id) {
        super("Specialist with id " + id + " has appointment slots and cannot be deleted");
    }
}
