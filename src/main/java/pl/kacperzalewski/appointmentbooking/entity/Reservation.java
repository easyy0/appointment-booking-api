package pl.kacperzalewski.appointmentbooking.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {

    @Id
    @GeneratedValue
    private Long id;

    @NotBlank
    private String clientName;

    @Pattern(
            regexp = "\\+?[0-9]{9,15}",
            message = "Client phone number must contain 9 to 15 digits and may start with +"
    )
    @NotBlank
    private String clientNumber;

    @NotNull
    @OneToOne(optional = false)
    @JoinColumn(name = "appointment_slot_id", unique = true)
    private AppointmentSlot appointmentSlot;

    @NotNull
    @PastOrPresent
    private LocalDateTime createdAt;
}