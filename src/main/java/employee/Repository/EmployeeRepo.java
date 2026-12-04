package employee.Repository;


import employee.Entity.EmployeeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployeeRepo extends JpaRepository<EmployeeEntity, Long> {
    boolean existsByEmail(String email);
    Optional<EmployeeEntity> findByEmail(String email);
}
