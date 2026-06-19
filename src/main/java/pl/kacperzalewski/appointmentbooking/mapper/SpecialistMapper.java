package pl.kacperzalewski.appointmentbooking.mapper;

import pl.kacperzalewski.appointmentbooking.dto.response.SpecialistResponse;
import pl.kacperzalewski.appointmentbooking.dto.update.UpdateSpecialistRequest;
import pl.kacperzalewski.appointmentbooking.entity.Specialist;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
public class SpecialistMapper {
    public SpecialistResponse toResponse(Specialist specialist) {
        return new SpecialistResponse(
                specialist.getId(),
                specialist.getFirstName(),
                specialist.getLastName(),
                specialist.getProfession()
        );
    }

    public Page<SpecialistResponse> toResponsePage(Page<Specialist> specialists) {
        return specialists.map(this::toResponse);
    }

    public void updateFromRequest(Specialist specialist, UpdateSpecialistRequest request) {
        if (request.firstName() != null) {
            specialist.setFirstName(request.firstName());
        }

        if (request.lastName() != null) {
            specialist.setLastName(request.lastName());
        }

        if (request.profession() != null) {
            specialist.setProfession(request.profession());
        }
    }
}
