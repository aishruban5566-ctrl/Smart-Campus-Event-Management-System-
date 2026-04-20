package com.campus.event.service;

import com.campus.event.entity.Event;
import com.campus.event.entity.Feedback;
import com.campus.event.entity.Registration;

import java.util.List;

public interface EventService {
    // Event Management
    List<Event> getAllEvents();
    List<Event> getUpcomingEvents();
    Event getEventById(Long id);
    Event saveEvent(Event event);
    void deleteEvent(Long id);
    List<Event> searchEvents(String keyword);

    // Registration Management
    Registration registerStudentForEvent(Long studentId, Long eventId);
    List<Registration> getStudentRegistrations(Long studentId);
    boolean hasStudentRegistered(Long studentId, Long eventId);
    long getEventRegistrationCount(Long eventId);

    // Feedback Management
    Feedback submitFeedback(Feedback feedback, Long studentId, Long eventId);
    List<Feedback> getEventFeedback(Long eventId);
}
