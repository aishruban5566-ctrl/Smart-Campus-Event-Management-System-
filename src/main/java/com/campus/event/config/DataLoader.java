package com.campus.event.config;

import com.campus.event.entity.Admin;
import com.campus.event.entity.Event;
import com.campus.event.entity.Student;
import com.campus.event.repository.AdminRepository;
import com.campus.event.repository.EventRepository;
import com.campus.event.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private EventRepository eventRepository;

    @Override
    public void run(String... args) throws Exception {
        // Load initial admin if not present
        if (adminRepository.count() == 0) {
            Admin admin = new Admin();
            admin.setUsername("admin");
            admin.setPassword("admin123");
            adminRepository.save(admin);
            System.out.println("Default admin user created: admin / admin123");
        }

        // Load some students if not present
        if (studentRepository.count() == 0) {
            Student s1 = new Student();
            s1.setName("John Doe");
            s1.setEmail("john@student.edu");
            s1.setPassword("password");
            studentRepository.save(s1);
            
            Student s2 = new Student();
            s2.setName("Jane Smith");
            s2.setEmail("jane@student.edu");
            s2.setPassword("password");
            studentRepository.save(s2);
            System.out.println("Default students created: john@student.edu / password | jane@student.edu / password");
        }

        // Load some events if not present
        if (eventRepository.count() == 0) {
            Event e1 = new Event();
            e1.setTitle("Spring Tech Symposium");
            e1.setDescription("Annual technology symposium featuring guest speakers from leading tech companies and student project showcases.");
            e1.setDate(LocalDate.now().plusDays(10));
            e1.setDepartment("Computer Science");
            e1.setType("Conference");
            e1.setLocation("Main Auditorium");
            eventRepository.save(e1);

            Event e2 = new Event();
            e2.setTitle("Campus Startup Pitch");
            e2.setDescription("Got an idea? Pitch it to local investors and alumni for a chance to win seed funding.");
            e2.setDate(LocalDate.now().plusDays(5));
            e2.setDepartment("Business & Entrepreneurship");
            e2.setType("Workshop");
            e2.setLocation("Innovation Lab");
            eventRepository.save(e2);

            Event e3 = new Event();
            e3.setTitle("Art and Culture Festival");
            e3.setDescription("A weekend filled with music, dance, and art exhibitions celebrating diversity on campus.");
            e3.setDate(LocalDate.now().plusDays(20));
            e3.setDepartment("Arts & Humanities");
            e3.setType("Festival");
            e3.setLocation("Campus Grounds");
            eventRepository.save(e3);
            
            System.out.println("Sample events created.");
        }
    }
}
