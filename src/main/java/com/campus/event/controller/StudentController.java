package com.campus.event.controller;

import com.campus.event.entity.Event;
import com.campus.event.entity.Feedback;
import com.campus.event.entity.Student;
import com.campus.event.service.EventService;
import com.campus.event.service.StudentService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private EventService eventService;

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("student", new Student());
        return "student/register";
    }

    @PostMapping("/register")
    public String registerStudent(@Valid @ModelAttribute("student") Student student, BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "student/register";
        }
        try {
            studentService.registerStudent(student);
            redirectAttributes.addFlashAttribute("successMessage", "Registration successful! Please login.");
            return "redirect:/student/login";
        } catch (Exception e) {
            bindingResult.rejectValue("email", "error.student", "An account already exists for this email.");
            return "student/register";
        }
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "student/login";
    }

    @PostMapping("/login")
    public String loginStudent(@RequestParam("email") String email, @RequestParam("password") String password, HttpSession session, RedirectAttributes redirectAttributes) {
        Student student = studentService.loginStudent(email, password);
        if (student != null) {
            session.setAttribute("studentId", student.getId());
            session.setAttribute("studentName", student.getName());
            return "redirect:/student/dashboard";
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid email or password.");
            return "redirect:/student/login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/dashboard")
    public String showDashboard(HttpSession session, Model model) {
        if (session.getAttribute("studentId") == null) return "redirect:/student/login";
        
        // Fetch up to 3 upcoming events for the dashboard summary
        model.addAttribute("upcomingEvents", eventService.getUpcomingEvents());
        return "student/dashboard";
    }

    @GetMapping("/events")
    public String listEvents(HttpSession session, Model model, @RequestParam(value = "keyword", required = false) String keyword) {
        if (session.getAttribute("studentId") == null) return "redirect:/student/login";
        
        if (keyword != null && !keyword.isEmpty()) {
            model.addAttribute("events", eventService.searchEvents(keyword));
        } else {
            model.addAttribute("events", eventService.getAllEvents());
        }
        return "student/events";
    }

    @GetMapping("/events/{id}")
    public String viewEvent(@PathVariable("id") Long id, HttpSession session, Model model) {
        if (session.getAttribute("studentId") == null) return "redirect:/student/login";
        
        Event event = eventService.getEventById(id);
        if(event == null) return "redirect:/student/events";

        Long studentId = (Long) session.getAttribute("studentId");
        boolean isRegistered = eventService.hasStudentRegistered(studentId, id);
        
        model.addAttribute("event", event);
        model.addAttribute("isRegistered", isRegistered);
        return "student/event-details";
    }

    @PostMapping("/events/register/{id}")
    public String registerForEvent(@PathVariable("id") Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        Long studentId = (Long) session.getAttribute("studentId");
        if (studentId == null) return "redirect:/student/login";
        
        eventService.registerStudentForEvent(studentId, id);
        redirectAttributes.addFlashAttribute("successMessage", "Successfully registered for the event!");
        return "redirect:/student/events/" + id;
    }

    @GetMapping("/my-events")
    public String showMyEvents(HttpSession session, Model model) {
        Long studentId = (Long) session.getAttribute("studentId");
        if (studentId == null) return "redirect:/student/login";

        model.addAttribute("registrations", eventService.getStudentRegistrations(studentId));
        return "student/my-events";
    }

    @GetMapping("/feedback/{eventId}")
    public String showFeedbackForm(@PathVariable("eventId") Long eventId, HttpSession session, Model model) {
        if (session.getAttribute("studentId") == null) return "redirect:/student/login";
        
        Event event = eventService.getEventById(eventId);
        model.addAttribute("event", event);
        model.addAttribute("feedback", new Feedback());
        return "student/feedback";
    }

    @PostMapping("/feedback/{eventId}")
    public String submitFeedback(@PathVariable("eventId") Long eventId, @Valid @ModelAttribute("feedback") Feedback feedback, BindingResult bindingResult, HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        Long studentId = (Long) session.getAttribute("studentId");
        if (studentId == null) return "redirect:/student/login";

        if (bindingResult.hasErrors()) {
            model.addAttribute("event", eventService.getEventById(eventId));
            return "student/feedback";
        }

        eventService.submitFeedback(feedback, studentId, eventId);
        redirectAttributes.addFlashAttribute("successMessage", "Thank you for your feedback!");
        return "redirect:/student/my-events";
    }
}
