package pl.kacperzalewski.appointmentbooking.service;

import pl.kacperzalewski.appointmentbooking.dto.create.CreateSpecialistRequest;
import pl.kacperzalewski.appointmentbooking.dto.response.SpecialistResponse;
import pl.kacperzalewski.appointmentbooking.dto.update.UpdateSpecialistRequest;
import pl.kacperzalewski.appointmentbooking.entity.Specialist;
import pl.kacperzalewski.appointmentbooking.exception.SpecialistHasAppointmentSlotsException;
import pl.kacperzalewski.appointmentbooking.exception.SpecialistNotFoundException;
import pl.kacperzalewski.appointmentbooking.mapper.SpecialistMapper;
import pl.kacperzalewski.appointmentbooking.repository.SpecialistRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SpecialistServiceTest {

    private SpecialistMapper specialistMapper;

    @Mock
    private SpecialistRepository specialistRepository;

    @Mock
    private AppointmentSlotService appointmentSlotService;

    private SpecialistService specialistService;

    @BeforeEach
    void setUp() {
        specialistMapper = new SpecialistMapper();
        specialistService = new SpecialistService(specialistRepository, specialistMapper, appointmentSlotService);
    }

    @Test
    void shouldReturnSpecialistDtoById() {
        Long testedId = 99L;
        Specialist specialistExample = Specialist.builder()
                .id(testedId)
                .firstName("Firstname")
                .lastName("Lastname")
                .profession("Profession")
                .build();

        when(specialistRepository.findById(testedId)).thenReturn(Optional.of(specialistExample));

        SpecialistResponse specialist = specialistService.getById(testedId);

        assertNotNull(specialist);
        assertEquals(testedId, specialist.id());
        assertEquals("Firstname", specialist.firstName());
        assertEquals("Lastname", specialist.lastName());
        assertEquals("Profession", specialist.profession());
    }

    @Test
    void shouldThrowExceptionWhenGettingSpecialistThatDontExist() {
        Long testedId = 99L;
        when(specialistRepository.findById(testedId)).thenReturn(Optional.empty());

        assertThrows(
                SpecialistNotFoundException.class,
                () -> specialistService.getById(testedId)
        );
    }

    @Test
    void shouldCreateSpecialist() {
        Long testedId = 99L;

        Specialist specialistExample = Specialist.builder()
                .id(testedId)
                .firstName("Firstname")
                .lastName("Lastname")
                .profession("Profession")
                .build();

        CreateSpecialistRequest specialistRequest = new CreateSpecialistRequest(
                specialistExample.getFirstName(),
                specialistExample.getLastName(),
                specialistExample.getProfession()
        );

        when(specialistRepository.save(any(Specialist.class))).thenReturn(specialistExample);

        SpecialistResponse savedSpecialist = specialistService.create(specialistRequest);

        assertEquals(testedId, savedSpecialist.id());
        assertEquals("Firstname", savedSpecialist.firstName());
        assertEquals("Lastname", savedSpecialist.lastName());
        assertEquals("Profession", savedSpecialist.profession());
    }

    @Test
    void shouldThrowExceptionWhenDeletingSpecialistThatNotExist() {
        Long testedId = 99L;

        when(specialistRepository.findById(testedId)).thenReturn(Optional.empty());

        assertThrows(
                SpecialistNotFoundException.class,
                () -> specialistService.delete(testedId)
        );
    }

    @Test
    void shouldDeleteSpecialist() {
        Long testedId = 99L;

        Specialist specialistExample = Specialist.builder()
                .id(testedId)
                .firstName("Firstname")
                .lastName("Lastname")
                .profession("Profession")
                .build();

        when(specialistRepository.findById(testedId)).thenReturn(Optional.of(specialistExample));
        when(appointmentSlotService.existsForSpecialist(testedId)).thenReturn(false);

        specialistService.delete(testedId);

        verify(specialistRepository).delete(specialistExample);
    }

    @Test
    void shouldThrowExceptionWhenDeletingSpecialistWithAppointmentSlots() {
        Long testedId = 99L;

        Specialist specialistExample = Specialist.builder()
                .id(testedId)
                .firstName("Firstname")
                .lastName("Lastname")
                .profession("Profession")
                .build();

        when(specialistRepository.findById(testedId)).thenReturn(Optional.of(specialistExample));
        when(appointmentSlotService.existsForSpecialist(testedId)).thenReturn(true);

        assertThrows(
                SpecialistHasAppointmentSlotsException.class,
                () -> specialistService.delete(testedId)
        );
    }

    @Test
    void shouldUpdateSpecialist() {
        Long testedId = 99L;
        Specialist specialist = Specialist.builder()
                .id(testedId)
                .firstName("Firstname")
                .lastName("Lastname")
                .profession("Profession")
                .build();

        UpdateSpecialistRequest request = new UpdateSpecialistRequest(
                null,
                "Lastname2",
                "Profession2"
        );

        when(specialistRepository.findById(testedId)).thenReturn(Optional.of(specialist));
        when(specialistRepository.save(specialist)).thenReturn(specialist);

        SpecialistResponse responseDto = specialistService.update(testedId, request);

        assertEquals("Firstname", responseDto.firstName());
        assertEquals("Lastname2", responseDto.lastName());
        assertEquals("Profession2", responseDto.profession());
    }

    @Test
    void shouldThrowExceptionWhenUpdatingSpecialistThatNotExist() {
        Long testedId = 99L;
        UpdateSpecialistRequest request = new UpdateSpecialistRequest(
                null,
                "Lastname2",
                "Profession2"
        );

        when(specialistRepository.findById(testedId)).thenReturn(Optional.empty());

        assertThrows(
                SpecialistNotFoundException.class,
                () -> specialistService.update(testedId, request)
        );
    }
}
