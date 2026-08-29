package org.realiquez.laboratorio_v_apis.controller;

import org.realiquez.laboratorio_v_apis.model.Empleado;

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
@RequestMapping("/api/v1/empleados")
public class EmpleadoController {
    private final List<Empleado> empleados = new ArrayList<>();
    private Long siguienteId = 1L;

    // evitar literales duplicados
    private static final String MSG = "mensaje";
    private static final String STATUS = "status";
    private static final String DATO = "dato";
    private static final String DATOS = "datos";
    private static final String TOTAL = "total";

    public EmpleadoController() {
        empleados.add(new Empleado(siguienteId++, "Ana Lopez", "Gerente", 12000.0, "Administracion"));
        empleados.add(new Empleado(siguienteId++, "Carlos Perez", "Desarrollador", 9500.0, "Tecnologia"));
        empleados.add(new Empleado(siguienteId++, "Maria Gomez", "Contadora", 8500.0, "Finanzas"));
        empleados.add(new Empleado(siguienteId++, "Luis Ramirez", "Vendedor", 7000.0, "Ventas"));
        empleados.add(new Empleado(siguienteId++, "Sofia Martinez", "Analista", 9000.0, "Recursos Humanos"));
    }

    private Optional<Empleado> buscarPorId(Long id) {
        return empleados.stream().filter(e -> e.getId().equals(id)).findFirst();
    }

    private boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }

    private boolean invalido(Empleado e) {
        return vacio(e.getNombre()) || vacio(e.getPuesto()) || vacio(e.getDepartamento()) || e.getSalario() == null
                || e.getSalario() <= 0;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> obtenerTodos() {
        return ResponseEntity.ok(Map.of(MSG, "Empleados obtenidos correctamente", STATUS, 200, TOTAL,
                empleados.size(), DATOS, empleados));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtenerPorId(@PathVariable Long id) {
        Optional<Empleado> e = buscarPorId(id);
        if (e.isEmpty())
            return noEncontrado();
        return ResponseEntity.ok(Map.of(MSG, "Empleado encontrado", STATUS, 200, DATO, e.get()));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@RequestBody Empleado e) {
        if (invalido(e))
            return malFormulario();
        e.setId(siguienteId++);
        empleados.add(e);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(MSG, "Empleado creado correctamente", STATUS, 201, DATO, e));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizar(@PathVariable Long id, @RequestBody Empleado cambios) {
        Optional<Empleado> encontrado = buscarPorId(id);
        if (encontrado.isEmpty())
            return noEncontrado();
        if (invalido(cambios))
            return malFormulario();
        Empleado e = encontrado.get();
        e.setNombre(cambios.getNombre());
        e.setPuesto(cambios.getPuesto());
        e.setSalario(cambios.getSalario());
        e.setDepartamento(cambios.getDepartamento());
        return ResponseEntity.ok(Map.of(MSG, "Empleado actualizado correctamente", STATUS, 200, DATO, e));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizarParcial(@PathVariable Long id, @RequestBody Empleado c) {
        Optional<Empleado> encontrado = buscarPorId(id);
        if (encontrado.isEmpty())
            return noEncontrado();
        Empleado e = encontrado.get();
        if (c.getNombre() != null) {
            if (vacio(c.getNombre()))
                return campoInvalido("El nombre no puede estar vacio");
            e.setNombre(c.getNombre());
        }
        if (c.getPuesto() != null) {
            if (vacio(c.getPuesto()))
                return campoInvalido("El puesto no puede estar vacio");
            e.setPuesto(c.getPuesto());
        }
        if (c.getSalario() != null) {
            if (c.getSalario() <= 0)
                return campoInvalido("El salario debe ser mayor a cero");
            e.setSalario(c.getSalario());
        }
        if (c.getDepartamento() != null) {
            if (vacio(c.getDepartamento()))
                return campoInvalido("El departamento no puede estar vacio");
            e.setDepartamento(c.getDepartamento());
        }
        return ResponseEntity.ok(Map.of(MSG, "Empleado actualizado parcialmente", STATUS, 200, DATO, e));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable Long id) {
        Optional<Empleado> e = buscarPorId(id);
        if (e.isEmpty())
            return noEncontrado();
        empleados.remove(e.get());
        return ResponseEntity.ok(Map.of(MSG, "Empleado eliminado correctamente", STATUS, 200, DATO, e.get()));
    }

    private ResponseEntity<Map<String, Object>> noEncontrado() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(MSG, "Empleado no encontrado", STATUS, 404));
    }

    private ResponseEntity<Map<String, Object>> malFormulario() {
        return ResponseEntity.badRequest().body(Map.of(MSG, "Formulario mal ingresado", STATUS, 400));
    }

    private ResponseEntity<Map<String, Object>> campoInvalido(String mensaje) {
        return ResponseEntity.badRequest().body(Map.of(MSG, mensaje, STATUS, 400));
    }
}
