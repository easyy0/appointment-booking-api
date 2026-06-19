package pl.kacperzalewski.appointmentbooking.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(SpecialistNotFoundException.class)
    ResponseEntity<ApiError> handleSpecialistNotFound(SpecialistNotFoundException ex) {
        ApiError error = new ApiError("SPECIALIST_NOT_FOUND", ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(SpecialistHasAppointmentSlotsException.class)
    ResponseEntity<ApiError> handleSpecialistHasAppointmentSlots(SpecialistHasAppointmentSlotsException ex) {
        ApiError error = new ApiError("SPECIALIST_HAS_APPOINTMENT_SLOTS", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(InvalidAppointmentSlotTimeException.class)
    ResponseEntity<ApiError> handleInvalidAppointmentSlotTime(InvalidAppointmentSlotTimeException ex) {
        ApiError error = new ApiError("INVALID_SLOT_TIME", ex.getMessage());
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(AppointmentSlotConflictException.class)
    ResponseEntity<ApiError> handleAppointmentSlotConflict(AppointmentSlotConflictException ex) {
        ApiError error = new ApiError("APPOINTMENT_SLOT_OVERLAP", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(AppointmentSlotAlreadyReservedException.class)
    ResponseEntity<ApiError> handleAppointmentSlotAlreadyReserved(AppointmentSlotAlreadyReservedException ex) {
        ApiError error = new ApiError("APPOINTMENT_SLOT_ALREADY_RESERVED", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(AppointmentSlotNotFoundException.class)
    ResponseEntity<ApiError> handleAppointmentSlotNotFound(AppointmentSlotNotFoundException ex) {
        ApiError error = new ApiError("APPOINTMENT_SLOT_NOT_FOUND", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(ReservationNotFoundException.class)
    ResponseEntity<ApiError> handleReservationNotFound(ReservationNotFoundException ex) {
        ApiError error = new ApiError("RESERVATION_NOT_FOUND", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> handleValidationException(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .orElse("Validation failed");

        ApiError error = new ApiError("VALIDATION_ERROR", message);
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        ApiError error = new ApiError("INVALID_PARAMETER", "Invalid parameter: " + ex.getName());
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ApiError> handleInvalidJson(HttpMessageNotReadableException ex) {
        ApiError error = new ApiError("INVALID_REQUEST_BODY", "Request body is invalid");
        return ResponseEntity.badRequest().body(error);
    }
}
