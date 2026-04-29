package com.example.studentmanagement.repository;

import com.example.studentmanagement.model.Student;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class StudentRepositoryImpl implements StudentRepository {

    private static final String SQL_INSERT =
            "INSERT INTO students (name, email, course) VALUES (?, ?, ?)";

    private static final String SQL_SELECT_ALL =
            "SELECT id, name, email, course FROM students ORDER BY id";

    private static final String SQL_SELECT_BY_ID =
            "SELECT id, name, email, course FROM students WHERE id = ?";

    private static final String SQL_UPDATE =
            "UPDATE students SET name = ?, email = ?, course = ? WHERE id = ?";

    private static final String SQL_DELETE =
            "DELETE FROM students WHERE id = ?";

    private final JdbcTemplate jdbcTemplate;

    public StudentRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<Student> STUDENT_ROW_MAPPER =
            (rs, rowNum) -> new Student(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("course")
            );

    @Override
    public Student save(Student student) {
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    SQL_INSERT, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, student.getName());
            ps.setString(2, student.getEmail());
            ps.setString(3, student.getCourse());
            return ps;
        }, keyHolder);

        Number generatedId = keyHolder.getKey();
        if (generatedId != null) {
            student.setId(generatedId.intValue());
        }
        return student;
    }

    @Override
    public List<Student> findAll() {
        return jdbcTemplate.query(SQL_SELECT_ALL, STUDENT_ROW_MAPPER);
    }

    @Override
    public Optional<Student> findById(Integer id) {
        List<Student> results = jdbcTemplate.query(
                SQL_SELECT_BY_ID, STUDENT_ROW_MAPPER, id);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @Override
    public Student update(Integer id, Student student) {
        jdbcTemplate.update(SQL_UPDATE,
                student.getName(),
                student.getEmail(),
                student.getCourse(),
                id);
        student.setId(id);
        return student;
    }

    @Override
    public boolean deleteById(Integer id) {
        int rowsAffected = jdbcTemplate.update(SQL_DELETE, id);
        return rowsAffected > 0;
    }
}