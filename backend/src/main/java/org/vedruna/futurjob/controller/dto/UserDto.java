package org.vedruna.futurjob.controller.dto;

import java.time.LocalDate;
import lombok.Data;

@Data
public class UserDto {

  Integer userId;

  String username;

  String email;

  LocalDate createDate;

  LocalDate accountExpirationDate;

  Boolean isLocked;

  LocalDate credentialsExpirationDate;

  Boolean isEnabled;

  String userRolName;
}
