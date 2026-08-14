package com.onlinestudy.user_service.service.impl;

import com.onlinestudy.user_service.dto.ChangeUserStatusRequest;
import com.onlinestudy.user_service.dto.CreateUserRequest;
import com.onlinestudy.user_service.dto.UpdateUserRequest;
import com.onlinestudy.user_service.dto.UserResponse;
import com.onlinestudy.user_service.entity.User;
import com.onlinestudy.user_service.enums.Role;
import com.onlinestudy.user_service.exception.DuplicateEmailException;
import com.onlinestudy.user_service.exception.UserNotFoundException;
import com.onlinestudy.user_service.mapper.UserMapper;
import com.onlinestudy.user_service.repository.UserRepository;
import com.onlinestudy.user_service.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private UserRepository userRepository;
    private UserMapper userMapper;

   public UserServiceImpl(UserRepository userRepository, UserMapper userMapper)
   {
       this.userRepository = userRepository;
       this.userMapper = userMapper;
   }

    @Override
    public UserResponse createUser(CreateUserRequest createUserRequest) {

        if (userRepository.existsByEmail(createUserRequest.getEmail())) {
            throw new DuplicateEmailException("Email already exists");
        }

        User newUser = userMapper.toEntity(createUserRequest);
        User createdUser = userRepository.save(newUser);
        UserResponse userResponse = userMapper.toResponse(createdUser);
        return userResponse;
    }

    @Override
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(()-> new UserNotFoundException( "User not found with id: " + id));
        UserResponse userResponse = userMapper.toResponse(user);
        return userResponse;
    }

    @Override
    public UserResponse getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(()-> new UserNotFoundException( "User not found with email: " + email));;
        UserResponse userResponse = userMapper.toResponse(user);
        return userResponse;
    }

    @Override
    public Page<UserResponse> getStudents(Pageable pageable) {
        return userRepository
                .findByRole(Role.STUDENT, pageable)
                .map(userMapper::toResponse);
    }

    @Override
    public UserResponse updateUser(Long id, UpdateUserRequest request) {

        if (userRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
            throw new DuplicateEmailException("Email already belongs to another user");
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());

        user.setUpdatedAt(LocalDateTime.now());

        User updatedUser = userRepository.save(user);

        return userMapper.toResponse(updatedUser);
    }

    @Override
    public UserResponse changeUserStatus(Long id, ChangeUserStatusRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User not found with id: " + id
                        ));

        user.setStatus(request.getStatus());
        user.setUpdatedAt(LocalDateTime.now());

        User updatedUser = userRepository.save(user);

        return userMapper.toResponse(updatedUser);
    }


}
