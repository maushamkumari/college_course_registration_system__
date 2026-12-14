package com.college.courseregistration.controller;

import com.college.courseregistration.dto.CourseCreateRequest;
import com.college.courseregistration.dto.CourseDTO;
import com.college.courseregistration.dto.StudentRegisterRequest;
import com.college.courseregistration.dto.StudentResponse;
import com.college.courseregistration.service.AuthService;
import com.college.courseregistration.service.CourseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class RegistrationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthService authService;

    @Autowired
    private CourseService courseService;

    @Test
    public void testEnrollAndCancelApi() throws Exception {
        StudentResponse student = authService.registerStudent(new StudentRegisterRequest(
                "STU_REG_API", "Reg Api Student", "regapi@college.edu", "password", "CS", 1
        ));

        CourseDTO course = courseService.createCourse(new CourseCreateRequest(
                "API101", "API Course", "Desc", 3, 10, "Prof", "MWF", Collections.emptyList()
        ));

        String enrollJson = "{" +
                "\"studentId\":" + student.getId() + "," +
                "\"courseId\":" + course.getId() +
                "}";

        mockMvc.perform(post("/api/registrations/enroll")
                .contentType(MediaType.APPLICATION_JSON)
                .content(enrollJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("ENROLLED"));

        mockMvc.perform(get("/api/registrations/student/" + student.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].courseCode").value("API101"));

        mockMvc.perform(post("/api/registrations/cancel")
                .param("studentId", student.getId().toString())
                .param("courseId", course.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
