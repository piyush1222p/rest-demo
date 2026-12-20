package com.engineering.digest.rest_demo.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserListResponse implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private List<UserResponse> users;
}
