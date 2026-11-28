package com.invex.employees.dto;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.invex.employees.model.Employee;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record EmployeeResponse(
        Long id,
        String firstName,
        String middleName,
        String lastName,
        String secondLastName,
        Integer age,
        String gender,
        @JsonFormat(pattern = "dd-MM-yyyy")
        LocalDate birthDate,
        String position,
        @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss")
        LocalDateTime createdAt,
        Boolean active
) {
    public static EmployeeResponse fromEntity(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getMiddleName(),
                employee.getLastName(),
                employee.getSecondLastName(),
                employee.getAge(),
                employee.getGender(),
                employee.getBirthDate(),
                employee.getPosition(),
                employee.getCreatedAt(),
                employee.getActive()
        );
    }
}