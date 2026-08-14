package com.onlinestudy.user_service.dto;

import com.onlinestudy.user_service.enums.UserStatus;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChangeUserStatusRequest {
    @NotNull
    private UserStatus status;
}
