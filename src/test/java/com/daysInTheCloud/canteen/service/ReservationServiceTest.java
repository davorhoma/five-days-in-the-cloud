package com.daysInTheCloud.canteen.service;

import com.daysInTheCloud.canteen.dto.ReservationRequestDTO;
import com.daysInTheCloud.canteen.model.*;
import com.daysInTheCloud.canteen.repository.CanteenRepository;
import com.daysInTheCloud.canteen.repository.ReservationRepository;
import com.daysInTheCloud.canteen.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReservationServiceTest {

    @Mock private ReservationRepository reservationRepository;
    @Mock private StudentRepository studentRepository;
    @Mock private CanteenRepository canteenRepository;

    @InjectMocks private ReservationService reservationService;

    private Student student;
    private Canteen canteen;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        student = Student.builder()
                .id(1L)
                .email("test@student.com")
                .firstName("Marko")
                .lastName("Markovic")
                .build();

        WorkingHour wh = WorkingHour.builder()
                .fromTime(LocalTime.of(8, 0))
                .toTime(LocalTime.of(16, 0))
                .build();

        canteen = Canteen.builder()
                .id(10L)
                .capacity(5)
                .workingHours(List.of(wh))
                .build();
    }

    @Test
    void createReservation_success() {
        ReservationRequestDTO request = new ReservationRequestDTO(
                1L, 10L,
                LocalDate.now().plusDays(1),
                LocalTime.of(10, 0),
                30
        );

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(canteenRepository.findById(10L)).thenReturn(Optional.of(canteen));
        when(reservationRepository.findActiveByStudentAndDate(any(), any()))
                .thenReturn(List.of());
        when(reservationRepository.countReservations(any(), any(), any(), anyInt()))
                .thenReturn(0);

        Reservation saved = new Reservation();
        saved.setId(100L);
        saved.setStudent(student);
        saved.setCanteen(canteen);
        saved.setStartDate(request.getDate());
        saved.setStartTime(request.getTime());
        saved.setDurationMinutes(30);
        saved.setEndTime(request.getTime().plusMinutes(30));
        saved.setStatus(ReservationStatus.ACTIVE);

        when(reservationRepository.save(any())).thenReturn(saved);

        var result = reservationService.createReservation(request);

        assertEquals(100L, result.getId());
        assertEquals("Active", result.getStatus());
    }

    @Test
    void createReservation_studentNotFound() {
        ReservationRequestDTO req = new ReservationRequestDTO(
                1L, 10L, LocalDate.now().plusDays(1),
                LocalTime.of(10, 0), 30
        );

        when(studentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> reservationService.createReservation(req));
    }

    @Test
    void createReservation_canteenNotFound() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(canteenRepository.findById(10L)).thenReturn(Optional.empty());

        ReservationRequestDTO req = new ReservationRequestDTO(
                1L, 10L, LocalDate.now().plusDays(1),
                LocalTime.of(10, 0), 30
        );

        assertThrows(IllegalArgumentException.class,
                () -> reservationService.createReservation(req));
    }

    @Test
    void createReservation_pastDate() {
        ReservationRequestDTO req = new ReservationRequestDTO(
                1L, 10L, LocalDate.now().minusDays(1),
                LocalTime.of(10, 0), 30
        );

        assertThrows(IllegalArgumentException.class,
                () -> reservationService.createReservation(req));
    }

    @Test
    void createReservation_invalidMinute() {
        ReservationRequestDTO req = new ReservationRequestDTO(
                1L, 10L, LocalDate.now().plusDays(1),
                LocalTime.of(10, 15), 30
        );

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(canteenRepository.findById(10L)).thenReturn(Optional.of(canteen));

        assertThrows(IllegalArgumentException.class,
                () -> reservationService.createReservation(req));
    }

    @Test
    void createReservation_invalidDuration() {
        ReservationRequestDTO req = new ReservationRequestDTO(
                1L, 10L, LocalDate.now().plusDays(1),
                LocalTime.of(10, 0), 45
        );

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(canteenRepository.findById(10L)).thenReturn(Optional.of(canteen));

        assertThrows(IllegalArgumentException.class,
                () -> reservationService.createReservation(req));
    }

    @Test
    void createReservation_overlap() {
        Reservation existing = new Reservation();
        existing.setStartTime(LocalTime.of(10, 0));
        existing.setDurationMinutes(30);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(canteenRepository.findById(10L)).thenReturn(Optional.of(canteen));
        when(reservationRepository.findActiveByStudentAndDate(any(), any()))
                .thenReturn(List.of(existing));

        ReservationRequestDTO req = new ReservationRequestDTO(
                1L, 10L, LocalDate.now().plusDays(1),
                LocalTime.of(10, 0), 30
        );

        assertThrows(IllegalArgumentException.class,
                () -> reservationService.createReservation(req));
    }

    @Test
    void createReservation_canteenFull() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(canteenRepository.findById(10L)).thenReturn(Optional.of(canteen));
        when(reservationRepository.findActiveByStudentAndDate(any(), any()))
                .thenReturn(List.of());
        when(reservationRepository.countReservations(any(), any(), any(), anyInt()))
                .thenReturn(5);

        ReservationRequestDTO req = new ReservationRequestDTO(
                1L, 10L, LocalDate.now().plusDays(1),
                LocalTime.of(10, 0), 30
        );

        assertThrows(IllegalArgumentException.class,
                () -> reservationService.createReservation(req));
    }

    @Test
    void createReservation_outsideWorkingHours() {
        canteen.setWorkingHours(List.of(
                WorkingHour.builder()
                        .fromTime(LocalTime.of(12, 0))
                        .toTime(LocalTime.of(13, 0))
                        .build()
        ));

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(canteenRepository.findById(10L)).thenReturn(Optional.of(canteen));
        when(reservationRepository.findActiveByStudentAndDate(any(), any()))
                .thenReturn(List.of());
        when(reservationRepository.countReservations(any(), any(), any(), anyInt()))
                .thenReturn(0);

        ReservationRequestDTO req = new ReservationRequestDTO(
                1L, 10L,
                LocalDate.now().plusDays(1),
                LocalTime.of(10, 0),
                30
        );

        assertThrows(IllegalArgumentException.class,
                () -> reservationService.createReservation(req));
    }

    @Test
    void overlap_true() {
        Reservation r = new Reservation();
        r.setStartTime(LocalTime.of(12, 0));
        r.setDurationMinutes(30);

        when(reservationRepository.findActiveByStudentAndDate(any(), any()))
                .thenReturn(List.of(r));

        boolean result = reservationService.hasStudentReservationOverlap(
                1L,
                LocalDate.now().plusDays(1),
                LocalTime.of(12, 15),
                30
        );

        assertTrue(result);
    }

    @Test
    void overlap_false() {
        Reservation r = new Reservation();
        r.setStartTime(LocalTime.of(10, 0));
        r.setDurationMinutes(30);

        when(reservationRepository.findActiveByStudentAndDate(any(), any()))
                .thenReturn(List.of(r));

        boolean result = reservationService.hasStudentReservationOverlap(
                1L,
                LocalDate.now().plusDays(1),
                LocalTime.of(12, 0),
                30
        );

        assertFalse(result);
    }

    @Test
    void cancelReservation_success() {
        Reservation r = new Reservation();
        r.setId(100L);
        r.setStudent(student);
        r.setStatus(ReservationStatus.ACTIVE);
        r.setCanteen(canteen);

        when(reservationRepository.findById(100L)).thenReturn(Optional.of(r));
        when(reservationRepository.save(any())).thenReturn(r);

        var result = reservationService.cancelReservation(100L, 1L);

        assertEquals("Cancelled", result.getStatus());
    }


    @Test
    void cancelReservation_wrongStudent() {
        Student other = Student.builder().id(2L).build();

        Reservation r = new Reservation();
        r.setId(100L);
        r.setStudent(other);

        when(reservationRepository.findById(100L)).thenReturn(Optional.of(r));

        assertThrows(IllegalArgumentException.class,
                () -> reservationService.cancelReservation(100L, 1L));
    }

    @Test
    void cancelReservation_notFound() {
        when(reservationRepository.findById(100L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> reservationService.cancelReservation(100L, 1L));
    }
}
