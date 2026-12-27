package com.example.studentmanagement.repository;

import com.example.studentmanagement.model.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {
    boolean existsByEmail(String email);
    boolean existsByEmailAndStudentIdNot(String email, Long studentId);

    Page<Student> findByDepartment_Name(String name, Pageable pageable);

    @Query("select s from Student s where s.marks > :value order by s.marks desc")
    List<Student> findAboveMarks(@Param("value") double value);
    @Query("select s from Student s where lower(s.studentName) like lower(concat('%', :keyword, '%'))")
    List<Student> searchName(@Param("keyword") String keyword);
    @Query("select s from Student s where s.marks between :min and :max")
    List<Student> findBetweenMarks(@Param("min") double min, @Param("max") double max);
    @Query("select s from Student s where lower(s.address.city) = lower(:city)")
    List<Student> findByCity(@Param("city") String city);
    @Query("select s from Student s join s.courses c where lower(c.name) = lower(:courseName)")
    List<Student> findByCourseName(@Param("courseName") String courseName);
    @Query("select avg(s.marks) from Student s")
    Double averageMarks();
    @Query("select s.department.name, count(s) from Student s group by s.department.name")
    List<Object[]> countByDepartment();
}
