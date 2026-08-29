package org.realiquez.laboratorio_v_apis.controller;

import org.realiquez.laboratorio_v_apis.model.Pelicula;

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
@RequestMapping("/api/v1/peliculas")
public class PeliculaController {
    private final List<Pelicula> peliculas = new ArrayList<>();
    private Long siguienteId = 1L;

    // evitar literales duplicados
    private static final String MSG = "mensaje";
    private static final String STATUS = "status";
    private static final String DATO = "dato";
    private static final String DATOS = "datos";
    private static final String TOTAL = "total";

    public PeliculaController() {
        peliculas.add(new Pelicula(siguienteId++, "Inception", "Christopher Nolan", "Ciencia ficcion", 2010));
        peliculas.add(new Pelicula(siguienteId++, "Parasite", "Bong Joon-ho", "Drama", 2019));
        peliculas.add(new Pelicula(siguienteId++, "Coco", "Lee Unkrich", "Animacion", 2017));
        peliculas.add(new Pelicula(siguienteId++, "Titanic", "James Cameron", "Romance", 1997));
        peliculas.add(new Pelicula(siguienteId++, "The Matrix", "Lana y Lilly Wachowski", "Accion", 1999));
    }

    private Optional<Pelicula> buscarPorId(Long id) {
        return peliculas.stream().filter(p -> p.getId().equals(id)).findFirst();
    }

    private boolean vacio(String v) {
        return v == null || v.isBlank();
    }

    private boolean invalida(Pelicula p) {
        return vacio(p.getTitulo()) || vacio(p.getDirector()) || vacio(p.getGenero()) || p.getAnio() == null
                || p.getAnio() < 1888;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> obtenerTodos() {
        return ResponseEntity.ok(Map.of(MSG, "Peliculas obtenidas correctamente", STATUS, 200, TOTAL,
                peliculas.size(), DATOS, peliculas));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtenerPorId(@PathVariable Long id) {
        Optional<Pelicula> p = buscarPorId(id);
        if (p.isEmpty())
            return noEncontrada();
        return ResponseEntity.ok(Map.of(MSG, "Pelicula encontrada", STATUS, 200, DATO, p.get()));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@RequestBody Pelicula p) {
        if (invalida(p))
            return malFormulario();
        p.setId(siguienteId++);
        peliculas.add(p);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(MSG, "Pelicula creada correctamente", STATUS, 201, DATO, p));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizar(@PathVariable Long id, @RequestBody Pelicula c) {
        Optional<Pelicula> encontrada = buscarPorId(id);
        if (encontrada.isEmpty())
            return noEncontrada();
        if (invalida(c))
            return malFormulario();
        Pelicula p = encontrada.get();
        p.setTitulo(c.getTitulo());
        p.setDirector(c.getDirector());
        p.setGenero(c.getGenero());
        p.setAnio(c.getAnio());
        return ResponseEntity.ok(Map.of(MSG, "Pelicula actualizada correctamente", STATUS, 200, DATO, p));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizarParcial(@PathVariable Long id, @RequestBody Pelicula c) {
        Optional<Pelicula> encontrada = buscarPorId(id);
        if (encontrada.isEmpty())
            return noEncontrada();
        Pelicula p = encontrada.get();
        if (c.getTitulo() != null) {
            if (vacio(c.getTitulo()))
                return campo("El titulo no puede estar vacio");
            p.setTitulo(c.getTitulo());
        }
        if (c.getDirector() != null) {
            if (vacio(c.getDirector()))
                return campo("El director no puede estar vacio");
            p.setDirector(c.getDirector());
        }
        if (c.getGenero() != null) {
            if (vacio(c.getGenero()))
                return campo("El genero no puede estar vacio");
            p.setGenero(c.getGenero());
        }
        if (c.getAnio() != null) {
            if (c.getAnio() < 1888)
                return campo("El anio debe ser valido");
            p.setAnio(c.getAnio());
        }
        return ResponseEntity.ok(Map.of(MSG, "Pelicula actualizada parcialmente", STATUS, 200, DATO, p));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable Long id) {
        Optional<Pelicula> p = buscarPorId(id);
        if (p.isEmpty())
            return noEncontrada();
        peliculas.remove(p.get());
        return ResponseEntity.ok(Map.of(MSG, "Pelicula eliminada correctamente", STATUS, 200, DATO, p.get()));
    }

    private ResponseEntity<Map<String, Object>> noEncontrada() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(MSG, "Pelicula no encontrada", STATUS, 404));
    }

    private ResponseEntity<Map<String, Object>> malFormulario() {
        return ResponseEntity.badRequest().body(Map.of(MSG, "Formulario mal ingresado", STATUS, 400));
    }

    private ResponseEntity<Map<String, Object>> campo(String m) {
        return ResponseEntity.badRequest().body(Map.of(MSG, m, STATUS, 400));
    }
}
