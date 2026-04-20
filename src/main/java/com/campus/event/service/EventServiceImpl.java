package com.campus.event.service;

import com.campus.event.entity.Event;
import com.campus.event.entity.Feedback;
import com.campus.event.entity.Registration;
import com.campus.event.entity.Student;
import com.campus.event.repository.EventRepository;
import com.campus.event.repository.FeedbackRepository;
import com.campus.event.repository.RegistrationRepository;
import com.campus.event.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class EventServiceImpl implements EventService {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private RegistrationRepository registrationRepository;

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Override
    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    @Override
    public List<Event> getUpcomingEvents() {
        return eventRepository.findByDateAfterOrderByDateAsc(LocalDate.now().minusDays(1));
    }

    @Override
    public Event getEventById(Long id) {
        return eventRepository.findById(id).orElse(null);
    }

    @Override
    public Event saveEvent(Event event) {
        return eventRepository.save(event);
    }

    @Override
    public void deleteEvent(Long id) {
        eventRepository.deleteById(id);
    }

    @Override
    public List<Event> searchEvents(String keyword) {
        return eventRepository.findByTitleContainingIgnoreCaseOrDepartmentContainingIgnoreCaseOrTypeContainingIgnoreCase(keyword, keyword, keyword);
    }

    @Override
    public Registration registerStudentForEvent(Long studentId, Long eventId) {
        Optional<Student> student = studentRepository.findById(studentId);
        Optional<Event> event = eventRepository.findById(eventId);

        if (student.isPresent() && event.isPresent()) {
            Optional<Registration> existing = registrationRepository.findByStudentAndEvent(student.get(), event.get());
            if (existing.isEmpty()) {
                Registration registration = new Registration();
                registration.setStudent(student.get());
                registration.setEvent(event.get());
                return registrationRepository.save(registration);
            }
        }
        return null; // Already registered or invalid users/events
    }

    @Override
    public List<Registration> getStudentRegistrations(Long studentId) {
        Optional<Student> student = studentRepository.findById(studentId);
        return student.map(registrationRepository::findByStudent).orElse(null);
    }

    @Override
    public boolean hasStudentRegistered(Long studentId, Long eventId) {
        Optional<Student> student = studentRepository.findById(studentId);
        Optional<Event> event = eventRepository.findById(eventId);
        if (student.isPresent() && event.isPresent()) {
            return registrationRepository.findByStudentAndEvent(student.get(), event.get()).isPresent();
        }
        return false;
    }

    @Override
    public long getEventRegistrationCount(Long eventId) {
        Optional<Event> event = eventRepository.findById(eventId);
        return event.map(registrationRepository::countByEvent).orElse(0L);
    }

    @Override
    public Feedback submitFeedback(Feedback feedback, Long studentId, Long eventId) {
        Optional<Student> student = studentRepository.findById(studentId);
        Optional<Event> event = eventRepository.findById(eventId);
        if (student.isPresent() && event.isPresent()) {
            feedback.setStudent(student.get());
            feedback.setEvent(event.get());
            return feedbackRepository.save(feedback);
        }
        return null;
    }

    @Override
    public List<Feedback> getEventFeedback(Long eventId) {
        Optional<Event> event = eventRepository.findById(eventId);
        return event.map(feedbackRepository::findByEvent).orElse(null);
    }
}
