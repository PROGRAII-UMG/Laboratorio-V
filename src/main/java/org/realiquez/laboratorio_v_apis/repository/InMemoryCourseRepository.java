package org.realiquez.laboratorio_v_apis.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.realiquez.laboratorio_v_apis.entity.Course;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryCourseRepository implements CourseRepository {
    // Implementación de los métodos de la interfaz CourseRepository
    List<Course> courses = new ArrayList<>();
    private Long nextId = 1L;

    public InMemoryCourseRepository() {
        // Inicializar con algunos cursos de ejemplo
        courses.add(new Course(nextId++, "Matemáticas", 30));
        courses.add(new Course(nextId++, "Física", 25));
        courses.add(new Course(nextId++, "Química", 20));
    }

    @Override
    public List<Course> findAll() {
        return courses;
    }

    @Override
    public Optional<Course> findById(Long id){
        return courses.stream().filter(c -> c.getId().equals(id)).findFirst();
    }

    @Override
    public Course save(Course course){
        if(course.getId() == null){
            course.setId(nextId++);
            courses.add(course);
        } 
        
        //actualizar: buscamos el existente y le copiamos los campos nuevos
        Optional<Course> existing = findById(course.getId());
        if(existing.isPresent()){
            Course c = existing.get();
            c.setNombre(course.getNombre());
            c.setCupos(course.getCupos());
            return c;
        }


        return course; // por si el id no existe (edge case, lo maneja el Service)
    }

    @Override
    public void deleteById(Long id){
        courses.removeIf(c -> c.getId().equals(id));
    }
}
