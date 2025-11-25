package com.daysInTheCloud.canteen.controller;

import com.daysInTheCloud.canteen.dto.ReservationRequestDTO;
import com.daysInTheCloud.canteen.dto.ReservationResponseDTO;
import com.daysInTheCloud.canteen.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {
    private final ReservationService reservationService;

    @PostMapping
    public ResponseEntity<ReservationResponseDTO> createReservation(@RequestBody ReservationRequestDTO request) {
        try {
            ReservationResponseDTO response = reservationService.createReservation(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ReservationResponseDTO> cancelReservation(
            @PathVariable Long id,
            @RequestHeader("studentId") Long studentId) {

        ReservationResponseDTO response = reservationService.cancelReservation(id, studentId);
        return ResponseEntity.ok(response);
    }
}
