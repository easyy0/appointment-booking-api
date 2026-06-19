package pl.kacperzalewski.appointmentbooking.service;

import pl.kacperzalewski.appointmentbooking.dto.create.CreateAppointmentSlotRequest;
import pl.kacperzalewski.appointmentbooking.dto.response.AppointmentSlotResponse;
import pl.kacperzalewski.appointmentbooking.entity.AppointmentSlot;
import pl.kacperzalewski.appointmentbooking.entity.Specialist;
import pl.kacperzalewski.appointmentbooking.exception.AppointmentSlotConflictException;
import pl.kacperzalewski.appointmentbooking.exception.InvalidAppointmentSlotTimeException;
import pl.kacperzalewski.appointmentbooking.mapper.AppointmentSlotMapper;
import pl.kacperzalewski.appointmentbooking.mapper.SpecialistMapper;
import pl.kacperzalewski.appointmentbooking.repository.AppointmentSlotRepository;
import pl.kacperzalewski.appointmentbooking.repository.SpecialistRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class AppointmentSlotServiceTest {

    @Mock
    private SpecialistRepository specialistRepository;

    @Mock
    private AppointmentSlotRepository appointmentSlotRepository;

    private AppointmentSlotService appointmentSlotService;
    private AppointmentSlotMapper appointmentSlotMapper;

    @BeforeEach
    void setUp() {
        SpecialistMapper specialistMapper = new SpecialistMapper();
        this.appointmentSlotMapper = new AppointmentSlotMapper(specialistMapper);
        this.appointmentSlotService = new AppointmentSlotService(specialistRepository, appointmentSlotRepository, appointmentSlotMapper);
    }

    @Test
    void shouldReturnAvailableSlots() {
        Specialist specialist = Specialist.builder()
                .id(1L)
                .firstName("Firstname")
                .lastName("Lastname")
                .profession("Profession")
                .build();

        Specialist specialist2 = Specialist.builder()
                .id(2L)
                .firstName("Firstname2")
                .lastName("Lastname2")
                .profession("Profession2")
                .build();

        AppointmentSlot slot1 = AppointmentSlot.builder()
                .id(1L)
                .specialist(specialist)
                .startTime(LocalDateTime.now())
                .endTime(LocalDateTime.now().plusHours(2))
                .build();

        AppointmentSlot slot2 = AppointmentSlot.builder()
                .id(2L)
                .specialist(specialist2)
                .startTime(LocalDateTime.now().plusHours(4))
                .endTime(LocalDateTime.now().plusHours(6))
                .build();

        Page<AppointmentSlot> mockedSlots = new PageImpl<>(
                List.of(slot1, slot2)
        );

        when(appointmentSlotRepository.findAvailableSlots(any(Pageable.class)))
                .thenReturn(mockedSlots);

        Page<AppointmentSlotResponse> availableSlots = appointmentSlotService.getAvailable(Pageable.unpaged());

        assertEquals(2, availableSlots.getNumberOfElements());
    }

    @Test
    void shouldReturnAvailableSlotsForSpecialist() {
        Specialist specialist = Specialist.builder()
                .id(1L)
                .firstName("Firstname")
                .lastName("Lastname")
                .profession("Profession")
                .build();

        AppointmentSlot slot1 = AppointmentSlot.builder()
                .id(1L)
                .specialist(specialist)
                .startTime(LocalDateTime.now())
                .endTime(LocalDateTime.now().plusHours(2))
                .build();

        Page<AppointmentSlot> mockedSlots = new PageImpl<>(
                List.of(slot1)
        );

        when(specialistRepository.existsById(specialist.getId()))
                .thenReturn(true);

        when(appointmentSlotRepository.findAvailableSlotsBySpecialistId(1L, Pageable.unpaged()))
                .thenReturn(mockedSlots);

        Page<AppointmentSlotResponse> availableSlots = appointmentSlotService.getAvailableForSpecialist(1L, Pageable.unpaged());

        assertEquals(1, availableSlots.getNumberOfElements());
    }

    @Test
    void shouldCreateAppointmentSlot() {
        Specialist specialist = Specialist.builder()
                .id(1L)
                .firstName("Firstname")
                .lastName("Lastname")
                .profession("Profession")
                .build();

        AppointmentSlot slot = AppointmentSlot.builder()
                .id(1L)
                .specialist(specialist)
                .startTime(LocalDateTime.now().plusHours(2))
                .endTime(LocalDateTime.now().plusHours(4))
                .build();

        CreateAppointmentSlotRequest request = new CreateAppointmentSlotRequest(
                specialist.getId(),
                slot.getStartTime(),
                slot.getEndTime()
        );

        when(appointmentSlotRepository.existsOverlappingSlot(
                request.specialistId(),
                request.startTime(),
                request.endTime()
        )).thenReturn(false);

        when(specialistRepository.findById(specialist.getId()))
                .thenReturn(Optional.of(specialist));

        when(appointmentSlotRepository.save(any(AppointmentSlot.class)))
                .thenReturn(slot);

        AppointmentSlotResponse saved = appointmentSlotService.create(request);

        assertEquals(specialist.getId(), saved.specialist().id());
        assertEquals(request.startTime(), saved.startTime());
        assertEquals(request.endTime(), saved.endTime());
    }

    @Test
    void shouldThrowWhenStartTimeIsInPast() {
        CreateAppointmentSlotRequest request = new CreateAppointmentSlotRequest(
                1L,
                LocalDateTime.now().minusHours(2),
                LocalDateTime.now().plusHours(4)
        );

        assertThrows(
                InvalidAppointmentSlotTimeException.class,
                () -> appointmentSlotService.create(request)
        );
    }

    @Test
    void shouldThrowWhenStartTimeIsAfterEndTime() {
        CreateAppointmentSlotRequest request = new CreateAppointmentSlotRequest(
                1L,
                LocalDateTime.now().plusHours(2),
                LocalDateTime.now().plusHours(1)
        );

        assertThrows(
                InvalidAppointmentSlotTimeException.class,
                () -> appointmentSlotService.create(request)
        );
    }

    @Test
    void shouldThrowExceptionWhenCreatingOverlappingSlot() {
        Specialist specialist = Specialist.builder()
                .id(1L)
                .firstName("Firstname")
                .lastName("Lastname")
                .profession("Profession")
                .build();

        CreateAppointmentSlotRequest request = new CreateAppointmentSlotRequest(
                specialist.getId(),
                LocalDateTime.now().plusHours(2),
                LocalDateTime.now().plusHours(4)
        );

        when(appointmentSlotRepository.existsOverlappingSlot(
                eq(specialist.getId()),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(true);

        assertThrows(
                AppointmentSlotConflictException.class,
                () -> appointmentSlotService.create(request)
        );
    }
}
