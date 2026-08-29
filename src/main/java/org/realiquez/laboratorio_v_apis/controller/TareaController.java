package org.realiquez.laboratorio_v_apis.controller;

import org.realiquez.laboratorio_v_apis.model.Tarea;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/tareas")
public class TareaController {
    private final List<Tarea> tareas = new ArrayList<>();
    private Long siguienteId = 1L;

    // evitar literales duplicados
    private static final String MSG = "mensaje";
    private static final String STATUS = "status";
    private static final String DATO = "dato";
    private static final String DATOS = "datos";
    private static final String TOTAL = "total";

    public TareaController() {
        tareas.add(new Tarea(siguienteId++, "Preparar informe", "Entregar informe mensual", "ALTA", false));
        tareas.add(new Tarea(siguienteId++, "Revisar correos", "Responder mensajes pendientes", "MEDIA", true));
        tareas.add(new Tarea(siguienteId++, "Actualizar sistema", "Instalar actualizaciones", "ALTA", false));
        tareas.add(new Tarea(siguienteId++, "Reunion de equipo", "Planificar la semana", "MEDIA", false));
        tareas.add(new Tarea(siguienteId++, "Respaldar archivos", "Crear copia de seguridad", "BAJA", true));
    }

    private Optional<Tarea> buscar(Long id) {
        return tareas.stream().filter(t -> t.getId().equals(id)).findFirst();
    }

    private boolean vacio(String v) {
        return v == null || v.isBlank();
    }

    private boolean invalida(Tarea t) {
        return vacio(t.getTitulo()) || vacio(t.getDescripcion()) || vacio(t.getPrioridad())
                || t.getCompletada() == null;
    }

    private ResponseEntity<Map<String, Object>> noEncontrada() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(MSG, "Tarea no encontrada", STATUS, 404));
    }

    private ResponseEntity<Map<String, Object>> malo(String m) {
        return ResponseEntity.badRequest().body(Map.of(MSG, m, STATUS, 400));
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> obtenerTodos() {
        return ResponseEntity.ok(Map.of(MSG, "Tareas obtenidas correctamente", STATUS, 200, TOTAL,
                tareas.size(), DATOS, tareas));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtenerPorId(@PathVariable Long id) {
        Optional<Tarea> t = buscar(id);
        if (t.isEmpty())
            return noEncontrada();
        return ResponseEntity.ok(Map.of(MSG, "Tarea encontrada", STATUS, 200, DATO, t.get()));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@RequestBody Tarea t) {
        if (invalida(t))
            return malo("Formulario mal ingresado");
        t.setId(siguienteId++);
        tareas.add(t);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(MSG, "Tarea creada correctamente", STATUS, 201, DATO, t));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizar(@PathVariable Long id, @RequestBody Tarea cambios) {
        Optional<Tarea> encontrado = buscar(id);
        if (encontrado.isEmpty())
            return noEncontrada();
        if (invalida(cambios))
            return malo("Formulario mal ingresado");
        Tarea t = encontrado.get();
        t.setTitulo(cambios.getTitulo());
        t.setDescripcion(cambios.getDescripcion());
        t.setPrioridad(cambios.getPrioridad());
        t.setCompletada(cambios.getCompletada());
        return ResponseEntity.ok(Map.of(MSG, "Tarea actualizada correctamente", STATUS, 200, DATO, t));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizarParcial(@PathVariable Long id, @RequestBody Tarea cambios) {
        Optional<Tarea> encontrado = buscar(id);
        if (encontrado.isEmpty())
            return noEncontrada();
        Tarea t = encontrado.get();
        if (cambios.getTitulo() != null) {
            if (vacio(cambios.getTitulo()))
                return malo("El titulo no puede estar vacio");
            t.setTitulo(cambios.getTitulo());
        }
        if (cambios.getDescripcion() != null) {
            if (vacio(cambios.getDescripcion()))
                return malo("La descripcion no puede estar vacia");
            t.setDescripcion(cambios.getDescripcion());
        }
        if (cambios.getPrioridad() != null) {
            if (vacio(cambios.getPrioridad()))
                return malo("La prioridad no puede estar vacia");
            t.setPrioridad(cambios.getPrioridad());
        }
        if (cambios.getCompletada() != null)
            t.setCompletada(cambios.getCompletada());
        return ResponseEntity.ok(Map.of(MSG, "Tarea actualizada parcialmente", STATUS, 200, DATO, t));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable Long id) {
        Optional<Tarea> t = buscar(id);
        if (t.isEmpty())
            return noEncontrada();
        tareas.remove(t.get());
        return ResponseEntity.ok(Map.of(MSG, "Tarea eliminada correctamente", STATUS, 200, DATO, t.get()));
    }
}
