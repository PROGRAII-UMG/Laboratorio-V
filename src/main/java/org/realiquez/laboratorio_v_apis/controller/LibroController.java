package org.realiquez.laboratorio_v_apis.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.realiquez.laboratorio_v_apis.model.Libro;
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
@RequestMapping("/api/v1/libros")
public class LibroController {
    private final List<Libro> libros = new ArrayList<>();
    private Long siguienteId = 1L;

    // evitar literales duplicados
    private static final String MSG = "mensaje";
    private static final String STATUS = "status";
    private static final String DATO = "dato";
    private static final String DATOS = "datos";
    private static final String TOTAL = "total";

    public LibroController() {
        libros.add(
                new Libro(siguienteId++, "Cien anos de soledad", "Gabriel Garcia Marquez", "Realismo magico", 120.0));
        libros.add(new Libro(siguienteId++, "1984", "George Orwell", "Distopia", 95.0));
        libros.add(new Libro(siguienteId++, "Don Quijote de la Mancha", "Miguel de Cervantes", "Clasico", 150.0));
        libros.add(new Libro(siguienteId++, "El principito", "Antoine de Saint-Exupery", "Ficcion", 75.0));
        libros.add(new Libro(siguienteId++, "La sombra del viento", "Carlos Ruiz Zafon", "Misterio", 110.0));
    }

    private Optional<Libro> buscarPorId(Long id) {
        return libros.stream().filter(libro -> libro.getId().equals(id)).findFirst();
    }

    private boolean datosInvalidos(Libro libro) {
        return vacio(libro.getTitulo()) || vacio(libro.getAutor()) || vacio(libro.getGenero())
                || libro.getPrecio() == null || libro.getPrecio() <= 0;
    }

    private boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> obtenerTodos() {
        return ResponseEntity.ok(Map.of(MSG, "Libros obtenidos correctamente", STATUS, 200, TOTAL,
                libros.size(), DATOS, libros));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtenerPorId(@PathVariable Long id) {
        Optional<Libro> libro = buscarPorId(id);
        if (libro.isEmpty())
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(MSG, "Libro no encontrado", STATUS, 404));
        return ResponseEntity.ok(Map.of(MSG, "Libro encontrado", STATUS, 200, DATO, libro.get()));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@RequestBody Libro libro) {
        if (datosInvalidos(libro))
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(MSG, "Formulario mal ingresado", STATUS, 400));
        libro.setId(siguienteId++);
        libros.add(libro);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(MSG, "Libro creado correctamente", STATUS, 201, DATO, libro));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizar(@PathVariable Long id, @RequestBody Libro cambios) {
        Optional<Libro> existente = buscarPorId(id);
        if (existente.isEmpty())
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(MSG, "Libro no encontrado", STATUS, 404));
        if (datosInvalidos(cambios))
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(MSG, "Formulario mal ingresado", STATUS, 400));
        Libro libro = existente.get();
        libro.setTitulo(cambios.getTitulo());
        libro.setAutor(cambios.getAutor());
        libro.setGenero(cambios.getGenero());
        libro.setPrecio(cambios.getPrecio());
        return ResponseEntity.ok(Map.of(MSG, "Libro actualizado correctamente", STATUS, 200, DATO, libro));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizarParcial(@PathVariable Long id, @RequestBody Libro cambios) {
        Optional<Libro> existente = buscarPorId(id);
        if (existente.isEmpty())
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(MSG, "Libro no encontrado", STATUS, 404));
        Libro libro = existente.get();
        if (cambios.getTitulo() != null) {
            if (vacio(cambios.getTitulo()))
                return ResponseEntity.badRequest()
                        .body(Map.of(MSG, "El titulo no puede estar vacio", STATUS, 400));
            libro.setTitulo(cambios.getTitulo());
        }
        if (cambios.getAutor() != null) {
            if (vacio(cambios.getAutor()))
                return ResponseEntity.badRequest()
                        .body(Map.of(MSG, "El autor no puede estar vacio", STATUS, 400));
            libro.setAutor(cambios.getAutor());
        }
        if (cambios.getGenero() != null) {
            if (vacio(cambios.getGenero()))
                return ResponseEntity.badRequest()
                        .body(Map.of(MSG, "El genero no puede estar vacio", STATUS, 400));
            libro.setGenero(cambios.getGenero());
        }
        if (cambios.getPrecio() != null) {
            if (cambios.getPrecio() <= 0)
                return ResponseEntity.badRequest()
                        .body(Map.of(MSG, "El precio debe ser mayor a cero", STATUS, 400));
            libro.setPrecio(cambios.getPrecio());
        }
        return ResponseEntity.ok(Map.of(MSG, "Libro actualizado parcialmente", STATUS, 200, DATO, libro));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable Long id) {
        Optional<Libro> libro = buscarPorId(id);
        if (libro.isEmpty())
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(MSG, "Libro no encontrado", STATUS, 404));
        libros.remove(libro.get());
        return ResponseEntity
                .ok(Map.of(MSG, "Libro eliminado correctamente", STATUS, 200, DATO, libro.get()));
    }
}
