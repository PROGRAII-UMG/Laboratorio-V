package org.realiquez.laboratorio_v_apis.controller;

import org.realiquez.laboratorio_v_apis.model.Cliente;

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
@RequestMapping("/api/v1/clientes")
public class ClienteController {
    private final List<Cliente> clientes = new ArrayList<>();
    private Long siguienteId = 1L;

    // evitar literales duplicados
    private static final String MSG = "mensaje";
    private static final String STATUS = "status";
    private static final String DATO = "dato";
    private static final String DATOS = "datos";
    private static final String TOTAL = "total";

    public ClienteController() {
        clientes.add(new Cliente(siguienteId++, "Juan", "Perez", "juan.perez@correo.com", "5555-0101"));
        clientes.add(new Cliente(siguienteId++, "Laura", "Lopez", "laura.lopez@correo.com", "5555-0102"));
        clientes.add(new Cliente(siguienteId++, "Diego", "Martinez", "diego.martinez@correo.com", "5555-0103"));
        clientes.add(new Cliente(siguienteId++, "Elena", "Garcia", "elena.garcia@correo.com", "5555-0104"));
        clientes.add(new Cliente(siguienteId++, "Pedro", "Hernandez", "pedro.hernandez@correo.com", "5555-0105"));
    }

    private Optional<Cliente> buscar(Long id) {
        return clientes.stream().filter(c -> c.getId().equals(id)).findFirst();
    }

    private boolean vacio(String v) {
        return v == null || v.isBlank();
    }

    private boolean invalido(Cliente c) {
        return vacio(c.getNombre()) || vacio(c.getApellido()) || vacio(c.getCorreo()) || !c.getCorreo().contains("@")
                || vacio(c.getTelefono());
    }

    private ResponseEntity<Map<String, Object>> noEncontrado() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(MSG, "Cliente no encontrado", STATUS, 404));
    }

    private ResponseEntity<Map<String, Object>> malo(String m) {
        return ResponseEntity.badRequest().body(Map.of(MSG, m, STATUS, 400));
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> obtenerTodos() {
        return ResponseEntity.ok(Map.of(MSG, "Clientes obtenidos correctamente", STATUS, 200, TOTAL,
                clientes.size(), DATOS, clientes));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtenerPorId(@PathVariable Long id) {
        Optional<Cliente> c = buscar(id);
        if (c.isEmpty())
            return noEncontrado();
        return ResponseEntity.ok(Map.of(MSG, "Cliente encontrado", STATUS, 200, DATO, c.get()));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@RequestBody Cliente c) {
        if (invalido(c))
            return malo("Formulario mal ingresado");
        c.setId(siguienteId++);
        clientes.add(c);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(MSG, "Cliente creado correctamente", STATUS, 201, DATO, c));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizar(@PathVariable Long id, @RequestBody Cliente cambios) {
        Optional<Cliente> encontrado = buscar(id);
        if (encontrado.isEmpty())
            return noEncontrado();
        if (invalido(cambios))
            return malo("Formulario mal ingresado");
        Cliente c = encontrado.get();
        c.setNombre(cambios.getNombre());
        c.setApellido(cambios.getApellido());
        c.setCorreo(cambios.getCorreo());
        c.setTelefono(cambios.getTelefono());
        return ResponseEntity.ok(Map.of(MSG, "Cliente actualizado correctamente", STATUS, 200, DATO, c));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizarParcial(@PathVariable Long id, @RequestBody Cliente cambios) {
        Optional<Cliente> encontrado = buscar(id);
        if (encontrado.isEmpty())
            return noEncontrado();
        Cliente c = encontrado.get();
        if (cambios.getNombre() != null) {
            if (vacio(cambios.getNombre()))
                return malo("El nombre no puede estar vacio");
            c.setNombre(cambios.getNombre());
        }
        if (cambios.getApellido() != null) {
            if (vacio(cambios.getApellido()))
                return malo("El apellido no puede estar vacio");
            c.setApellido(cambios.getApellido());
        }
        if (cambios.getCorreo() != null) {
            if (vacio(cambios.getCorreo()) || !cambios.getCorreo().contains("@"))
                return malo("El correo no es valido");
            c.setCorreo(cambios.getCorreo());
        }
        if (cambios.getTelefono() != null) {
            if (vacio(cambios.getTelefono()))
                return malo("El telefono no puede estar vacio");
            c.setTelefono(cambios.getTelefono());
        }
        return ResponseEntity.ok(Map.of(MSG, "Cliente actualizado parcialmente", STATUS, 200, DATO, c));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable Long id) {
        Optional<Cliente> c = buscar(id);
        if (c.isEmpty())
            return noEncontrado();
        clientes.remove(c.get());
        return ResponseEntity.ok(Map.of(MSG, "Cliente eliminado correctamente", STATUS, 200, DATO, c.get()));
    }
}
