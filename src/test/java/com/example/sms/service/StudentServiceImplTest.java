package com.example.sms.service;

import com.example.sms.domain.StudentStatus;
import com.example.sms.dto.StudentCreateDTO;
import com.example.sms.dto.StudentUpdateDTO;
import com.example.sms.exception.ConflictException;
import com.example.sms.repo.InMemoryStorageStrategy;
import com.example.sms.repo.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StudentServiceImplTest {

    private StudentService service;

    @BeforeEach
    void setUp() {
        StudentRepository repository = new StudentRepository(new InMemoryStorageStrategy());
        service = new StudentServiceImpl(repository);
    }

    @Test
    void shouldCreateStudent() {
        var dto = createDto("22CS1001", "Alice Cooper", "alice@example.com");
        var created = service.create(dto);
        assertEquals("22CS1001", created.getRollNumber());
        assertEquals("Alice Cooper", created.getFullName());
    }

    @Test
    void shouldNotAllowDuplicateRoll() {
        var dto = createDto("22CS1001", "Alice Cooper", "alice@example.com");
        service.create(dto);
        var duplicate = createDto("22CS1001", "Bob", "bob@example.com");
        assertThrows(ConflictException.class, () -> service.create(duplicate));
    }

    @Test
    void shouldUpdateStudentStatus() {
        var dto = createDto("22CS1001", "Alice Cooper", "alice@example.com");
        var created = service.create(dto);
        StudentUpdateDTO update = new StudentUpdateDTO();
        update.setStatus(StudentStatus.GRADUATED);
        var updated = service.update(created.getId(), update);
        assertEquals(StudentStatus.GRADUATED, updated.getStatus());
    }

    private StudentCreateDTO createDto(String roll, String name, String email) {
        StudentCreateDTO dto = new StudentCreateDTO();
        dto.setRollNumber(roll);
        dto.setFullName(name);
        dto.setEmail(email);
        dto.setDateOfBirth(LocalDate.now().minusYears(18));
        dto.setStatus(StudentStatus.ENROLLED);
        return dto;
    }
}
