package pl.kacperzalewski.appointmentbooking.mapper;

import pl.kacperzalewski.appointmentbooking.dto.response.AppointmentSlotResponse;
import pl.kacperzalewski.appointmentbooking.entity.AppointmentSlot;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
public class AppointmentSlotMapper {
    private final SpecialistMapper specialistMapper;

    public AppointmentSlotMapper(SpecialistMapper specialistMapper) {
        this.specialistMapper = specialistMapper;
    }

    public AppointmentSlotResponse toResponse(AppointmentSlot appointmentSlot) {
        return new AppointmentSlotResponse(
                appointmentSlot.getId(),
                specialistMapper.toResponse(appointmentSlot.getSpecialist()),
                appointmentSlot.getStartTime(),
                appointmentSlot.getEndTime()
        );
    }

    public Page<AppointmentSlotResponse> toResponsePage(Page<AppointmentSlot> appointmentSlots) {
        return appointmentSlots.map(s -> new AppointmentSlotResponse(
                s.getId(),
                specialistMapper.toResponse(s.getSpecialist()),
                s.getStartTime(),
                s.getEndTime()
        ));
    }
}