package com.daysInTheCloud.canteen.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Builder
public class StudentDTO {
    private Long id;
    private String name;
    private String email;

    @JsonProperty("isAdmin")
    private boolean admin;
}
