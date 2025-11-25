package com.daysInTheCloud.canteen.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ReservationRequestDTO {
    private Long studentId;
    private Long canteenId;
    private LocalDate date;
    private LocalTime time;
    private Integer duration;
}
