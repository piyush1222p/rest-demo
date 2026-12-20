package com.engineering.digest.rest_demo.DTO;

import com.engineering.digest.rest_demo.model.Post;
import com.engineering.digest.rest_demo.model.Profile;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@ToString
@EqualsAndHashCode
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserResponse implements Serializable {
    //? Sent from server side as response to client side
    @Serial
    private static final long serialVersionUID = 1L;

    private String name;
    private int age;
    private int id;
    private String role;
}
