package pl.kacperzalewski.appointmentbooking.exception;

public class AppointmentSlotConflictException extends RuntimeException {
    public AppointmentSlotConflictException(String message) {
        super(message);
    }
}