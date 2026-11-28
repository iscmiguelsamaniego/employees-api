package com.invex.employees.dto;
import com.fasterxml.jackson.annotation.JsonFormat;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Past;
import javax.validation.constraints.Size;
import java.time.LocalDate;

public record EmployeeCreateRequest(
        @NotBlank(message = "El primer nombre es obligatorio")
        @Size(max = 60, message = "El primer nombre no debe exceder 60 caracteres")
        String firstName,

        @Size(max = 60, message = "El segundo nombre no debe exceder 60 caracteres")
        String middleName,

        @NotBlank(message = "El apellido paterno es obligatorio")
        @Size(max = 60, message = "El apellido paterno no debe exceder 60 caracteres")
        String lastName,

        @Size(max = 60, message = "El apellido materno no debe exceder 60 caracteres")
        String secondLastName,

        @NotNull(message = "La edad es obligatoria")
        @Min(value = 18, message = "La edad mínima es 18 años")
        @Max(value = 100, message = "La edad máxima es 100 años")
        Integer age,

        @NotBlank(message = "El género es obligatorio")
        @Size(max = 20, message = "El género no debe exceder 20 caracteres")
        String gender,

        @NotNull(message = "La fecha de nacimiento es obligatoria")
        @Past(message = "La fecha de nacimiento debe ser anterior a hoy")
        @JsonFormat(pattern = "dd-MM-yyyy")
        LocalDate birthDate,

        @NotBlank(message = "El puesto es obligatorio")
        @Size(max = 100, message = "El puesto no debe exceder 100 caracteres")
        String position,

        Boolean active
) {
}