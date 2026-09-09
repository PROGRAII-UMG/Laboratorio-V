package org.realiquez.laboratorio_v_apis.service;

import java.util.List;
import java.util.Optional;

import org.realiquez.laboratorio_v_apis.entity.Course;
import org.realiquez.laboratorio_v_apis.entity.Student;
import org.realiquez.laboratorio_v_apis.repository.CourseRepository;
import org.realiquez.laboratorio_v_apis.repository.StudentRepository;
import org.springframework.stereotype.Service;

@Service
public class StudentService {
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    //aca esta la inyeccion de dos dependencias en un mismo constructor
    //spring ve este constructor, y automaticamente busca un bean
    //que implemente StudentRepository y otro que implemente CourseRepository
    // y te los pasa ya instanciados. No hay que hacer "new" de nada aca.

    public StudentService(StudentRepository studentRepository, CourseRepository courseRepository){
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    private static final int EDAD_MINIMA = 5;

    public List<Student> obtenerTodos(){
        return studentRepository.findAll();
    }

    public Optional<Student> obtenerPorId(Long id){
        return studentRepository.findById(id);
    }

    public Student crear(Student nuevo){
        //1. TODO:  validar datos basicos (nombre, apellido, edad)
        // si algo esta mal, lanzar: throw new IllegalArgumentException("mensaje de error");
        if(
            nuevo.getNombre() == null || nuevo.getNombre().isBlank() ||
            nuevo.getApellido() == null || nuevo.getApellido().isBlank() ||
            nuevo.getCarrera() == null || nuevo.getCarrera().isBlank() ||
            nuevo.getEdad() == null || nuevo.getEdad() < EDAD_MINIMA
        ){
            throw new IllegalArgumentException("Formulario mal ingresado");
        }

        //2. TODO: si nuevo.getCourseId() != null, verificar que el curso exista:
        // Optional<Course> curso = courseRepository.findById(nuevo.getCourseId());
        // si curso.isEmpty(), lanzar: throw new IllegalArgumentException("El curso con id " + nuevo.getCourseId() + " no existe");
        if(nuevo.getCourseId() != null){
            Optional<Course> curso = courseRepository.findById(nuevo.getCourseId());
            if(curso.isEmpty()){
                throw new IllegalArgumentException("El curso indicado no existe");
            }
        }

        //3. TODO: validar duplicado con studentRepository.existsDuplicado(nuevo, null)
        // si existe, lanzar: throw new IllegalArgumentException("Ya existe un estudiante con el mismo nombre y apellido");
        if(studentRepository.existsDuplicado(nuevo, null)){
            throw new IllegalStateException("Ya existe el alumno asignado y registrado");
        }

        //4. TODO: devoler studentRepository.save(nuevo)
        return studentRepository.save(nuevo);
    }

    public Student actualizar(Long id, Student cambios){
        //1. verificar que el estudiante existe
        Optional<Student> existenteStudent = studentRepository.findById(id);
        if(existenteStudent.isEmpty()){
            throw new IllegalArgumentException("Estudiante con id " + id + " no existe");
        }

        //2. validar los datos nuevos que vienen en "cambios"
        if(
            cambios.getNombre() == null || cambios.getNombre().isBlank() ||
            cambios.getApellido() == null || cambios.getApellido().isBlank() ||
            cambios.getCarrera() == null || cambios.getCarrera().isBlank() ||
            cambios.getEdad() == null || cambios.getEdad() < EDAD_MINIMA
        ){
            throw new IllegalArgumentException("Campos vacios o ingresados de manera incorrecta");
        }

        //3. si viene un curso nuevo, validar que exista
        if(cambios.getCourseId() != null){
            Optional<Course> curso = courseRepository.findById(cambios.getCourseId());
            if(curso.isEmpty()){
                throw new IllegalArgumentException("El curso indicado no existe");
            }
        }

        //4. validar duplicado, EXCLUYENDO al propio estudiante que se esta editando
        if(studentRepository.existsDuplicado(cambios, id)){
            throw new IllegalStateException("Ya existe el alumno asignado y registrado");
        }

        //5. mutar el objeto existente con los nuevos valores (no crear uno nuevo)
        Student std = existenteStudent.get();
        std.setNombre(cambios.getNombre());
        std.setApellido(cambios.getApellido());
        std.setCarrera(cambios.getCarrera());
        std.setEdad(cambios.getEdad());
        std.setCourseId(cambios.getCourseId());

        //6. guardar (en este caso, como "std" ya tiene id, el repo solo lo retorna)
        return studentRepository.save(std);
    }

    public void eliminar(Long id){
        // TODO: si no existe, lanzar excepcion
        Optional<Student> estudiante = studentRepository.findById(id);
        if(estudiante.isEmpty()){
            throw new IllegalArgumentException("No existe un estudiante con id " + id);
        }
        // si existe, studentRepository.deleteById(id)
        studentRepository.deleteById(id);
    }
}
