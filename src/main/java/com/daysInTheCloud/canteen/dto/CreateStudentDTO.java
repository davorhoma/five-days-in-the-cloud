package com.daysInTheCloud.canteen.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Builder
public class CreateStudentDTO {
    private String name;
    private String email;
    private boolean isAdmin;
}
