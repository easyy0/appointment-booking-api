package pl.kacperzalewski.appointmentbooking.exception;

public class InvalidAppointmentSlotTimeException extends RuntimeException {
    public InvalidAppointmentSlotTimeException(String message) {
        super(message);
    }
}
