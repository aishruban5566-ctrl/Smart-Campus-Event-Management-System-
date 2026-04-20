package com.campus.event.controller;

import com.campus.event.entity.Admin;
import com.campus.event.entity.Event;
import com.campus.event.service.AdminService;
import com.campus.event.service.EventService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private EventService eventService;

    @GetMapping("/login")
    public String showLoginForm() {
        return "admin/login";
    }

    @PostMapping("/login")
    public String loginAdmin(@RequestParam("username") String username, @RequestParam("password") String password, HttpSession session, RedirectAttributes redirectAttributes) {
        Admin admin = adminService.loginAdmin(username, password);
        if (admin != null) {
            session.setAttribute("adminId", admin.getId());
            session.setAttribute("adminUsername", admin.getUsername());
            return "redirect:/admin/dashboard";
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid administrator credentials.");
            return "redirect:/admin/login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/dashboard")
    public String showDashboard(HttpSession session, Model model) {
        if (session.getAttribute("adminId") == null) return "redirect:/admin/login";

        model.addAttribute("events", eventService.getAllEvents());
        return "admin/dashboard";
    }

    @GetMapping("/events/add")
    public String showAddEventForm(HttpSession session, Model model) {
        if (session.getAttribute("adminId") == null) return "redirect:/admin/login";

        model.addAttribute("event", new Event());
        return "admin/manage-events";
    }

    @PostMapping("/events/add")
    public String addEvent(@Valid @ModelAttribute("event") Event event, BindingResult bindingResult, HttpSession session, RedirectAttributes redirectAttributes) {
        if (session.getAttribute("adminId") == null) return "redirect:/admin/login";

        if (bindingResult.hasErrors()) {
            return "admin/manage-events";
        }

        eventService.saveEvent(event);
        redirectAttributes.addFlashAttribute("successMessage", "Event added successfully!");
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/events/edit/{id}")
    public String showEditEventForm(@PathVariable("id") Long id, HttpSession session, Model model) {
        if (session.getAttribute("adminId") == null) return "redirect:/admin/login";

        Event event = eventService.getEventById(id);
        if(event == null) return "redirect:/admin/dashboard";

        model.addAttribute("event", event);
        return "admin/manage-events";
    }

    @PostMapping("/events/edit/{id}")
    public String updateEvent(@PathVariable("id") Long id, @Valid @ModelAttribute("event") Event event, BindingResult bindingResult, HttpSession session, RedirectAttributes redirectAttributes) {
        if (session.getAttribute("adminId") == null) return "redirect:/admin/login";

        if (bindingResult.hasErrors()) {
            return "admin/manage-events";
        }

        event.setId(id);
        eventService.saveEvent(event);
        redirectAttributes.addFlashAttribute("successMessage", "Event updated successfully!");
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/events/delete/{id}")
    public String deleteEvent(@PathVariable("id") Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (session.getAttribute("adminId") == null) return "redirect:/admin/login";

        eventService.deleteEvent(id);
        redirectAttributes.addFlashAttribute("successMessage", "Event deleted successfully!");
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/statistics/{id}")
    public String showEventStatistics(@PathVariable("id") Long id, HttpSession session, Model model) {
        if (session.getAttribute("adminId") == null) return "redirect:/admin/login";

        Event event = eventService.getEventById(id);
        if(event == null) return "redirect:/admin/dashboard";

        long registrationCount = eventService.getEventRegistrationCount(id);
        
        model.addAttribute("event", event);
        model.addAttribute("registrationCount", registrationCount);
        model.addAttribute("feedbacks", eventService.getEventFeedback(id));
        return "admin/statistics";
    }
}
