package org.realiquez.laboratorio_v_apis.repository;

import java.util.List;
import java.util.Optional;

import org.realiquez.laboratorio_v_apis.entity.Course;

public interface CourseRepository {
    List<Course> findAll();
    Optional<Course> findById(Long id);
    Course save(Course course);
    void deleteById(Long id);
}
