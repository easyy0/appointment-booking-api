package pl.kacperzalewski.appointmentbooking.exception;

public class AppointmentSlotNotFoundException extends RuntimeException {
    public AppointmentSlotNotFoundException(Long id) {
        super("Appointment Slot with id " + id + " not found");
    }
}
