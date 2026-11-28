package com.invex.employees.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.invex.employees.dto.EmployeeCreateRequest;
import com.invex.employees.dto.EmployeeResponse;
import com.invex.employees.dto.EmployeeUpdateRequest;
import com.invex.employees.exception.EmployeeNotFoundException;
import com.invex.employees.exception.GlobalExceptionHandler;
import com.invex.employees.service.EmployeeService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
@Import(GlobalExceptionHandler.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmployeeService employeeService;

    private EmployeeResponse sampleResponse() {
        return new EmployeeResponse(
                1L, "Juan", "Carlos", "Pérez", "López",
                30, "Masculino", LocalDate.of(1996, 5, 15),
                "Java Backend Developer", LocalDateTime.of(2026, 11, 27, 23, 30, 0), true
        );
    }

    @Test
    @DisplayName("GET /employees debe retornar 200 OK con lista de empleados")
    void getAllEmployees_returns200() throws Exception {
        when(employeeService.findAll()).thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get("/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].firstName").value("Juan"))
                .andExpect(jsonPath("$[0].birthDate").value("15-05-1996"));
    }

    @Test
    @DisplayName("GET /employees/{id} debe retornar 404 cuando no existe")
    void getEmployeeById_whenNotFound_returns404() throws Exception {
        when(employeeService.findById(999L)).thenThrow(new EmployeeNotFoundException(999L));

        mockMvc.perform(get("/employees/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Empleado no encontrado con id: 999"));
    }

    @Test
    @DisplayName("POST /employees debe retornar 201 Created al insertar empleados válidos")
    void createEmployees_whenValid_returns201() throws Exception {
        EmployeeCreateRequest request = new EmployeeCreateRequest(
                "Juan", "Carlos", "Pérez", "López",
                30, "Masculino", LocalDate.of(1996, 5, 15),
                "Java Backend Developer", true
        );
        when(employeeService.createAll(anyList())).thenReturn(List.of(sampleResponse()));

        mockMvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(List.of(request))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    @DisplayName("POST /employees debe retornar 400 Bad Request cuando falla validación")
    void createEmployees_whenInvalid_returns400() throws Exception {
        String invalidPayload = """
                [{"firstName":"","lastName":"Test","age":15,"gender":"M","birthDate":"01-01-2011","position":"Intern"}]
                """;

        mockMvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("PUT /employees/{id} debe retornar 200 OK al actualizar")
    void updateEmployee_returns200() throws Exception {
        EmployeeUpdateRequest updateRequest = new EmployeeUpdateRequest(
                null, null, null, null, 31, null, null, "Tech Lead", null
        );
        when(employeeService.update(eq(1L), any(EmployeeUpdateRequest.class))).thenReturn(sampleResponse());

        mockMvc.perform(put("/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("DELETE /employees/{id} debe retornar 204 No Content")
    void deleteEmployee_returns204() throws Exception {
        doNothing().when(employeeService).delete(1L);

        mockMvc.perform(delete("/employees/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("GET /employees/search debe retornar 200 OK con coincidencias")
    void searchEmployees_returns200() throws Exception {
        when(employeeService.searchByName("juan")).thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get("/employees/search").param("name", "juan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName").value("Juan"));
    }
}