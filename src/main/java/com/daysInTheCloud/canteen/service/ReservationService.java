package com.daysInTheCloud.canteen.service;

import com.daysInTheCloud.canteen.dto.ReservationRequestDTO;
import com.daysInTheCloud.canteen.dto.ReservationResponseDTO;
import com.daysInTheCloud.canteen.model.*;
import com.daysInTheCloud.canteen.repository.CanteenRepository;
import com.daysInTheCloud.canteen.repository.ReservationRepository;
import com.daysInTheCloud.canteen.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final StudentRepository studentRepository;
    private final CanteenRepository canteenRepository;

    public ReservationResponseDTO createReservation(ReservationRequestDTO request) {
        if (request.getDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Cannot create reservation for past date");
        }

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));

        Canteen canteen = canteenRepository.findById(request.getCanteenId())
                .orElseThrow(() -> new IllegalArgumentException("Canteen not found"));

        validateRequest(student.getId(), canteen, request);

        Reservation reservation = new Reservation();
        reservation.setStudent(student);
        reservation.setCanteen(canteen);
        reservation.setStartDate(request.getDate());
        reservation.setStartTime(request.getTime());
        reservation.setDurationMinutes(request.getDuration());
        reservation.setEndTime(request.getTime().plusMinutes(request.getDuration()));
        reservation.setStatus(ReservationStatus.ACTIVE);

        Reservation saved = reservationRepository.save(reservation);
        return mapToDTO(saved);
    }

    public boolean hasStudentReservationOverlap(Long studentId, LocalDate date, LocalTime startTime, int duration) {
        List<Reservation> reservations = reservationRepository.findActiveByStudentAndDate(studentId, date);
        LocalTime endTime = startTime.plusMinutes(duration);

        for (Reservation r : reservations) {
            LocalTime existingStart = r.getStartTime();
            LocalTime existingEnd = r.getStartTime().plusMinutes(r.getDurationMinutes());
            if (startTime.isBefore(existingEnd) && endTime.isAfter(existingStart)) {
                return true;
            }
        }

        return false;
    }

    public ReservationResponseDTO cancelReservation(Long reservationId, Long studentId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found"));

        if (!reservation.getStudent().getId().equals(studentId)) {
            throw new IllegalArgumentException("Student ID mismatch");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation updated = reservationRepository.save(reservation);
        return mapToDTO(updated);
    }

    public void validateRequest(Long studentId, Canteen canteen, ReservationRequestDTO request) {
        int minute = request.getTime().getMinute();

        if (minute != 0 && minute != 30) {
            throw new IllegalArgumentException("Reservation time must be on the hour or half-hour");
        }

        if (request.getDuration() != 30 && request.getDuration() != 60) {
            throw new IllegalArgumentException("Reservation duration must be 30 or 60 minutes");
        }

        boolean hasOverlap = hasStudentReservationOverlap(studentId, request.getDate(), request.getTime(), request.getDuration());
        if (hasOverlap) {
            throw new IllegalArgumentException("Student already has a reservation in this time interval");
        }

        int existingReservations = reservationRepository.countReservations(
                canteen.getId(), request.getDate(), request.getTime(), request.getDuration()
        );
        if (existingReservations >= canteen.getCapacity()) {
            throw new IllegalArgumentException("Canteen is full for this time slot");
        }

        boolean duringWorkingHours = false;
        for (WorkingHour wh : canteen.getWorkingHours()) {
            if (!request.getTime().isBefore(wh.getFromTime())
                    && request.getTime().isBefore(wh.getToTime())
                    && !request.getTime().plusMinutes(request.getDuration()).isAfter(wh.getToTime())) {
                duringWorkingHours = true;
            }
        }

        if (!duringWorkingHours) {
            throw new IllegalArgumentException("Canteen does not work during provided hours");
        }
    }

    public ReservationResponseDTO mapToDTO(Reservation reservation) {
        return new ReservationResponseDTO(
                reservation.getId(),
                reservation.getStatus().getDisplayName(),
                reservation.getStudent().getId(),
                reservation.getCanteen().getId(),
                reservation.getStartDate(),
                reservation.getStartTime(),
                reservation.getDurationMinutes()
        );
    }
}
