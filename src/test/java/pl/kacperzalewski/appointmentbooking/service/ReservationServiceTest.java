package pl.kacperzalewski.appointmentbooking.service;

import pl.kacperzalewski.appointmentbooking.dto.create.CreateReservationRequest;
import pl.kacperzalewski.appointmentbooking.dto.response.ReservationResponse;
import pl.kacperzalewski.appointmentbooking.entity.AppointmentSlot;
import pl.kacperzalewski.appointmentbooking.entity.Reservation;
import pl.kacperzalewski.appointmentbooking.entity.Specialist;
import pl.kacperzalewski.appointmentbooking.exception.AppointmentSlotAlreadyReservedException;
import pl.kacperzalewski.appointmentbooking.exception.ReservationNotFoundException;
import pl.kacperzalewski.appointmentbooking.mapper.AppointmentSlotMapper;
import pl.kacperzalewski.appointmentbooking.mapper.ReservationMapper;
import pl.kacperzalewski.appointmentbooking.mapper.SpecialistMapper;
import pl.kacperzalewski.appointmentbooking.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ReservationServiceTest {
    private ReservationService reservationService;
    private ReservationMapper reservationMapper;

    @Mock
    private AppointmentSlotService appointmentSlotService;

    @Mock
    private ReservationRepository reservationRepository;

    @BeforeEach
    void setUp() {
        SpecialistMapper specialistMapper = new SpecialistMapper();
        AppointmentSlotMapper appointmentSlotMapper = new AppointmentSlotMapper(specialistMapper);
        ReservationMapper reservationMapper = new ReservationMapper(appointmentSlotMapper);

        reservationService = new ReservationService(appointmentSlotService, reservationMapper, reservationRepository);
    }

    @Test
    void shouldCreateReservation() {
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

        Reservation reservation = Reservation.builder()
                .id(1L)
                .appointmentSlot(slot)
                .clientName("Firstname Lastname")
                .clientNumber("000000000")
                .createdAt(LocalDateTime.now())
                .build();

        CreateReservationRequest request = new CreateReservationRequest(
                slot.getId(),
                reservation.getClientName(),
                reservation.getClientNumber()
        );

        when(appointmentSlotService.getEntityById(slot.getId())).thenReturn(slot);
        when(reservationRepository.saveAndFlush(any(Reservation.class))).thenReturn(reservation);

        ReservationResponse created = reservationService.create(request);

        assertEquals(reservation.getClientName(), created.clientName());
        assertEquals(reservation.getClientNumber(), created.clientNumber());
    }

    @Test
    void shouldThrowExceptionWhenCreatingOverlappingReservation() {
        Long testedId = 1L;
        CreateReservationRequest request = new CreateReservationRequest(
                testedId,
                "Firstname Lastname",
                "000000000"
        );

        when(reservationRepository.existsByAppointmentSlotId(request.appointmentSlotId())).thenReturn(true);

        assertThrows(
                AppointmentSlotAlreadyReservedException.class,
                () -> reservationService.create(request)
        );
    }

    @Test
    void shouldThrowExceptionWhenDeletingReservationThatNotExists() {
        Long testedId = 1L;

        when(reservationRepository.findById(testedId)).thenReturn(Optional.empty());

        assertThrows(
                ReservationNotFoundException.class,
                () -> reservationService.delete(testedId)
        );
    }

    @Test
    void shouldDeleteReservation() {
        Long reservationId = 1L;

        Reservation reservation = Reservation.builder()
                .id(reservationId)
                .build();

        when(reservationRepository.findById(reservationId))
                .thenReturn(Optional.of(reservation));

        reservationService.delete(reservationId);

        verify(reservationRepository).delete(reservation);
    }
}
