package com.yosefmoq.teammanagement.taskservice.feign;

import com.yosefmoq.teammanagement.taskservice.dto.UserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "USER-SERVICE", path = "/api/users")
public interface UserClient {

  @GetMapping("/{id}")
  UserDto getUserById(@PathVariable("id") Long id);
}
