package com.campus.event.repository;

import com.campus.event.entity.Registration;
import com.campus.event.entity.Event;
import com.campus.event.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    List<Registration> findByStudent(Student student);
    List<Registration> findByEvent(Event event);
    Optional<Registration> findByStudentAndEvent(Student student, Event event);
    long countByEvent(Event event);
}
