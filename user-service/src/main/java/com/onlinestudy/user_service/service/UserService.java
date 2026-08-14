package com.onlinestudy.user_service.service;

import com.onlinestudy.user_service.dto.ChangeUserStatusRequest;
import com.onlinestudy.user_service.dto.CreateUserRequest;
import com.onlinestudy.user_service.dto.UpdateUserRequest;
import com.onlinestudy.user_service.dto.UserResponse;
import com.onlinestudy.user_service.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserService {
   public UserResponse createUser(CreateUserRequest createUserRequest);

   public UserResponse getUserById(Long id);

   public UserResponse getUserByEmail(String email);

   public Page<UserResponse> getStudents(Pageable pageable);

   public UserResponse updateUser(Long id, UpdateUserRequest request);

   public UserResponse changeUserStatus(Long id, ChangeUserStatusRequest request);
}
