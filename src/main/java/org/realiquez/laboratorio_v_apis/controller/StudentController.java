package org.realiquez.laboratorio_v_apis.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.realiquez.laboratorio_v_apis.entity.Student;
import org.realiquez.laboratorio_v_apis.service.StudentService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/v1/students")
public class StudentController {

    private final StudentService studentService;

    //inyeccion del Service, no del Repository. 
    // El Service se encarga de la logica de negocio, y el Repository solo de la persistencia.
    public StudentController(StudentService studentService){
        this.studentService = studentService;
    }

    @GetMapping()
    public ResponseEntity<List<Student>> getAll(){
        return ResponseEntity.ok(studentService.obtenerTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(@PathVariable Long id){
        Optional<Student> estudiante = studentService.obtenerPorId(id);
        if(estudiante.isPresent()){
            return ResponseEntity.ok(estudiante.get()); 
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
            Map.of(
                "MENSAJE", "Estudiante no encontrado",
                "STATUS", 404
            )
        );
    }

    @PostMapping
    public ResponseEntity<Student> crear(@RequestBody Student nuevo){
        //no hay try-catch aca
        // si studentService.crear() lanza una excepcion, ni siquiera llega a este punto:
        // spring intercepta la excepcion ANTES y salta directo a un @ExceptionHandler
        Student creado = studentService.crear(nuevo);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Student> actualizar(@PathVariable Long id, @RequestBody Student cambios){
        Student actualizado = studentService.actualizar(id, cambios);
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id){
        studentService.eliminar(id);
        return ResponseEntity.noContent().build();//204, estandar para DELETE
    }
    
    /**
     * ====== EXCEPTIONHANDLERS ======
     */

    //cuando CUALQUIER metodo de este controller deje escapar un IllegarArgumentException,
    // Spring intercepta el flujo normal y ejecuta este metodo en su lugar.
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> manejarDatoInvalido(IllegalArgumentException ex){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
            Map.of(
                "MENSAJE", ex.getMessage(), //mensaje que le escribimos en el "throw" del service
                "STATUS", 400
            )
        );
    }

    //lo mismo pero para el caso de "duplicado" -> 409 Conflict
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> manejarDuplicado(IllegalStateException ex){
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
            Map.of(
                "MENSAJE", ex.getMessage(), //mensaje que le escribimos en el "throw" del service
                "STATUS", 409
            )
        );
    }
}
