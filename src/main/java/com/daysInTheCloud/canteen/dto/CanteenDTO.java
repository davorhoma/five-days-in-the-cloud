package com.daysInTheCloud.canteen.dto;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CanteenDTO {
    private Long id;
    private String name;
    private String location;
    private Integer capacity;
    private List<WorkingHourDTO> workingHours;
}
