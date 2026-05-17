package service.impl;

import dto.EmployeeCreateRequest;
import dto.EmployeeResponse;
import exceptions.EmployeeException;
import mapper.EmployeeMapper;
import model.Employee;
import repository.EmployeeRepository;
import service.EmployeeService;

import java.util.List;

public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository repository;
    private final EmployeeMapper mapper;

    public EmployeeServiceImpl(EmployeeRepository repository, EmployeeMapper mapper){
        this.repository = repository;
        this.mapper  = mapper;
    }

    @Override
    public EmployeeResponse createEmployee(EmployeeCreateRequest request) throws EmployeeException {
        Employee employee = mapper.fromEmployeeCreateRequest(request);

        Employee emp = repository.save(employee);

        return mapper.toEmployeeResponse(emp);
    }



    @Override
    public List<EmployeeResponse> getAllEmployees() throws EmployeeException {
        List<Employee> employees = repository.findAll(); // call ONCE, store it

        if (employees.isEmpty()) {
            throw new EmployeeException("No data yet.");
        }

        return employees.stream()
                .map(mapper::toEmployeeResponse)
                .toList();
    }

    @Override
    public EmployeeResponse getEmployeeById(Long id) throws EmployeeException {
        Employee emp = repository.findById(id);
        if (emp == null) {
            throw new EmployeeException("Employee with ID " + id + " not found.");
        }
        return mapper.toEmployeeResponse(emp);
    }



    @Override
    public EmployeeResponse updateEmployee(Long id, EmployeeCreateRequest request) throws EmployeeException {
        Employee existing = repository.findById(id);
        if (existing == null) {
            throw new EmployeeException("Employee with ID " + id + " not found.");
        }

        Employee updatedData = mapper.fromEmployeeCreateRequest(request);
        Employee result = repository.update(id, updatedData);

        if (result == null) {
            throw new EmployeeException("Update failed. Check DB connection or SQL.");
        }

        return mapper.toEmployeeResponse(result);
    }

    @Override
    public void deleteEmployee(Long id) throws EmployeeException {
        Employee existing = repository.findById(id);
        if (existing == null) {
            throw new EmployeeException("Employee with ID " + id + " not found.");
        }

        boolean deleted = repository.deleteById(id);
        if (!deleted) {
            throw new EmployeeException("Failed to delete employee.");
        }
    }




}
