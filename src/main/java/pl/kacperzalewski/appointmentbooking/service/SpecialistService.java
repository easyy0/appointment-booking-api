package pl.kacperzalewski.appointmentbooking.service;

import pl.kacperzalewski.appointmentbooking.dto.create.CreateSpecialistRequest;
import pl.kacperzalewski.appointmentbooking.dto.response.SpecialistResponse;
import pl.kacperzalewski.appointmentbooking.dto.update.UpdateSpecialistRequest;
import pl.kacperzalewski.appointmentbooking.entity.Specialist;
import pl.kacperzalewski.appointmentbooking.exception.SpecialistHasAppointmentSlotsException;
import pl.kacperzalewski.appointmentbooking.exception.SpecialistNotFoundException;
import pl.kacperzalewski.appointmentbooking.mapper.SpecialistMapper;
import pl.kacperzalewski.appointmentbooking.repository.SpecialistRepository;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class SpecialistService {
    private final SpecialistRepository specialistRepository;
    private final SpecialistMapper specialistMapper;
    private final AppointmentSlotService appointmentSlotService;

    public SpecialistService(
            SpecialistRepository specialistRepository,
            SpecialistMapper specialistMapper,
            @Lazy AppointmentSlotService appointmentSlotService
    ) {
        this.specialistRepository = specialistRepository;
        this.specialistMapper = specialistMapper;
        this.appointmentSlotService = appointmentSlotService;
    }

    public Specialist getEntityById(Long id) {
        return specialistRepository.findById(id).orElseThrow(() -> new SpecialistNotFoundException(id));
    }

    public SpecialistResponse getById(Long id) {
        Specialist specialist = getEntityById(id);

        return specialistMapper.toResponse(specialist);
    }

    public void ensureExists(Long id) {
        if (!specialistRepository.existsById(id)) {
            throw new SpecialistNotFoundException(id);
        }
    }

    public Page<SpecialistResponse> getAll(Pageable pageable) {
        Page<Specialist> specialists = specialistRepository.findAll(pageable);

        return specialistMapper.toResponsePage(specialists);
    }

    public SpecialistResponse create(CreateSpecialistRequest specialistRequest) {
        Specialist newSpecialist = Specialist.builder()
                .firstName(specialistRequest.firstName())
                .lastName(specialistRequest.lastName())
                .profession(specialistRequest.profession())
                .build();

        Specialist savedSpecialist = specialistRepository.save(newSpecialist);
        return specialistMapper.toResponse(savedSpecialist);
    }

    public SpecialistResponse update(Long id, UpdateSpecialistRequest specialistRequest) {
        Specialist specialist = getEntityById(id);
        specialistMapper.updateFromRequest(specialist, specialistRequest);

        Specialist savedSpecialist = specialistRepository.save(specialist);
        return specialistMapper.toResponse(savedSpecialist);
    }

    public void delete(Long id) {
        Specialist specialist = getEntityById(id);

        if (appointmentSlotService.existsForSpecialist(id)) {
            throw new SpecialistHasAppointmentSlotsException(id);
        }

        specialistRepository.delete(specialist);
    }
}
