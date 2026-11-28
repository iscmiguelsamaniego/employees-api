package com.invex.employees.service.impl;
import com.invex.employees.dto.EmployeeCreateRequest;
import com.invex.employees.dto.EmployeeResponse;
import com.invex.employees.dto.EmployeeUpdateRequest;
import com.invex.employees.exception.EmployeeNotFoundException;
import com.invex.employees.model.Employee;
import com.invex.employees.repository.EmployeeRepository;
import com.invex.employees.service.EmployeeService;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository repository;

    public EmployeeServiceImpl(EmployeeRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> findAll() {
        return repository.findAll().stream()
                .map(EmployeeResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse findById(Long id) {
        Employee employee = repository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
        return EmployeeResponse.fromEntity(employee);
    }

    @Override
    @Transactional
    public List<EmployeeResponse> createAll(List<EmployeeCreateRequest> requests) {
        List<Employee> entities = requests.stream()
                .map(this::toEntity)
                .toList();
        return repository.saveAll(entities).stream()
                .map(EmployeeResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional
    public EmployeeResponse update(Long id, EmployeeUpdateRequest request) {
        Employee employee = repository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));

        if (request.firstName() != null) employee.setFirstName(request.firstName());
        if (request.middleName() != null) employee.setMiddleName(request.middleName());
        if (request.lastName() != null) employee.setLastName(request.lastName());
        if (request.secondLastName() != null) employee.setSecondLastName(request.secondLastName());
        if (request.age() != null) employee.setAge(request.age());
        if (request.gender() != null) employee.setGender(request.gender());
        if (request.birthDate() != null) employee.setBirthDate(request.birthDate());
        if (request.position() != null) employee.setPosition(request.position());
        if (request.active() != null) employee.setActive(request.active());

        return EmployeeResponse.fromEntity(repository.save(employee));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EmployeeNotFoundException(id);
        }
        repository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> searchByName(String name) {
        if (name == null || name.isBlank()) {
            return findAll();
        }

        String term = name.trim();
        Employee probe = new Employee();
        probe.setFirstName(term);
        probe.setMiddleName(term);
        probe.setLastName(term);
        probe.setSecondLastName(term);
        probe.setActive(null);

        ExampleMatcher matcher = ExampleMatcher.matchingAny()
                .withIgnoreNullValues()
                .withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING)
                .withIgnoreCase();

        return repository.findAll(Example.of(probe, matcher)).stream()
                .map(EmployeeResponse::fromEntity)
                .toList();
    }

    private Employee toEntity(EmployeeCreateRequest req) {
        Employee employee = new Employee();
        employee.setFirstName(req.firstName());
        employee.setMiddleName(req.middleName());
        employee.setLastName(req.lastName());
        employee.setSecondLastName(req.secondLastName());
        employee.setAge(req.age());
        employee.setGender(req.gender());
        employee.setBirthDate(req.birthDate());
        employee.setPosition(req.position());
        employee.setActive(req.active() != null ? req.active() : Boolean.TRUE);
        return employee;
    }
}