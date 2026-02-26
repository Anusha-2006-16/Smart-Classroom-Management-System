package com.smartclassroom.Smart_Classroom.controller;

import com.smartclassroom.Smart_Classroom.model.*;
import com.smartclassroom.Smart_Classroom.repository.UserRepository;
import com.smartclassroom.Smart_Classroom.service.AdminService;
import com.smartclassroom.Smart_Classroom.service.ClassroomService;
import com.smartclassroom.Smart_Classroom.service.SubjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;

@Controller
@RequestMapping("/api/admin")
public class AdminController {
    private final ClassroomService classroomService;;
    private final AdminService adminService;
    private final UserRepository userRepository;
    private final SubjectService subjectService;
    public AdminController(SubjectService subjectService, UserRepository userRepository,ClassroomService classroomService, AdminService adminService) {
        this.subjectService = subjectService;
        this.userRepository = userRepository;
        this.classroomService = classroomService;
        this.adminService = adminService;
    }

    @GetMapping("/dashboard")
    public String adminDashboard(){
        return "adminDashboard";
    }

//    CREATE CLASSROOM
    @GetMapping("/classroom")
    public String classroomForm(Model model){
        model.addAttribute("classroom", new Classroom());
        return "classroomForm";
    }
    @PostMapping("/classroom")
    public String addClassroom(@ModelAttribute("classroom") Classroom classroom){
        adminService.createClassroom(classroom);
        return "redirect:/api/admin/classroom";
    }
//    CREATE TEACHER
    @GetMapping("/teacher")
    public String addTeacherForm(Model model) {
        model.addAttribute("user", new User());
        return "addTeacherForm";
    }

    @PostMapping("/teacher")
    public String addTeacher(@ModelAttribute("user") User user) {
      adminService.addTeacher(user);
        return "redirect:/api/admin/dashboard";
    }

    //CREATE STUDENT
    @GetMapping("/student")
    public String addStudentForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("classrooms",classroomService.getAllClassrooms());
        model.addAttribute("sections",Section.values());
        return "addStudentForm";
    }
    @PostMapping("/student")
    public String addStudent(@ModelAttribute("user") User user) {
        adminService.addStudent(user);
        return "redirect:/api/admin/student";
    }

    @GetMapping("/subject")
    public String addSubjectForm(Model model){
        model.addAttribute("subject",new Subject());

        model.addAttribute("teachers",userRepository.findByRole(Role.TEACHER));
        model.addAttribute("classrooms",classroomService.getAllClassrooms());
        return "addSubjectForm";
    }
    @PostMapping("/subject")
    public String addSubject( @RequestParam String name,
                              @RequestParam Long teacher,
                              @RequestParam Long classroom,
                              Model model){
        adminService.addSubject(name,teacher,classroom);
        return "redirect:/api/admin/dashboard";
    }

    //VIEW ALL CLASSROOMS
    @GetMapping("/classrooms")
    public String viewAllClassrooms(Model model){
        model.addAttribute("classrooms",classroomService.getAllClassrooms());
        return "viewAllClassroomsForAdmin";
    }

    //View all users
    @GetMapping("/users")
    public String viewAllUsers(Model model){
        model.addAttribute("users",userRepository.findAll());
        return "viewAllUsersForAdmin";
    }

    //Create Timetable
    @GetMapping("/timetable")
    public String timetableForm(Model model){
        model.addAttribute("classrooms", classroomService.getAllClassrooms());
        model.addAttribute("subjects", subjectService.getAllSubjects());
        model.addAttribute("teachers", userRepository.findByRole(Role.TEACHER));
        model.addAttribute("timeSlots", TimeSlot.values());
        model.addAttribute("sections", Section.values());
        model.addAttribute("days", Day.values());
        return "timetableForm";
    }

    @PostMapping("/timetable")
    public String saveTimetable(
            @RequestParam Day day,
            @RequestParam Section section,
            @RequestParam TimeSlot timeSlot,
            @RequestParam Long classroom,
            @RequestParam Long subject,
            @RequestParam Long teacherId
    ) {
        adminService.addTimetable(
                day, section, timeSlot,
                classroom, subject, teacherId
        );
        return "redirect:/api/admin/dashboard";
    }





}
