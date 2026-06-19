package pl.kacperzalewski.appointmentbooking.dto.create;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CreateReservationRequest(
        @NotNull Long appointmentSlotId,
        @NotBlank String clientName,
        @Pattern(
                regexp = "\\+?[0-9]{9,15}",
                message = "Client phone number must contain 9 to 15 digits and may start with +"
        ) @NotBlank String clientNumber
) {
}
