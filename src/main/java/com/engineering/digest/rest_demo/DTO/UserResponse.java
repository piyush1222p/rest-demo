package com.engineering.digest.rest_demo.DTO;

import lombok.*;

@Getter
@Setter
@ToString
@EqualsAndHashCode
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserResponse {
    //? Sent from server side as response to client side
    private String name;
    private int age;
    private int id;
}
