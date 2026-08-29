package org.realiquez.laboratorio_v_apis.controller;

import org.realiquez.laboratorio_v_apis.model.Curso;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/cursos")
public class CursoController {
    private final List<Curso> cursos = new ArrayList<>();
    private Long siguienteId = 1L;

    private static final String MSG = "mensaje";
    private static final String STATUS = "status";
    private static final String DATO = "dato";
    private static final String DATOS = "datos";
    private static final String TOTAL = "total";

    public CursoController() {
        cursos.add(new Curso(siguienteId++, "Programacion I", "Fundamentos de Java", 5, "Presencial"));
        cursos.add(new Curso(siguienteId++, "Base de Datos", "Diseno y consultas SQL", 4, "Virtual"));
        cursos.add(new Curso(siguienteId++, "Redes", "Comunicacion de datos", 4, "Hibrida"));
        cursos.add(new Curso(siguienteId++, "Matematica", "Calculo basico", 5, "Presencial"));
        cursos.add(new Curso(siguienteId++, "Ingles Tecnico", "Ingles para tecnologia", 3, "Virtual"));
    }

    private Optional<Curso> buscar(Long id) {
        return cursos.stream().filter(c -> c.getId().equals(id)).findFirst();
    }

    private boolean vacio(String v) {
        return v == null || v.isBlank();
    }

    private boolean invalido(Curso c) {
        return vacio(c.getNombre()) || vacio(c.getDescripcion()) || vacio(c.getModalidad()) || c.getCreditos() == null
                || c.getCreditos() <= 0;
    }

    private ResponseEntity<Map<String, Object>> noEncontrado() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(MSG, "Curso no encontrado", STATUS, 404));
    }

    private ResponseEntity<Map<String, Object>> malo(String m) {
        return ResponseEntity.badRequest().body(Map.of(MSG, m, STATUS, 400));
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> obtenerTodos() {
        return ResponseEntity.ok(Map.of(MSG, "Cursos obtenidos correctamente", STATUS, 200, TOTAL,
                cursos.size(), DATOS, cursos));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtenerPorId(@PathVariable Long id) {
        Optional<Curso> c = buscar(id);
        if (c.isEmpty())
            return noEncontrado();
        return ResponseEntity.ok(Map.of(MSG, "Curso encontrado", STATUS, 200, DATO, c.get()));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@RequestBody Curso c) {
        if (invalido(c))
            return malo("Formulario mal ingresado");
        c.setId(siguienteId++);
        cursos.add(c);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(MSG, "Curso creado correctamente", STATUS, 201, DATO, c));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizar(@PathVariable Long id, @RequestBody Curso cambios) {
        Optional<Curso> encontrado = buscar(id);
        if (encontrado.isEmpty())
            return noEncontrado();
        if (invalido(cambios))
            return malo("Formulario mal ingresado");
        Curso c = encontrado.get();
        c.setNombre(cambios.getNombre());
        c.setDescripcion(cambios.getDescripcion());
        c.setCreditos(cambios.getCreditos());
        c.setModalidad(cambios.getModalidad());
        return ResponseEntity.ok(Map.of(MSG, "Curso actualizado correctamente", STATUS, 200, DATO, c));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizarParcial(@PathVariable Long id, @RequestBody Curso cambios) {
        Optional<Curso> encontrado = buscar(id);
        if (encontrado.isEmpty())
            return noEncontrado();
        Curso c = encontrado.get();
        if (cambios.getNombre() != null) {
            if (vacio(cambios.getNombre()))
                return malo("El nombre no puede estar vacio");
            c.setNombre(cambios.getNombre());
        }
        if (cambios.getDescripcion() != null) {
            if (vacio(cambios.getDescripcion()))
                return malo("La descripcion no puede estar vacia");
            c.setDescripcion(cambios.getDescripcion());
        }
        if (cambios.getCreditos() != null) {
            if (cambios.getCreditos() <= 0)
                return malo("Los creditos deben ser mayores a cero");
            c.setCreditos(cambios.getCreditos());
        }
        if (cambios.getModalidad() != null) {
            if (vacio(cambios.getModalidad()))
                return malo("La modalidad no puede estar vacia");
            c.setModalidad(cambios.getModalidad());
        }
        return ResponseEntity.ok(Map.of(MSG, "Curso actualizado parcialmente", STATUS, 200, DATO, c));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable Long id) {
        Optional<Curso> c = buscar(id);
        if (c.isEmpty())
            return noEncontrado();
        cursos.remove(c.get());
        return ResponseEntity.ok(Map.of(MSG, "Curso eliminado correctamente", STATUS, 200, DATO, c.get()));
    }
}
