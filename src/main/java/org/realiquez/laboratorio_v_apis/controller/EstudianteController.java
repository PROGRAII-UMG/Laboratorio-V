package org.realiquez.laboratorio_v_apis.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.catalina.connector.Response;
//importar el modelo estudiante
import org.realiquez.laboratorio_v_apis.model.Estudiante;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
@RequestMapping("/api/v1/estudiante")
public class EstudianteController {
    private final List<Estudiante> estudiantes = new ArrayList<>();
    private Long siguienteId = 1L;

    // evitar literales duplicados
    private static final String MSG = "mensaje";
    private static final String STATUS = "status";
    private static final String DATO = "dato";
    private static final String DATOS = "datos";
    private static final String TOTAL = "total";

    private static final int EDAD_MINIMA = 5;

    // ===== CREATE =====
    public EstudianteController() {
        estudiantes.add(new Estudiante(siguienteId++, "Joshua Isaac", "Realiquez Sosa", "Ingenieria en Sistemas", 21));
        estudiantes.add(new Estudiante(siguienteId++, "Isai", "Subuyu", "Ingenieria en Sistemas", 21));
        estudiantes.add(new Estudiante(siguienteId++, "Yeimi", "Hernandez", "Ingenieria en Sistemas", 20));
        estudiantes.add(new Estudiante(siguienteId++, "Ximena", "Monroy", "Ingenieria en Sistemas", 20));
        estudiantes.add(new Estudiante(siguienteId++, "Rachell", "de Paz", "Ingenieria en Sistemas", 20));
    }

    // helpers reutilizables
    private Optional<Estudiante> buscarPorId(Long id) {
        return estudiantes.stream().filter(e -> e.getId().equals(id)).findFirst();
    }

    private boolean existeId(Long id) {
        return estudiantes.stream().anyMatch(e -> e.getId().equals(id));
    }

    private boolean datosInvalidos(Estudiante e) {
        return e.getNombre() == null || e.getNombre().isBlank() ||
                e.getApellido() == null || e.getApellido().isBlank() ||
                e.getCarrera() == null || e.getCarrera().isBlank() ||
                e.getEdad() == null || e.getEdad() <= EDAD_MINIMA;
    }

    // idExcluir sirve para el PUT, evita que el estudiante choque consigo mismo
    // en el POST se pasa null porque todavia no tiene ID asignado
    private boolean existeDuplicado(Estudiante e, Long idExcluir) {
        return estudiantes.stream().filter(
                existente -> idExcluir == null || !existente.getId().equals(idExcluir)).anyMatch(
                        existente -> existente.getNombre().equalsIgnoreCase(e.getNombre()) &&
                                existente.getApellido().equalsIgnoreCase(e.getApellido()) &&
                                existente.getCarrera().equalsIgnoreCase(e.getCarrera()));
    }

    // fin helpers

    // ===== READ =====
    @GetMapping
    public ResponseEntity<Map<String, Object>> obtenerEstudiantes() {
        return ResponseEntity.ok(Map.of(
                MSG, "estudiantes obtenidos correctamente.",
                TOTAL, estudiantes.size(),
                DATOS, estudiantes));

    }

    // ===== READ =====
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtenerEstudiantePorId(@PathVariable Long id) {
        // validar si existe el estudiante
        Optional<Estudiante> estudiante = buscarPorId(id);

        if (estudiante.isPresent()) {
            return ResponseEntity.ok(Map.of(
                    MSG, "Estudiante encontrado.",
                    STATUS, 200,
                    DATO, estudiante));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                MSG, "Estudiante no encontrado",
                STATUS, 404));

    }

    // ===== CREATE =====
    @PostMapping
    public ResponseEntity<Map<String, Object>> crearEstudiante(@RequestBody Estudiante newStudent) {
        // validar datos de entrada
        if(datosInvalidos(newStudent)){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                MSG,"formulario mal ingresado",
                STATUS, 400
            ));
        }

        // validar asignacion/creacion duplicada
        if(existeDuplicado(newStudent, null)){
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                MSG, "Ya existe el alumno asignado y registrado.",
                STATUS, 409
            ));
        }

        newStudent.setId(siguienteId++);
        estudiantes.add(newStudent);

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                MSG, "Alumno registrado correctamente",
                STATUS, 201,
                DATO, newStudent,
                DATOS, estudiantes));

    }

    // ===== UPDATE =====

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizarEstudiante(@PathVariable Long id, @RequestBody Estudiante student) {
        
        Optional<Estudiante> existente = buscarPorId(id);
        
        // validar si existe el estudiante con id para actualizar
        if(existente.isEmpty()){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                MSG, "Estudiante con ID ingresado no existe",
                STATUS, 404
            ));
        }

        // validar data ingresada
        if(datosInvalidos(student)){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                MSG, "Campos vacios o ingresados de manera incorrecta.",
                STATUS, 400
            ));
        }

        //validar si existe duplicado
        if(existeDuplicado(student, id)){
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                MSG, "Ya existe el alumno asignado y registrado.",
                STATUS, 409
            ));
        }

        Estudiante est = existente.get();
        est.setNombre(student.getNombre());
        est.setApellido(student.getApellido());
        est.setCarrera(student.getCarrera());
        est.setEdad(student.getEdad());

        return ResponseEntity.ok(Map.of(
                MSG, "Estudiante actualizado correctamente.",
                STATUS, 200,
                DATO, est));

    }

    @PatchMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizarParcial(@PathVariable Long id, @RequestBody Estudiante cambios){
        Optional<Estudiante> existente = buscarPorId(id);

        if(existente.isEmpty()){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                MSG, "Estudiante con ID ingresado no existe",
                STATUS, 404
            ));
        }

        Estudiante est = existente.get();

        if(cambios.getNombre() != null){
            if(cambios.getNombre().isBlank()){
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    MSG, "El campo nombre no puede estar vacio.",
                    STATUS, 400
                ));
            }
            est.setNombre(cambios.getNombre());
        }

        if(cambios.getApellido() != null){
            if(cambios.getApellido().isBlank()){
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    MSG, "El campo apellido no puede estar vacio",
                    STATUS, 400
                ));
            }
            est.setApellido(cambios.getApellido());
        }

        if(cambios.getCarrera() != null){
            if(cambios.getCarrera().isBlank()){
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    MSG, "El campo carrera no puede estar vacio.",
                    STATUS, 400
                ));
            }
            est.setCarrera(cambios.getCarrera());
        }

        if(cambios.getEdad() != null){
            if(cambios.getEdad() <= EDAD_MINIMA){
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    MSG, "La edad debe ser mayor a " + EDAD_MINIMA + ".",
                    STATUS, 400
                ));
            }
            est.setEdad(cambios.getEdad());
        }

        //validar estudiante duplicado
        if(existeDuplicado(est, id)){
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                MSG, "Ya existe alumno asignado y registrado.",
                STATUS, 409
            ));
        }

        return ResponseEntity.ok(Map.of(
            MSG, "Estudiante actualizado parcialmente.",
            STATUS, 200,
            DATO, est
        ));
    }

    // ===== DELETE =====
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminarEstudiante(@PathVariable Long id){
        Optional<Estudiante> existente = buscarPorId(id);

        if(existente.isEmpty()){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                MSG, "Estudiante con ID ingresado no existe",
                STATUS, 404
            ));
        }

        estudiantes.remove(existente.get());
        return ResponseEntity.ok(Map.of(
            MSG, "Estudiante eliminado correctamente",
            STATUS, 200,
            DATO, existente.get()
        ));
    }

}
