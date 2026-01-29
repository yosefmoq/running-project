package com.yosefmoq.teammanagement.taskservice.exception;

public class AssignedUserNotFoundException extends RuntimeException {
  public AssignedUserNotFoundException(Long id) {
    super("Assigned user not found: " + id);
  }
}
