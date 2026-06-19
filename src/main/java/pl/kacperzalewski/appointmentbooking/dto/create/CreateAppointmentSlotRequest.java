package pl.kacperzalewski.appointmentbooking.dto.create;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateAppointmentSlotRequest(
        @NotNull Long specialistId,
        @NotNull @FutureOrPresent LocalDateTime startTime,
        @NotNull @Future LocalDateTime endTime
) {}