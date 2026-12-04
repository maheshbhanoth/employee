package employee.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import employee.Controller.EmployeeCondtroller;
import employee.Entity.EmployeeEntity;
import employee.Service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeeCondtroller.class)
public class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService service;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testCreateEmployee() throws Exception {
    //mock data
        EmployeeEntity employee =
                new EmployeeEntity(
                        1L,
                        "Mahesh",
                        "mahesh@gmail.com",
                        60000.00
                );

        when(service.create(any(EmployeeEntity.class)))
                .thenReturn(employee);

        mockMvc.perform(
                        post("/employee/create")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(employee))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Mahesh"))
                .andExpect(jsonPath("$.email").value("mahesh@gmail.com"))
                .andExpect(jsonPath("$.salary").value(60000.00));
    }

    @Test
    void testGetAllEmployees() throws Exception {
    //mock data..
        EmployeeEntity emp1 =
                new EmployeeEntity(
                        1L,
                        "Mahesh",
                        "mahesh@gmail.com",
                        60000.00
                );

        EmployeeEntity emp2 =
                new EmployeeEntity(
                        2L,
                        "Ganesh",
                        "ganesh@gmail.com",
                        70000.00
                );

        when(service.getAll())
                .thenReturn(Arrays.asList(emp1, emp2));

        mockMvc.perform(get("/employee/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Mahesh"))
                .andExpect(jsonPath("$[1].name").value("Ganesh"));
    }

    @Test
    void testGetEmployeeById() throws Exception {
    //mock data instead touching DB
        EmployeeEntity employee =
                new EmployeeEntity(
                        1L,
                        "Mahesh",
                        "mahesh@gmail.com",
                        60000.00
                );

        when(service.getById(1L))
                .thenReturn(employee);

        mockMvc.perform(get("/employee/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Mahesh"))
                .andExpect(jsonPath("$.email").value("mahesh@gmail.com"));
    }

    @Test
    void testUpdateEmployee() throws Exception {
    //mock data instead touching DB
        EmployeeEntity updated =
                new EmployeeEntity(
                        1L,
                        "Mahesh Updated",
                        "updated@gmail.com",
                        75000.00
                );

        when(service.update(
                eq(1L),
                any(EmployeeEntity.class)
        )).thenReturn(updated);

        mockMvc.perform(
                        put("/employee/1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(updated))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name")
                        .value("Mahesh Updated"))
                .andExpect(jsonPath("$.email")
                        .value("updated@gmail.com"));
    }

    @Test
    void testDeleteEmployee() throws Exception {

        mockMvc.perform(delete("/employee/1"))
                .andExpect(status().isOk())
                .andExpect(content()
                        .string("employee deleted successfully"));
    }
}