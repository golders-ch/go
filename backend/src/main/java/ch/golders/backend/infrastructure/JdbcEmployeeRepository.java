package ch.golders.backend.infrastructure;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import ch.golders.backend.domain.Employee;
import ch.golders.backend.domain.EmployeeRepository;

import ch.golders.backend.domain.Role;

@Repository
public class JdbcEmployeeRepository implements EmployeeRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcEmployeeRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private Employee mapEmployee(ResultSet row, int rowNumber) throws SQLException {
        return new Employee(
                row.getString("entraId"),
                Role.valueOf(row.getString("role")));
    }

    @Override
    public Employee findByEntraId(String entraId) {
        return jdbcTemplate.query(
                "SELECT * FROM employee WHERE entraId = ?",
                // Funtkioniert ähnlch wie Seledt bei Power Automte.
                this::mapEmployee, entraId).stream().findFirst().orElse(null);
    }

    @Override
    public void save(Employee employee) {
        jdbcTemplate.update(
                "merge into employee (entraId, role) key (entraId) values (?, ?)",
                employee.getEntraId(),
                employee.getRole().name());
    }

}
