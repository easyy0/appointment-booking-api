package pl.kacperzalewski.appointmentbooking.service;

import org.springframework.transaction.annotation.Transactional;
import pl.kacperzalewski.appointmentbooking.dto.create.CreateReservationRequest;
import pl.kacperzalewski.appointmentbooking.dto.response.ReservationResponse;
import pl.kacperzalewski.appointmentbooking.entity.AppointmentSlot;
import pl.kacperzalewski.appointmentbooking.entity.Reservation;
import pl.kacperzalewski.appointmentbooking.exception.AppointmentSlotAlreadyReservedException;
import pl.kacperzalewski.appointmentbooking.exception.ReservationNotFoundException;
import pl.kacperzalewski.appointmentbooking.mapper.ReservationMapper;
import pl.kacperzalewski.appointmentbooking.repository.ReservationRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ReservationService {
    private final AppointmentSlotService appointmentSlotService;

    private final ReservationMapper reservationMapper;
    private final ReservationRepository reservationRepository;

    public ReservationService(
            AppointmentSlotService appointmentSlotService,
            ReservationMapper reservationMapper,
            ReservationRepository reservationRepository
    ) {
        this.appointmentSlotService = appointmentSlotService;
        this.reservationMapper = reservationMapper;
        this.reservationRepository = reservationRepository;
    }

    public Reservation getEntityById(Long id) {
        return reservationRepository.findById(id).orElseThrow(() -> new ReservationNotFoundException(id));
    }

    public ReservationResponse getById(Long id) {
        Reservation reservation = getEntityById(id);

        return reservationMapper.toResponse(reservation);
    }

    @Transactional
    public ReservationResponse create(CreateReservationRequest request) {
        if (reservationRepository.existsByAppointmentSlotId(request.appointmentSlotId())) {
            throw new AppointmentSlotAlreadyReservedException(request.appointmentSlotId());
        }

        AppointmentSlot slot = appointmentSlotService.getEntityById(request.appointmentSlotId());

        Reservation newReservation = Reservation.builder()
                .appointmentSlot(slot)
                .clientName(request.clientName())
                .clientNumber(request.clientNumber())
                .createdAt(LocalDateTime.now())
                .build();

        try {
            Reservation saved = reservationRepository.saveAndFlush(newReservation);
            return reservationMapper.toResponse(saved);
        } catch (DataIntegrityViolationException ex) {
            throw new AppointmentSlotAlreadyReservedException(request.appointmentSlotId());
        }
    }

    public void delete(Long id) {
        Reservation reservation = getEntityById(id);

        reservationRepository.delete(reservation);
    }
}