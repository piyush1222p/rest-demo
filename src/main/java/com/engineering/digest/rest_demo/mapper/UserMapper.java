package com.engineering.digest.rest_demo.mapper;

import com.engineering.digest.rest_demo.DTO.UserDTO;
import com.engineering.digest.rest_demo.DTO.UserPatchDTO;
import com.engineering.digest.rest_demo.DTO.UserResponse;
import com.engineering.digest.rest_demo.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {
    User toUser(UserDTO dto);
    UserResponse toResponse(User user);
    User toUser(UserPatchDTO userPatchDTO);
}
