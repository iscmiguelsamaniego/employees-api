package com.invex.employees.service.impl;
import com.invex.employees.dto.EmployeeCreateRequest;
import com.invex.employees.dto.EmployeeResponse;
import com.invex.employees.dto.EmployeeUpdateRequest;
import com.invex.employees.exception.EmployeeNotFoundException;
import com.invex.employees.model.Employee;
import com.invex.employees.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Example;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository repository;

    @InjectMocks
    private EmployeeServiceImpl service;

    private Employee sampleEmployee;

    @BeforeEach
    void setUp() {
        sampleEmployee = new Employee();
        sampleEmployee.setId(1L);
        sampleEmployee.setFirstName("Juan");
        sampleEmployee.setMiddleName("Carlos");
        sampleEmployee.setLastName("Pérez");
        sampleEmployee.setSecondLastName("López");
        sampleEmployee.setAge(30);
        sampleEmployee.setGender("Masculino");
        sampleEmployee.setBirthDate(LocalDate.of(1996, 5, 15));
        sampleEmployee.setPosition("Java Backend Developer");
        sampleEmployee.setCreatedAt(LocalDateTime.of(2026, 11, 27, 23, 30));
        sampleEmployee.setActive(true);
    }

    @Test
    @DisplayName("findAll debe retornar la lista mapeada de empleados")
    void findAll_returnsEmployeeList() {
        when(repository.findAll()).thenReturn(List.of(sampleEmployee));

        List<EmployeeResponse> result = service.findAll();

        assertEquals(1, result.size());
        assertEquals("Juan", result.get(0).firstName());
        verify(repository).findAll();
    }

    @Test
    @DisplayName("findById debe retornar el empleado cuando existe")
    void findById_whenExists_returnsEmployee() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleEmployee));

        EmployeeResponse result = service.findById(1L);

        assertEquals(1L, result.id());
        assertEquals("Pérez", result.lastName());
    }

    @Test
    @DisplayName("findById debe lanzar EmployeeNotFoundException cuando no existe")
    void findById_whenNotFound_throwsException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    @DisplayName("createAll debe guardar múltiples empleados y asignar active=true por defecto")
    void createAll_savesMultipleEmployees() {
        EmployeeCreateRequest req = new EmployeeCreateRequest(
                "Ana", null, "Torres", "Ruiz", 27,
                "Femenino", LocalDate.of(1999, 3, 10), "QA Engineer", null
        );

        when(repository.saveAll(anyList())).thenAnswer(invocation -> {
            List<Employee> list = invocation.getArgument(0);
            list.get(0).setId(2L);
            return list;
        });

        List<EmployeeResponse> responses = service.createAll(List.of(req));

        assertEquals(1, responses.size());
        assertEquals(2L, responses.get(0).id());
        assertTrue(responses.get(0).active());
        verify(repository).saveAll(anyList());
    }

    @Test
    @DisplayName("update debe actualizar solo los campos no nulos sin sobrescribir los demás")
    void update_partiallyUpdatesEmployee() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleEmployee));
        when(repository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        EmployeeUpdateRequest updateReq = new EmployeeUpdateRequest(
                null, null, null, null, 31, null, null, "Senior Java Developer", null
        );

        EmployeeResponse updated = service.update(1L, updateReq);

        assertEquals(31, updated.age());
        assertEquals("Senior Java Developer", updated.position());
        assertEquals("Juan", updated.firstName());
        assertEquals("Pérez", updated.lastName());
    }

    @Test
    @DisplayName("delete debe eliminar cuando el ID existe y lanzar excepción si no existe")
    void delete_checksExistenceBeforeDeleting() {
        when(repository.existsById(1L)).thenReturn(true);
        when(repository.existsById(99L)).thenReturn(false);

        assertDoesNotThrow(() -> service.delete(1L));
        verify(repository).deleteById(1L);

        assertThrows(EmployeeNotFoundException.class, () -> service.delete(99L));
        verify(repository, never()).deleteById(99L);
    }

    @Test
    @DisplayName("searchByName debe consultar por Example cuando hay término y listar todos si viene vacío")
    @SuppressWarnings("unchecked")
    void searchByName_searchesByExampleOrFallsBackToFindAll() {
        when(repository.findAll(any(Example.class))).thenReturn(List.of(sampleEmployee));
        when(repository.findAll()).thenReturn(List.of(sampleEmployee));

        List<EmployeeResponse> byTerm = service.searchByName("juan");
        assertEquals(1, byTerm.size());
        verify(repository).findAll(any(Example.class));

        List<EmployeeResponse> blank = service.searchByName("   ");
        assertEquals(1, blank.size());
        verify(repository).findAll();
    }
}