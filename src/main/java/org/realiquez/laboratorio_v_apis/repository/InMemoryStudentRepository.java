package org.realiquez.laboratorio_v_apis.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.realiquez.laboratorio_v_apis.entity.Student;
import org.springframework.stereotype.Repository;

@Repository //le indica a spring "esta clase es un bean, podes inyectarla en otros lugares"
public class InMemoryStudentRepository implements StudentRepository {
    // Implementación de los métodos del repositorio en memoria
    private final List<Student> students = new ArrayList<>();
    private Long nextId = 1L;

    // acá va la lógica que se tenia en el constructor del controller
    //por ejemplo, buscarPorId, existeDuplicado.

    //constructor del contoller
    public InMemoryStudentRepository() {
        students.add(new Student(nextId++, "Joshua Isaac", "Realiquez Sosa", "Ingenieria en Sistemas", 21));
        students.add(new Student(nextId++, "Isai", "Subuyu", "Ingenieria en Sistemas", 21));
        students.add(new Student(nextId++, "Yeimi", "Hernandez", "Ingenieria en Sistemas", 20));
        students.add(new Student(nextId++, "Ximena", "Monroy", "Ingenieria en Sistemas", 20));
        students.add(new Student(nextId++, "Rachell", "de Paz", "Ingenieria en Sistemas", 20));
    }

    @Override
    public List<Student> findAll() {
        return students;
    }

    @Override
    public Optional<Student> findById(Long id) {
        return students.stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    @Override
    public Student save(Student student){
        if(student.getId() == null){
            //es un estudiante nuevo -> asignamos el id
            student.setId(nextId++);
            students.add(student);
        }

        //si ya tiene id, significa que es una actualizacion.
        // como en memoria trabajamos con la misma referencia del objeto,
        // no hace falta hacer nada, ya que el objeto ya fue modificado en la lista.
        return student;
    }

    @Override
    public void deleteById(Long id) {
        students.removeIf(s -> s.getId().equals(id));
    }

    @Override
    public boolean existsDuplicado(Student student, Long idExcluir){
        //esto es el antiguo existeDuplicado del controller
        return students.stream()
                .filter(existente -> idExcluir == null || !existente.getId().equals(idExcluir))
                .anyMatch(existente ->
                    existente.getNombre().equalsIgnoreCase(student.getNombre()) &&
                    existente.getApellido().equalsIgnoreCase(student.getApellido()) &&
                    existente.getCarrera().equalsIgnoreCase(student.getCarrera())
                );
    }

}
