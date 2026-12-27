package com.example.studentmonolith.department.service;

import com.example.studentmonolith.department.model.Department;
import com.example.studentmonolith.department.repository.DepartmentRepository;
import com.example.studentmonolith.exception.ResourceNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DepartmentService {
    private final DepartmentRepository departments;

    public DepartmentService(DepartmentRepository departments) {
        this.departments = departments;
    }

    public List<Department> findAll() {
        return departments.findAll();
    }

    public Department findById(Long id) {
        return departments.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + id));
    }

    public Department create(Department department) {
        department.setId(null);
        return departments.save(department);
    }

    public Department update(Long id, Department update) {
        Department existing = findById(id);
        existing.setName(update.getName());
        return departments.save(existing);
    }

    public void delete(Long id) {
        departments.delete(findById(id));
    }
}
