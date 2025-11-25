package com.daysInTheCloud.canteen.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CanteenStatusDTO {
    private Long canteenId;
    private List<CanteenSlotDTO> slots;
}
