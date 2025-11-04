package com.hashedin.huspark.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.hashedin.huspark.model.UserRole;
import com.hashedin.huspark.model.UserStatus;
import com.hashedin.huspark.utils.EmailMaskingSerializer;
import com.hashedin.huspark.utils.PhoneMaskingSerializer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private Long id;
    private String name;

    @JsonSerialize(using = EmailMaskingSerializer.class)
    private String email;

    @JsonSerialize(using = PhoneMaskingSerializer.class)
    private String phone;

    private String address;
    private UserRole role;
    private UserStatus status;
    private LocalDateTime createdAt;
}