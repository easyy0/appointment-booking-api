package pl.kacperzalewski.appointmentbooking.controller;

import pl.kacperzalewski.appointmentbooking.dto.create.CreateReservationRequest;
import pl.kacperzalewski.appointmentbooking.dto.response.AppointmentSlotResponse;
import pl.kacperzalewski.appointmentbooking.dto.response.ReservationResponse;
import pl.kacperzalewski.appointmentbooking.dto.response.SpecialistResponse;
import pl.kacperzalewski.appointmentbooking.exception.ReservationNotFoundException;
import pl.kacperzalewski.appointmentbooking.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ReservationController.class)
public class ReservationControllerTest {

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;

    @MockitoBean
    private ReservationService reservationService;

    @Autowired
    public ReservationControllerTest(MockMvc mockMvc, ObjectMapper objectMapper) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
    }

    @Test
    void shouldReturnOkWhenReservationExists() throws Exception {
        Long reservationId = 1L;

        SpecialistResponse specialist = new SpecialistResponse(
                1L,
                "Firstname",
                "Lastname",
                "Profession"
        );

        AppointmentSlotResponse appointmentSlot = new AppointmentSlotResponse(
                1L,
                specialist,
                LocalDateTime.now().plusHours(1),
                LocalDateTime.now().plusHours(2)
        );

        ReservationResponse response = new ReservationResponse(
                reservationId,
                appointmentSlot,
                "Test",
                "000000000"
        );

        when(reservationService.getById(reservationId)).thenReturn(response);

        mockMvc.perform(get("/api/reservations/{id}", reservationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(reservationId))
                .andExpect(jsonPath("$.clientName").value(response.clientName()))
                .andExpect(jsonPath("$.clientNumber").value(response.clientNumber()))
                .andExpect(jsonPath("$.appointmentSlot.id").value(response.appointmentSlot().id()))
                .andExpect(jsonPath("$.appointmentSlot.specialist.firstName").value(response.appointmentSlot().specialist().firstName()))
                .andExpect(jsonPath("$.appointmentSlot.specialist.lastName").value(response.appointmentSlot().specialist().lastName()))
                .andExpect(jsonPath("$.appointmentSlot.specialist.profession").value(response.appointmentSlot().specialist().profession()));
    }

    @Test
    void shouldReturnCreatedWhenReservationIsCreated() throws Exception {
        CreateReservationRequest request = new CreateReservationRequest(
                1L,
                "Firstname Lastname",
                "000000000"
        );

        SpecialistResponse specialistResponse = new SpecialistResponse(
                1L,
                "Firstname",
                "Lastname",
                "Profession"
        );

        AppointmentSlotResponse appointmentSlotResponse = new AppointmentSlotResponse(
                1L,
                specialistResponse,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        ReservationResponse response = new ReservationResponse(
                1L,
                appointmentSlotResponse,
                "Firstname Lastname",
                "000000000"
        );

        when(reservationService.create(any(CreateReservationRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(response.id()))
                .andExpect(jsonPath("$.appointmentSlot.id").value(appointmentSlotResponse.id()))
                .andExpect(jsonPath("$.appointmentSlot.specialist.id").value(specialistResponse.id()))
                .andExpect(jsonPath("$.appointmentSlot.specialist.firstName").value(specialistResponse.firstName()))
                .andExpect(jsonPath("$.appointmentSlot.specialist.lastName").value(specialistResponse.lastName()))
                .andExpect(jsonPath("$.appointmentSlot.specialist.profession").value(specialistResponse.profession()))
                .andExpect(jsonPath("$.clientName").value(response.clientName()))
                .andExpect(jsonPath("$.clientNumber").value(response.clientNumber()));
    }

    @Test
    void shouldReturnNoContentWhenReservationIsDeleted() throws Exception {
        Long reservationId = 1L;

        mockMvc.perform(delete("/api/reservations/{id}", reservationId))
                .andExpect(status().isNoContent());

        verify(reservationService).delete(reservationId);
    }

    @Test
    void shouldReturnBadRequestWhenReservationRequestIsInvalid() throws Exception {
        CreateReservationRequest request = new CreateReservationRequest(
                1L,
                "Firstname Lastname",
                null
        );

        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnNotFoundWhenReservationDoesNotExist() throws Exception {
        Long testedId = 1L;

        when(reservationService.getById(any(Long.class))).thenThrow(new ReservationNotFoundException(testedId));

        mockMvc.perform(get("/api/reservations/{id}", testedId))
                .andExpect(status().isNotFound());
    }
}
