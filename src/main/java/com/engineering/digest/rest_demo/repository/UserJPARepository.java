package com.engineering.digest.rest_demo.repository;

import com.engineering.digest.rest_demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserJPARepository extends JpaRepository<User,Integer> {
    List<User> id(int id);
    Optional<User> findByName(String name);

    List<User> findByNameContainingIgnoreCase(String name);
    boolean existsByName(String name);

    List<User> findByAgeBetweenOrderByAge(int min, int max);
    long countByAgeGreaterThanEqual(int age);
}
