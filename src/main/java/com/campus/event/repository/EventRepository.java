package com.campus.event.repository;

import com.campus.event.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByDateAfterOrderByDateAsc(LocalDate date);
    
    // For searches
    List<Event> findByTitleContainingIgnoreCaseOrDepartmentContainingIgnoreCaseOrTypeContainingIgnoreCase(String title, String department, String type);
}
