package employee.Controller;

import employee.Entity.EmployeeEntity;
import employee.Service.EmployeeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/employee")
public class EmployeeCondtroller {

    private final EmployeeService service;

    public EmployeeCondtroller(EmployeeService service){
        this.service=service;
    }

    //creating a new employee.
    @PostMapping("/create")
    public EmployeeEntity create(@RequestBody EmployeeEntity employee){
        return service.create(employee);
    }

    //getting an employee list.
    @GetMapping("/list")
    public List<EmployeeEntity> getAll(){
        return service.getAll();
    }

    //get employee details by using Employee ID.
    @GetMapping("/{id}")
    public EmployeeEntity getById(@PathVariable Long id){
        return service.getById(id);
    }

    //Update details of the user
    @PutMapping("/{id}")
    public EmployeeEntity update(@PathVariable Long id, @RequestBody EmployeeEntity employee){
        return service.update(id, employee);
    }

    //delete employee using emp ID
    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id){
        service.delete(id);
        return "employee deleted successfully";
    }


}
