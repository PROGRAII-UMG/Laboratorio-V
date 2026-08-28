package org.realiquez.laboratorio_v_apis.controller;
//importar modelo
import org.realiquez.laboratorio_v_apis.model.Producto;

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
@RequestMapping("/api/v1/productos")
public class ProductoController {
    private final List<Producto> productos = new ArrayList<>();
    private Long siguienteId = 1L;

    // cargar datos iniciales al arrancar
    public ProductoController() {
        productos.add(new Producto(siguienteId++, "Laptop", 7799.99, "Electronica"));
        productos.add(new Producto(siguienteId++, "iPhone", 13500.99, "Electronica"));
    }

    @GetMapping
    public ResponseEntity<?> obtenerTodos() {
        return ResponseEntity.ok(
                Map.of(
                        "mensaje", "Productos obtenidos correctamente",
                        "total", productos.size(),
                        "datos", productos));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(@PathVariable Long id) {
        Optional<Producto> producto = productos.stream().filter(p -> p.getId().equals(id)).findFirst();

        if (producto.isPresent()) {
            return ResponseEntity.ok(
                    Map.of(
                            "mensaje", "Producto encontrado",
                            "status", 200,
                            "dato", producto));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of(
                            "mensaje", "Producto no encontrado",
                            "status", 404));
        }
    }

    @PostMapping
    public ResponseEntity<?> crearProducto(@RequestBody Producto nuevoProducto) {
        // validacion simple
        if (nuevoProducto.getNombre() == null || nuevoProducto.getNombre().isBlank()
                || nuevoProducto.getPrecio() == null || nuevoProducto.getPrecio() <= 0
                || nuevoProducto.getCategoria() == null || nuevoProducto.getCategoria().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of(
                            "mensaje", "Formulario mal ingresado, intente de nuevo.",
                            "status", 400));
        }

        // validar producto duplicado
        Optional<Producto> duplicado = productos.stream()
                .filter(p -> p.getNombre().equalsIgnoreCase(nuevoProducto.getNombre())).findFirst();
        if (duplicado.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    Map.of(
                            "mensaje", "Ya existe un producto con ese nombre",
                            "status", 409));
        }

        nuevoProducto.setId(siguienteId++);
        productos.add(nuevoProducto);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of(
                        "mensaje", "producto agregado correctamente.",
                        "status", 201,
                        "producto", nuevoProducto,
                        "productos", productos));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Producto productoActualizado) {
        Optional<Producto> existente = productos.stream().filter(p -> p.getId().equals(id)).findFirst();

        // validar si existe el id
        if (existente.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of(
                            "mensaje", "Producto con id " + id + " no encontrado.",
                            "status", 404));
        }

        // validacion breve de datos
        if (productoActualizado.getNombre() == null || productoActualizado.getNombre().isBlank()
                || productoActualizado.getPrecio() == null || productoActualizado.getPrecio() <= 0
                || productoActualizado.getCategoria() == null || productoActualizado.getCategoria().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of(
                            "mensaje", "Formulario mal ingresado, intente de nuevo.",
                            "status", 400));
        }

        // validar producto duplicado
        Optional<Producto> duplicado = productos.stream()
                .filter(p -> p.getNombre().equalsIgnoreCase(productoActualizado.getNombre())).findFirst();
        if (duplicado.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    Map.of(
                            "mensaje", "Ya existe un producto con ese nombre",
                            "status", 409));
        }

        Producto prod = existente.get();
        prod.setNombre(productoActualizado.getNombre());
        prod.setPrecio(productoActualizado.getPrecio());
        prod.setCategoria(productoActualizado.getCategoria());

        return ResponseEntity.ok(
                Map.of(
                        "mensaje", "Producto actualizado correctamente",
                        "status", 200,
                        "producto", prod));

    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> actualizarParcial(@PathVariable Long id, @RequestBody Producto cambios) {
        Optional<Producto> existente = productos.stream().filter(p -> p.getId().equals(id)).findFirst();

        // validar si existe el id
        if (existente.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of(
                            "mensaje", "Producto con id " + id + " no encontrado.",
                            "status", 404));
        }

        Producto producto = existente.get();

        // se actualiza solo los campos que ingresaron
        if (cambios.getNombre() != null) {
            if (cambios.getNombre().isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                        "mensaje", "El campo nombre no puede estar vacio.",
                        "status", 400));
            }
            producto.setNombre(cambios.getNombre());
        }

        if (cambios.getCategoria() != null) {
            if (cambios.getCategoria().isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                        "mensaje", "El campo categoria no puede estar vacio.",
                        "status", 400));
            }
            producto.setCategoria(cambios.getCategoria());
        }

        if (cambios.getPrecio() != null) {
            if (cambios.getPrecio() <= 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                        "mensaje", "El precio asignado debe ser mayor a 0.00",
                        "status", 400));
            }
            producto.setPrecio(cambios.getPrecio());
        }

        return ResponseEntity.ok(Map.of(
                "mensaje", "Producto actualizado parcialmente",
                "status", 200,
                "producto", producto));

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        Optional<Producto> prodFind = productos.stream().filter(p -> p.getId().equals(id)).findFirst();

        // validar si existe el id
        if (prodFind.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of(
                            "mensaje", "Producto con id " + id + " no encontrado.",
                            "status", 404));
        }

        productos.remove(prodFind.get());
        return ResponseEntity.ok(Map.of(
            "mensaje","Producto eliminado correctamente.",
            "status", 200,
            "producto", prodFind.get()
        ));

    }

}
