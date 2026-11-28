package com.invex.employees.dto;
import com.fasterxml.jackson.annotation.JsonFormat;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Past;
import javax.validation.constraints.Size;
import java.time.LocalDate;

public record EmployeeUpdateRequest(
        @Size(min = 1, max = 60, message = "El primer nombre debe tener entre 1 y 60 caracteres")
        String firstName,

        @Size(max = 60, message = "El segundo nombre no debe exceder 60 caracteres")
        String middleName,

        @Size(min = 1, max = 60, message = "El apellido paterno debe tener entre 1 y 60 caracteres")
        String lastName,

        @Size(max = 60, message = "El apellido materno no debe exceder 60 caracteres")
        String secondLastName,

        @Min(value = 18, message = "La edad mínima es 18 años")
        @Max(value = 100, message = "La edad máxima es 100 años")
        Integer age,

        @Size(min = 1, max = 20, message = "El género debe tener entre 1 y 20 caracteres")
        String gender,

        @Past(message = "La fecha de nacimiento debe ser anterior a hoy")
        @JsonFormat(pattern = "dd-MM-yyyy")
        LocalDate birthDate,

        @Size(min = 1, max = 100, message = "El puesto debe tener entre 1 y 100 caracteres")
        String position,

        Boolean active
) {
}