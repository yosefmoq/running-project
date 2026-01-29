package com.yosefmoq.teammanagement.userservice.service;

import com.yosefmoq.teammanagement.userservice.dto.UserCreateRequest;
import com.yosefmoq.teammanagement.userservice.dto.UserResponse;
import com.yosefmoq.teammanagement.userservice.entity.User;
import com.yosefmoq.teammanagement.userservice.exception.DuplicateEmailException;
import com.yosefmoq.teammanagement.userservice.exception.UserNotFoundException;
import com.yosefmoq.teammanagement.userservice.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

  private final UserRepository userRepository;

  public UserResponse createUser(UserCreateRequest request) {
    if (userRepository.existsByEmail(request.getEmail())) {
      throw new DuplicateEmailException("Email already exists: " + request.getEmail());
    }

    User user = User.builder()
        .name(request.getName())
        .email(request.getEmail())
        .role(request.getRole())
        .build();

    User saved = userRepository.save(user);
    return toResponse(saved);
  }

  public UserResponse getUser(Long id) {
    User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    return toResponse(user);
  }

  public UserResponse updateUser(Long id, UserCreateRequest request) {
    User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    if (userRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
      throw new DuplicateEmailException("Email already exists: " + request.getEmail());
    }

    user.setName(request.getName());
    user.setEmail(request.getEmail());
    user.setRole(request.getRole());

    User saved = userRepository.save(user);
    return toResponse(saved);
  }

  public void deleteUser(Long id) {
    if (!userRepository.existsById(id)) {
      throw new UserNotFoundException(id);
    }
    userRepository.deleteById(id);
  }

  public List<UserResponse> listUsers() {
    return userRepository.findAll().stream().map(this::toResponse).toList();
  }

  private UserResponse toResponse(User user) {
    return UserResponse.builder()
        .id(user.getId())
        .name(user.getName())
        .email(user.getEmail())
        .role(user.getRole())
        .build();
  }
}
