package com.daysInTheCloud.canteen.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ReservationResponseDTO {
    private Long id;
    private String status;
    private Long studentId;
    private Long canteenId;
    private LocalDate date;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime time;
    private Integer duration;
}
