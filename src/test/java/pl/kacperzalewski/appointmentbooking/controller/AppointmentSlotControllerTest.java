package pl.kacperzalewski.appointmentbooking.controller;

import pl.kacperzalewski.appointmentbooking.dto.create.CreateAppointmentSlotRequest;
import pl.kacperzalewski.appointmentbooking.dto.response.AppointmentSlotResponse;
import pl.kacperzalewski.appointmentbooking.dto.response.SpecialistResponse;
import pl.kacperzalewski.appointmentbooking.exception.SpecialistNotFoundException;
import pl.kacperzalewski.appointmentbooking.service.AppointmentSlotService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AppointmentSlotController.class)
public class AppointmentSlotControllerTest {

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;

    @MockitoBean
    private AppointmentSlotService appointmentSlotService;

    @Autowired
    public AppointmentSlotControllerTest(MockMvc mockMvc, ObjectMapper objectMapper) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
    }

    @Test
    void shouldReturnOkWhenAvailableSlotsFound() throws Exception {
        Long testedId = 1L;

        SpecialistResponse specialist = new SpecialistResponse(
                1L,
                "Firstname",
                "Lastname",
                "Profession"
        );

        AppointmentSlotResponse slot = new AppointmentSlotResponse(
                testedId,
                specialist,
                LocalDateTime.now().plusHours(1),
                LocalDateTime.now().plusHours(2)
        );

        Page<AppointmentSlotResponse> slots = new PageImpl<>(
                List.of(slot)
        );

        when(appointmentSlotService.getAvailable(any(Pageable.class))).thenReturn(slots);

        mockMvc.perform(get("/api/appointment-slots/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(testedId))
                .andExpect(jsonPath("$.content[0].specialist.id").value(specialist.id()))
                .andExpect(jsonPath("$.content[0].specialist.firstName").value(specialist.firstName()))
                .andExpect(jsonPath("$.content[0].specialist.lastName").value(specialist.lastName()))
                .andExpect(jsonPath("$.content[0].specialist.profession").value(specialist.profession()))
                .andExpect(jsonPath("$.content[0].startTime").value(objectMapper.valueToTree(slot.startTime()).asString()))
                .andExpect(jsonPath("$.content[0].endTime").value(objectMapper.valueToTree(slot.endTime()).asString()))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void shouldReturnOkWhenAvailableSlotsForSpecialistFound() throws Exception {
        Long testedId = 1L;

        SpecialistResponse specialist = new SpecialistResponse(
                1L,
                "Firstname",
                "Lastname",
                "Profession"
        );

        AppointmentSlotResponse slot = new AppointmentSlotResponse(
                testedId,
                specialist,
                LocalDateTime.now().plusHours(1),
                LocalDateTime.now().plusHours(2)
        );

        Page<AppointmentSlotResponse> slots = new PageImpl<>(
                List.of(slot)
        );

        when(appointmentSlotService.getAvailableForSpecialist(
                any(Long.class),
                any(Pageable.class)
        )).thenReturn(slots);

        mockMvc.perform(get("/api/appointment-slots/available")
                        .param("specialistId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(testedId))
                .andExpect(jsonPath("$.content[0].specialist.id").value(specialist.id()))
                .andExpect(jsonPath("$.content[0].specialist.firstName").value(specialist.firstName()))
                .andExpect(jsonPath("$.content[0].specialist.lastName").value(specialist.lastName()))
                .andExpect(jsonPath("$.content[0].specialist.profession").value(specialist.profession()))
                .andExpect(jsonPath("$.content[0].startTime").value(objectMapper.valueToTree(slot.startTime()).asString()))
                .andExpect(jsonPath("$.content[0].endTime").value(objectMapper.valueToTree(slot.endTime()).asString()))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void shouldReturnNotFoundWhenSpecialistDoesNotExists() throws Exception {
        Long testedId = 1L;

        when(appointmentSlotService.getAvailableForSpecialist(any(Long.class), any(Pageable.class))).thenThrow(new SpecialistNotFoundException(testedId));

        mockMvc.perform(get("/api/appointment-slots/available")
                        .param("specialistId", testedId.toString()))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnCreatedWhenAppointmentSlotIsCreated() throws Exception {
        Long testedId = 1L;

        CreateAppointmentSlotRequest request = new CreateAppointmentSlotRequest(
                1L,
                LocalDateTime.now().plusHours(1),
                LocalDateTime.now().plusHours(2)
        );

        SpecialistResponse specialist = new SpecialistResponse(
                1L,
                "Firstname",
                "Lastname",
                "Profession"
        );

        AppointmentSlotResponse response = new AppointmentSlotResponse(
                testedId,
                specialist,
                request.startTime(),
                request.endTime()
        );

        when(appointmentSlotService.create(request)).thenReturn(response);

        mockMvc.perform(post("/api/appointment-slots")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.id").value(response.id()))
                        .andExpect(jsonPath("$.specialist.id").value(response.specialist().id()))
                        .andExpect(jsonPath("$.specialist.firstName").value(response.specialist().firstName()))
                        .andExpect(jsonPath("$.specialist.lastName").value(response.specialist().lastName()))
                        .andExpect(jsonPath("$.specialist.profession").value(response.specialist().profession()))
                        .andExpect(jsonPath("$.startTime").value(objectMapper.valueToTree(response.startTime()).asString()))
                        .andExpect(jsonPath("$.endTime").value(objectMapper.valueToTree(response.endTime()).asString()));
    }
}
