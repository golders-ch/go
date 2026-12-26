package ch.golders.backend.infrastructure;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import ch.golders.backend.domain.Employee;
import ch.golders.backend.domain.Role;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JdbcEmployeeRepositoryTest {

    private JdbcTemplate jdbcTemplate;
    private JdbcEmployeeRepository repository;

    @BeforeEach
    void setUp() {
        var dataSource = new DriverManagerDataSource(
                "jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1", "sa", "");
        new ResourceDatabasePopulator(new ClassPathResource("schema.sql")).execute(dataSource);
        jdbcTemplate = new JdbcTemplate(dataSource);
        repository = new JdbcEmployeeRepository(jdbcTemplate);
    }

    @AfterEach
    void tearDown() {
        jdbcTemplate.execute("SHUTDOWN");
    }

    @Test
    void testSaveAndFindEmployee() {
        var employee = new Employee("123456", Role.EMPLOYEE);

        repository.save(employee);
        var foundEmployee = repository.findByEntraId("123456");

        assertNotNull(foundEmployee);
        assertEquals("123456", foundEmployee.getEntraId());
        assertEquals(Role.EMPLOYEE, foundEmployee.getRole());
    }

}