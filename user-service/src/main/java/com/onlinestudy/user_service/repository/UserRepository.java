package com.onlinestudy.user_service.repository;

import com.onlinestudy.user_service.entity.User;
import com.onlinestudy.user_service.enums.Role;
import jakarta.validation.constraints.AssertTrue;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {

    Optional<User> findByEmail(String email);
    Page<User> findByRole(Role role, Pageable pageable);
    boolean existsByEmail(String email);
    Boolean existsByEmailAndIdNot(String email, Long id);
}
