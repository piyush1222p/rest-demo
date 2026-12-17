package com.engineering.digest.rest_demo.repository;

import com.engineering.digest.rest_demo.model.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TagRepository extends JpaRepository<Tag,Integer> {
    public Optional<Tag> findByName(String name);
}
