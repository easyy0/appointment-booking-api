package pl.kacperzalewski.appointmentbooking.mapper;

import pl.kacperzalewski.appointmentbooking.dto.response.ReservationResponse;
import pl.kacperzalewski.appointmentbooking.entity.Reservation;
import org.springframework.stereotype.Component;

@Component
public class ReservationMapper {
    private final AppointmentSlotMapper appointmentSlotMapper;

    public ReservationMapper(AppointmentSlotMapper appointmentSlotMapper) {
        this.appointmentSlotMapper = appointmentSlotMapper;
    }

    public ReservationResponse toResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                appointmentSlotMapper.toResponse(reservation.getAppointmentSlot()),
                reservation.getClientName(),
                reservation.getClientNumber()
        );
    }
}
