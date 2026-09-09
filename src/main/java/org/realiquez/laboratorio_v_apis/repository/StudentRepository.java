package org.realiquez.laboratorio_v_apis.repository;
/**
 * Se encarga solo de guardar/buscar datos. 
 * sin base de datos todavía
 * EstudianteRepository
 */

import org.realiquez.laboratorio_v_apis.entity.Student;
import java.util.List;
import java.util.Optional;

public interface StudentRepository {
    List<Student> findAll();
    Optional<Student> findById(Long id);
    Student save(Student student);
    void deleteById(Long id);
    boolean existsDuplicado(Student student, Long idExcluir);
}
