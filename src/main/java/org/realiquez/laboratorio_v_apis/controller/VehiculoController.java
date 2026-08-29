package org.realiquez.laboratorio_v_apis.controller;

import org.realiquez.laboratorio_v_apis.model.Vehiculo;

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
@RequestMapping("/api/v1/vehiculos")
public class VehiculoController {
    private final List<Vehiculo> vehiculos = new ArrayList<>();
    private Long siguienteId = 1L;

    // evitar literales duplicados
    private static final String MSG = "mensaje";
    private static final String STATUS = "status";
    private static final String DATO = "dato";
    private static final String DATOS = "datos";
    private static final String TOTAL = "total";

    public VehiculoController() {
        vehiculos.add(new Vehiculo(siguienteId++, "Toyota", "Corolla", 2022, 185000.0));
        vehiculos.add(new Vehiculo(siguienteId++, "Honda", "Civic", 2021, 175000.0));
        vehiculos.add(new Vehiculo(siguienteId++, "Mazda", "CX-5", 2023, 250000.0));
        vehiculos.add(new Vehiculo(siguienteId++, "Ford", "Ranger", 2020, 220000.0));
        vehiculos.add(new Vehiculo(siguienteId++, "Hyundai", "Tucson", 2024, 280000.0));
    }

    private Optional<Vehiculo> buscar(Long id) {
        return vehiculos.stream().filter(v -> v.getId().equals(id)).findFirst();
    }

    private boolean vacio(String v) {
        return v == null || v.isBlank();
    }

    private boolean invalido(Vehiculo v) {
        return vacio(v.getMarca()) || vacio(v.getModelo()) || v.getAnio() == null || v.getAnio() < 1886
                || v.getPrecio() == null || v.getPrecio() <= 0;
    }

    private ResponseEntity<Map<String, Object>> noEncontrado() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(MSG, "Vehiculo no encontrado", STATUS, 404));
    }

    private ResponseEntity<Map<String, Object>> malo(String m) {
        return ResponseEntity.badRequest().body(Map.of(MSG, m, STATUS, 400));
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> obtenerTodos() {
        return ResponseEntity.ok(Map.of(MSG, "Vehiculos obtenidos correctamente", STATUS, 200, TOTAL,
                vehiculos.size(), DATOS, vehiculos));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtenerPorId(@PathVariable Long id) {
        Optional<Vehiculo> v = buscar(id);
        if (v.isEmpty())
            return noEncontrado();
        return ResponseEntity.ok(Map.of(MSG, "Vehiculo encontrado", STATUS, 200, DATO, v.get()));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@RequestBody Vehiculo v) {
        if (invalido(v))
            return malo("Formulario mal ingresado");
        v.setId(siguienteId++);
        vehiculos.add(v);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(MSG, "Vehiculo creado correctamente", STATUS, 201, DATO, v));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizar(@PathVariable Long id, @RequestBody Vehiculo cambios) {
        Optional<Vehiculo> encontrado = buscar(id);
        if (encontrado.isEmpty())
            return noEncontrado();
        if (invalido(cambios))
            return malo("Formulario mal ingresado");
        Vehiculo v = encontrado.get();
        v.setMarca(cambios.getMarca());
        v.setModelo(cambios.getModelo());
        v.setAnio(cambios.getAnio());
        v.setPrecio(cambios.getPrecio());
        return ResponseEntity.ok(Map.of(MSG, "Vehiculo actualizado correctamente", STATUS, 200, DATO, v));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizarParcial(@PathVariable Long id, @RequestBody Vehiculo cambios) {
        Optional<Vehiculo> encontrado = buscar(id);
        if (encontrado.isEmpty())
            return noEncontrado();
        Vehiculo v = encontrado.get();
        if (cambios.getMarca() != null) {
            if (vacio(cambios.getMarca()))
                return malo("La marca no puede estar vacia");
            v.setMarca(cambios.getMarca());
        }
        if (cambios.getModelo() != null) {
            if (vacio(cambios.getModelo()))
                return malo("El modelo no puede estar vacio");
            v.setModelo(cambios.getModelo());
        }
        if (cambios.getAnio() != null) {
            if (cambios.getAnio() < 1886)
                return malo("El anio debe ser valido");
            v.setAnio(cambios.getAnio());
        }
        if (cambios.getPrecio() != null) {
            if (cambios.getPrecio() <= 0)
                return malo("El precio debe ser mayor a cero");
            v.setPrecio(cambios.getPrecio());
        }
        return ResponseEntity.ok(Map.of(MSG, "Vehiculo actualizado parcialmente", STATUS, 200, DATO, v));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable Long id) {
        Optional<Vehiculo> v = buscar(id);
        if (v.isEmpty())
            return noEncontrado();
        vehiculos.remove(v.get());
        return ResponseEntity.ok(Map.of(MSG, "Vehiculo eliminado correctamente", STATUS, 200, DATO, v.get()));
    }
}
