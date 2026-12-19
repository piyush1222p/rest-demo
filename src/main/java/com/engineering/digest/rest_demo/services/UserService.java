package com.engineering.digest.rest_demo.services;

import com.engineering.digest.rest_demo.DTO.UserDTO;
import com.engineering.digest.rest_demo.DTO.UserPatchDTO;
import com.engineering.digest.rest_demo.DTO.UserResponse;
import com.engineering.digest.rest_demo.exception.ResourceNotFoundException;
import com.engineering.digest.rest_demo.mapper.UserMapper;
import com.engineering.digest.rest_demo.model.User;
import com.engineering.digest.rest_demo.repository.UserJPARepository;
import com.engineering.digest.rest_demo.security.AccessControl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {
    private final UserMapper userMapper;
    private final UserJPARepository userRepository;
    private final PasswordEncoder  passwordEncoder;
    private final AccessControl accessControl;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public List<User> getAllUsers() {
        String cacheKey = "user:all";
        String dataFromRedis = redisTemplate.opsForValue().get(cacheKey);
        if(dataFromRedis != null){
            return objectMapper.readValue(dataFromRedis, new TypeReference<List<User>>() {});
        }
        accessControl.allowOnlyAdmin();
        log.info("Fetching all users");
        List<User> users = userRepository.findAll();
        redisTemplate.opsForValue().set(cacheKey,objectMapper.writeValueAsString(users),Duration.ofMinutes(10));
        log.info("Total users found: {}", users.size());
        return users;
    }

    public User getUserById(int userId) {
        String cacheKey = "user:" + userId;
        String dataFromRedis = redisTemplate.opsForValue().get(cacheKey);
        if(dataFromRedis != null){
            return objectMapper.readValue(dataFromRedis, User.class);
        }

        accessControl.allowSameUserOrAdmin(userId);
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            log.warn("User not found with id: {}", userId);
            throw new ResourceNotFoundException(
                    "User with id " + userId + " not found");
        }
        redisTemplate.opsForValue().set(cacheKey,objectMapper.writeValueAsString(user), Duration.ofMinutes(10));
        log.info("User found: {}", user.getName());
        return user;
    }

    public UserResponse createUser(UserDTO userRequest) {
        log.info("Creating new user with name: {}", userRequest.getName());
        User user = userMapper.toUser(userRequest);
        user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        user.setRole("USER");
        UserResponse response = userMapper.toResponse(userRepository.save(user));
        log.info("User created successfully with id: {}", response.getId());
        return response;
    }

    public User replaceUser(int id, UserDTO userRequest) {
        accessControl.allowSameUserOrAdmin(id);
        log.info("Replacing user with id: {}", id);
        User user = userMapper.toUser(userRequest);
        user.setId(id);
        return userRepository.save(user);
    }

    public User updateUser(int id, UserPatchDTO userRequest) {
        accessControl.allowSameUserOrAdmin(id);
        log.info("Updating user with id: {}", id);
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User with id " + id + " not found"));
        User newUser = userMapper.toUser(userRequest);
        if (newUser.getAge() > 0) {
            existingUser.setAge(newUser.getAge());
        }
        if (newUser.getName() != null && !newUser.getName().isBlank()) {
            existingUser.setName(newUser.getName());
        }
        return userRepository.save(existingUser);
    }

    public void deleteUser(int id) {
        accessControl.allowOnlyAdmin();
        log.info("Deleting user with id: {}", id);
        userRepository.deleteById(id);
    }

    public List<User> searchUsers(String name) {
        accessControl.allowOnlyAdmin();
        log.info("Searching users with name containing: {}", name);
        return userRepository.findByNameContainingIgnoreCase(name);
    }
}
