package pl.kacperzalewski.appointmentbooking.dto.response;

public record ReservationResponse(
        Long id,
        AppointmentSlotResponse appointmentSlot,
        String clientName,
        String clientNumber
) {
}
