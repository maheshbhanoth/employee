package employee.service;

import employee.Entity.EmployeeEntity;
import employee.Repository.EmployeeRepo;
import employee.Service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTest {

    @Mock
    private EmployeeRepo repo;

    @InjectMocks
    private EmployeeService service;

    @Test
    void testCreateEmployee(){
        EmployeeEntity employee =new EmployeeEntity();
        employee.setId(1L);
        employee.setName("Bhanoth Mahesh");
        employee.setEmail("mahesh@gmail.com");
        employee.setSalary(345);

        when(repo.save(employee))
                .thenReturn(employee);

        EmployeeEntity result = service.create(employee);

        assertNotNull(result);
        assertEquals("Bhanoth Mahesh", result.getName());

        verify(repo, times(1)).save(employee);
    }

    @Test
    void testGetAllEmployees(){
        EmployeeEntity emp1 = new EmployeeEntity(1L, "Mahesh", "mahesh@gmail.com", 20000.00);
        EmployeeEntity emp2 = new EmployeeEntity(2L, "Vamshi", "vamshi@gmail.com", 30000.00);

        List<EmployeeEntity> employees = Arrays.asList(emp1, emp2);

        when(repo.findAll()).thenReturn(employees);

        List<EmployeeEntity> result= service.getAll();

        assertEquals(2, result.size());
        verify(repo, times(2)).findAll();

    }

    @Test
    void testGetEmployeeById(){
        EmployeeEntity emp=new EmployeeEntity(1L, "Mahesh", "mahesh@gmail.com", 20000.00);

        when(repo.findById(1L)).thenReturn(Optional.of(emp));

        EmployeeEntity result = service.getById(1L);

        assertEquals(1L, result.getId());
        assertEquals("Mahesh", result.getName());

        verify(repo, times(1)).findById(1L);
    }

    @Test
    void updateEmployee(){
        EmployeeEntity existing = new EmployeeEntity(1L, "Mahesh", "mahesh@gmail.com", 20000.00);

        EmployeeEntity updated = new EmployeeEntity(1L, "Mahesh Updated", "updated@gmail.com", 30000.00);

        when(repo.findById(1L)).thenReturn(Optional.of(existing));
        when(repo.save(any(EmployeeEntity.class))).thenReturn(updated);

        EmployeeEntity result = service.update(1L, updated);

        assertEquals("Mahesh Updated", result.getName());
        assertEquals("updated@gmail.com", result.getEmail());

        verify(repo).findById(1L);
        verify(repo).save(any(EmployeeEntity.class));

    }

    @Test
    void testDeleteEmployee(){
//        EmployeeEntity employee=new EmployeeEntity(1L, "Mahesh", "mahesh@gmail.com", 20000.00);

        doNothing()
                .when(repo)
                .deleteById(1L);

        service.delete(1L);

        verify(repo, times(1))
                .deleteById(1L);
    }
}
