package pl.kacperzalewski.appointmentbooking.service;

import org.springframework.transaction.annotation.Transactional;
import pl.kacperzalewski.appointmentbooking.dto.create.CreateAppointmentSlotRequest;
import pl.kacperzalewski.appointmentbooking.dto.response.AppointmentSlotResponse;
import pl.kacperzalewski.appointmentbooking.entity.AppointmentSlot;
import pl.kacperzalewski.appointmentbooking.entity.Specialist;
import pl.kacperzalewski.appointmentbooking.exception.AppointmentSlotConflictException;
import pl.kacperzalewski.appointmentbooking.exception.AppointmentSlotNotFoundException;
import pl.kacperzalewski.appointmentbooking.exception.InvalidAppointmentSlotTimeException;
import pl.kacperzalewski.appointmentbooking.exception.SpecialistNotFoundException;
import pl.kacperzalewski.appointmentbooking.mapper.AppointmentSlotMapper;
import pl.kacperzalewski.appointmentbooking.repository.AppointmentSlotRepository;
import pl.kacperzalewski.appointmentbooking.repository.SpecialistRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AppointmentSlotService {

    private final SpecialistRepository specialistRepository;

    private final AppointmentSlotRepository appointmentSlotRepository;

    private final AppointmentSlotMapper appointmentSlotMapper;

    public AppointmentSlotService(
            SpecialistRepository specialistRepository,
            AppointmentSlotRepository appointmentSlotRepository,
            AppointmentSlotMapper appointmentSlotMapper
    ) {
        this.specialistRepository = specialistRepository;
        this.appointmentSlotRepository = appointmentSlotRepository;
        this.appointmentSlotMapper = appointmentSlotMapper;
    }

    public boolean existsForSpecialist(Long specialistId) {
        return appointmentSlotRepository.existsBySpecialistId(specialistId);
    }

    public AppointmentSlot getEntityById(Long id) {
        return appointmentSlotRepository.findById(id).orElseThrow(() -> new AppointmentSlotNotFoundException(id));
    }

    public Page<AppointmentSlotResponse> getAvailable(Pageable pageable) {
        Page<AppointmentSlot> availableSlots = appointmentSlotRepository.findAvailableSlots(pageable);

        return appointmentSlotMapper.toResponsePage(availableSlots);
    }

    public Page<AppointmentSlotResponse> getAvailableForSpecialist(Long specialistId, Pageable pageable) {
        if (!specialistRepository.existsById(specialistId)) {
            throw new SpecialistNotFoundException(specialistId);
        }

        Page<AppointmentSlot> availableSlots = appointmentSlotRepository.findAvailableSlotsBySpecialistId(specialistId, pageable);

        return appointmentSlotMapper.toResponsePage(availableSlots);
    }

    @Transactional
    public AppointmentSlotResponse create(CreateAppointmentSlotRequest request) {
        if (request.startTime().isBefore(LocalDateTime.now())) {
            throw new InvalidAppointmentSlotTimeException("Start time cannot be in the past");
        }

        if (!request.startTime().isBefore(request.endTime())) {
            throw new InvalidAppointmentSlotTimeException("Start time must be before end time");
        }

        boolean overlaps = appointmentSlotRepository.existsOverlappingSlot(
                request.specialistId(),
                request.startTime(),
                request.endTime()
        );

        if (overlaps) {
            throw new AppointmentSlotConflictException("Appointment slot overlaps with existing slot");
        }

        Specialist specialist = specialistRepository.findById(request.specialistId())
                .orElseThrow(() -> new SpecialistNotFoundException(request.specialistId()));

        AppointmentSlot created = AppointmentSlot.builder()
                .specialist(specialist)
                .startTime(request.startTime())
                .endTime(request.endTime())
                .build();

        AppointmentSlot saved = appointmentSlotRepository.save(created);
        return appointmentSlotMapper.toResponse(saved);
    }
}
