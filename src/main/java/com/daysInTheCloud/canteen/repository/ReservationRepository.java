package com.daysInTheCloud.canteen.repository;

import com.daysInTheCloud.canteen.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    @Query(value = "SELECT COUNT(*) FROM reservations r " +
            "WHERE r.canteen_id = :canteenId " +
            "AND r.start_date = :date " +
            "AND r.start_time <= :slotStartTime " +
            "AND r.end_time > :slotStartTime " +
            "AND r.status = 'ACTIVE'",
            nativeQuery = true)
    int countReservations(@Param("canteenId") Long canteenId,
                          @Param("date") LocalDate date,
                          @Param("slotStartTime") LocalTime slotStartTime,
                          @Param("duration") int duration);

    @Query("SELECT r FROM Reservation r WHERE r.student.id = :studentId AND r.startDate = :date AND r.status = 'ACTIVE'")
    List<Reservation> findActiveByStudentAndDate(@Param("studentId") Long studentId,
                                                 @Param("date") LocalDate date);
}
