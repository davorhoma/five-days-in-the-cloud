package com.daysInTheCloud.canteen.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CanteenSlotDTO {
    private LocalDate date;
    private String meal;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime startTime;
    private int remainingCapacity;
}
