package com.daysInTheCloud.canteen.dto;

import com.daysInTheCloud.canteen.model.Meal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkingHourDTO {
    private Meal meal;
    private String from;
    private String to;
}
