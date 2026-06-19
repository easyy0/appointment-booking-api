package pl.kacperzalewski.appointmentbooking.controller;

import pl.kacperzalewski.appointmentbooking.dto.response.SpecialistResponse;
import pl.kacperzalewski.appointmentbooking.dto.update.UpdateSpecialistRequest;
import pl.kacperzalewski.appointmentbooking.exception.SpecialistNotFoundException;
import pl.kacperzalewski.appointmentbooking.service.SpecialistService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = SpecialistController.class)
public class SpecialistControllerTest {

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;

    @MockitoBean
    private SpecialistService specialistService;

    @Autowired
    public SpecialistControllerTest(MockMvc mockMvc, ObjectMapper objectMapper) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
    }

    @Test
    void shouldReturnOkWhenSpecialistExists() throws Exception {
        Long testedId = 1L;

        SpecialistResponse response = new SpecialistResponse(
                testedId,
                "Firstname",
                "Lastname",
                "Profession"
        );

        when(specialistService.getById(any(Long.class))).thenReturn(response);

        mockMvc.perform(get("/api/specialists/{id}", testedId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(response.id()))
                .andExpect(jsonPath("$.firstName").value(response.firstName()))
                .andExpect(jsonPath("$.lastName").value(response.lastName()))
                .andExpect(jsonPath("$.profession").value(response.profession()));
    }

    @Test
    void shouldReturnOkWhenUpdatingSpecialist() throws Exception {
        Long testedId = 1L;
        UpdateSpecialistRequest request = new UpdateSpecialistRequest(
                "Firstname",
                null,
                null
        );

        SpecialistResponse response = new SpecialistResponse(
                testedId,
                request.firstName(),
                "Lastname",
                "Profession"
        );

        when(specialistService.update(
                any(Long.class),
                any(UpdateSpecialistRequest.class)
        )).thenReturn(response);

        mockMvc.perform(patch("/api/specialists/{id}", testedId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(response.id()))
                .andExpect(jsonPath("$.firstName").value(response.firstName()))
                .andExpect(jsonPath("$.lastName").value(response.lastName()))
                .andExpect(jsonPath("$.profession").value(response.profession()));
    }

    @Test
    void shouldReturnNotFoundWhenSpecialistDoesNotExists() throws Exception {
        Long testedId = 1L;
        UpdateSpecialistRequest request = new UpdateSpecialistRequest(
                "Firstname",
                null,
                null
        );

        when(specialistService.update(
                any(Long.class),
                any(UpdateSpecialistRequest.class)
        )).thenThrow(new SpecialistNotFoundException(testedId));

        mockMvc.perform(patch("/api/specialists/{id}", testedId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnNoContentWhenDeletingSpecialist() throws Exception {
        Long testedId = 1L;

        mockMvc.perform(delete("/api/specialists/{id}", testedId))
                .andExpect(status().isNoContent());

        verify(specialistService).delete(testedId);
    }
}