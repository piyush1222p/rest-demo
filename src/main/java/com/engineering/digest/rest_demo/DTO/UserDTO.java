package com.engineering.digest.rest_demo.DTO;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {
    //? Sent as request from client side to server side
    @NotBlank @Size(min = 2, max = 50)
    private String name;

    @Min(value = 1,message = "Age must be at least 1")
    @Max(value = 70,message = "Age cannot exceed 70")
    private int age;

    @Size(min = 2, max = 50)
    @NotBlank(message = "Role cannot be un-mentioned")
    private String role;

    @NotBlank(message = "Password cannot be blank")
    private String password;
}
