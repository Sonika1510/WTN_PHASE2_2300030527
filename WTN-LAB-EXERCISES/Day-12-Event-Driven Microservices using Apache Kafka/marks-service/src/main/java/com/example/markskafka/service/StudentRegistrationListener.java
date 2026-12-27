package com.example.markskafka.service;

import com.example.markskafka.event.StudentRegisteredEvent;
import com.example.markskafka.model.RegisteredStudent;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class StudentRegistrationListener {
    private static final Logger log = LoggerFactory.getLogger(StudentRegistrationListener.class);
    private final ConcurrentMap<Long, RegisteredStudent> registeredStudents = new ConcurrentHashMap<>();

    @KafkaListener(topics = "${app.kafka.topic}", groupId = "${spring.kafka.consumer.group-id}")
    public void onStudentRegistered(StudentRegisteredEvent event) {
        RegisteredStudent registered = new RegisteredStudent(event, "READY_FOR_MARKS");
        registeredStudents.put(event.studentId(), registered);
        log.info("Received student registration event: studentId={}, name={}, marksStatus={}",
                event.studentId(), event.name(), registered.marksStatus());
    }

    public List<RegisteredStudent> findAll() {
        return registeredStudents.values().stream()
                .sorted(Comparator.comparing(student -> student.event().studentId()))
                .toList();
    }

    public RegisteredStudent findByStudentId(Long studentId) {
        return registeredStudents.get(studentId);
    }
}
