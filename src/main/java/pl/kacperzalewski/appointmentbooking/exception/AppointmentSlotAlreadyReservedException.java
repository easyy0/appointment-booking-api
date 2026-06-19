package pl.kacperzalewski.appointmentbooking.exception;

public class AppointmentSlotAlreadyReservedException extends RuntimeException {
    public AppointmentSlotAlreadyReservedException(Long slotId) {
        super("Appointment slot with id " + slotId + " is already reserved");
    }
}
