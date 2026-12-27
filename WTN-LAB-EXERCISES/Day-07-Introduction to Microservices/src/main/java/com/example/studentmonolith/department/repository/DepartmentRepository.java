package com.example.studentmonolith.department.repository;

import com.example.studentmonolith.department.model.Department;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
}
