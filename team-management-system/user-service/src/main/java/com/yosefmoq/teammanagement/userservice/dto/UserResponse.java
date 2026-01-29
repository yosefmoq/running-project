package com.yosefmoq.teammanagement.userservice.dto;

import com.yosefmoq.teammanagement.userservice.entity.UserRole;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class UserResponse {
  Long id;
  String name;
  String email;
  UserRole role;
}
