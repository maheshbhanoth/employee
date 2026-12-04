package employee.Service;

import employee.Entity.EmployeeEntity;
import employee.Repository.EmployeeRepo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepo repo;

    public EmployeeService(EmployeeRepo repo){
        this.repo=repo;
    }
    public EmployeeEntity create(EmployeeEntity employee){
        if (repo.existsByEmail(employee.getEmail())){
            throw new RuntimeException("Employee Already Exists!!");
        }
        return repo.save(employee);
    }

    public List<EmployeeEntity> getAll(){
        List<EmployeeEntity> employees=repo.findAll();
        if (employees.isEmpty()){
            throw new RuntimeException("Employee List is Empty");
        }
        return repo.findAll();
    }

    public EmployeeEntity getById(Long id){
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Employee with id not found: "+id));
    }

    public EmployeeEntity update(Long id, EmployeeEntity employee){
        EmployeeEntity existing=repo.findById(id).orElseThrow(()-> new RuntimeException("Employee Not Found With Id: "+id));

        existing.setName(employee.getName());
        existing.setEmail(employee.getEmail());
        existing.setSalary(employee.getSalary());

        return repo.save(existing);
    }

    //we can alose use some more corner cases.
    public void delete(Long id){
        repo.deleteById(id);
    }
}
