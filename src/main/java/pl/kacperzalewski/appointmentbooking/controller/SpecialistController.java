package pl.kacperzalewski.appointmentbooking.controller;

import pl.kacperzalewski.appointmentbooking.dto.create.CreateSpecialistRequest;
import pl.kacperzalewski.appointmentbooking.dto.response.SpecialistResponse;
import pl.kacperzalewski.appointmentbooking.dto.update.UpdateSpecialistRequest;
import pl.kacperzalewski.appointmentbooking.service.SpecialistService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/specialists")
public class SpecialistController {

    private final SpecialistService specialistService;

    public SpecialistController(SpecialistService specialistService) {
        this.specialistService = specialistService;
    }

    @GetMapping
    public ResponseEntity<Page<SpecialistResponse>> getAll(Pageable pageable) {
        return ResponseEntity.ok(specialistService.getAll(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SpecialistResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(specialistService.getById(id));
    }

    @PostMapping()
    public ResponseEntity<SpecialistResponse> create(@Valid @RequestBody CreateSpecialistRequest specialistRequest) {
        SpecialistResponse created = specialistService.create(specialistRequest);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<SpecialistResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateSpecialistRequest specialistRequest
    ) {
        SpecialistResponse updated = specialistService.update(id, specialistRequest);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        specialistService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
