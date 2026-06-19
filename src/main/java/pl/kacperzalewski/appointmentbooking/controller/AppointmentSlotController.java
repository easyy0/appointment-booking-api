package pl.kacperzalewski.appointmentbooking.controller;

import pl.kacperzalewski.appointmentbooking.dto.create.CreateAppointmentSlotRequest;
import pl.kacperzalewski.appointmentbooking.dto.response.AppointmentSlotResponse;
import pl.kacperzalewski.appointmentbooking.service.AppointmentSlotService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/appointment-slots")
public class AppointmentSlotController {

    private final AppointmentSlotService appointmentSlotService;

    public AppointmentSlotController(AppointmentSlotService appointmentSlotService) {
        this.appointmentSlotService = appointmentSlotService;
    }

    @GetMapping("/available")
    public ResponseEntity<Page<AppointmentSlotResponse>> getAvailable(
            @RequestParam(required = false) Long specialistId,
            Pageable pageable
    ) {
        if (specialistId == null) {
            return ResponseEntity.ok(appointmentSlotService.getAvailable(pageable));
        }

        return ResponseEntity.ok(appointmentSlotService.getAvailableForSpecialist(specialistId, pageable));
    }

    @PostMapping
    public ResponseEntity<AppointmentSlotResponse> create(
            @Valid  @RequestBody CreateAppointmentSlotRequest request
    ) {
        AppointmentSlotResponse responseDto = appointmentSlotService.create(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(responseDto.id())
                .toUri();

        return ResponseEntity.created(location).body(responseDto);
    }
}
