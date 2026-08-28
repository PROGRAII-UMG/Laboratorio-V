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

    //evitar literales duplicados
    private static final String MSG = "mensaje";
    private static final String STATUS = "status";
    private static final String PRODUCTO = "producto";
    private static final String PRODUCTOSS = "productos";
    private static final String DATO = "dato";
    private static final String DATOS = "datos";
    private static final String TOTAL = "total";

    // cargar datos iniciales al arrancar
    public ProductoController() {
        productos.add(new Producto(siguienteId++, "Laptop", 7799.99, "Electronica"));
        productos.add(new Producto(siguienteId++, "iPhone", 13500.99, "Electronica"));
        productos.add(new Producto(siguienteId++, "Pasta Colgate", 35.50, "Higiene"));
        productos.add(new Producto(siguienteId++, "Hidravida", 25.25, "Salud"));
        productos.add(new Producto(siguienteId++, "Fanta Naranja", 13.99, "Bebidas"));
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> obtenerTodos() {
        return ResponseEntity.ok(
                Map.of(
                        MSG, "Productos obtenidos correctamente",
                        STATUS, 200,
                        TOTAL, productos.size(),
                        DATOS, productos));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtenerPorId(@PathVariable Long id) {
        Optional<Producto> producto = productos.stream().filter(p -> p.getId().equals(id)).findFirst();

        if (producto.isPresent()) {
            return ResponseEntity.ok(
                    Map.of(
                            MSG, "Producto encontrado",
                            STATUS, 200,
                            DATO, producto));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of(
                            MSG, "Producto no encontrado",
                            STATUS, 404));
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crearProducto(@RequestBody Producto nuevoProducto) {
        // validacion simple
        if (nuevoProducto.getNombre() == null || nuevoProducto.getNombre().isBlank()
                || nuevoProducto.getPrecio() == null || nuevoProducto.getPrecio() <= 0
                || nuevoProducto.getCategoria() == null || nuevoProducto.getCategoria().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of(
                            MSG, "Formulario mal ingresado, intente de nuevo.",
                            STATUS, 400));
        }

        // validar producto duplicado
        Optional<Producto> duplicado = productos.stream()
                .filter(p -> p.getNombre().equalsIgnoreCase(nuevoProducto.getNombre())).findFirst();
        if (duplicado.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    Map.of(
                            MSG, "Ya existe un producto con ese nombre",
                            STATUS, 409));
        }

        nuevoProducto.setId(siguienteId++);
        productos.add(nuevoProducto);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of(
                        MSG, "producto agregado correctamente.",
                        STATUS, 201,
                        PRODUCTO, nuevoProducto,
                        PRODUCTOSS, productos));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizar(@PathVariable Long id, @RequestBody Producto productoActualizado) {
        Optional<Producto> existente = productos.stream().filter(p -> p.getId().equals(id)).findFirst();

        // validar si existe el id
        if (existente.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of(
                            MSG, "Producto con id " + id + " no encontrado.",
                            STATUS, 404));
        }

        // validacion breve de datos
        if (productoActualizado.getNombre() == null || productoActualizado.getNombre().isBlank()
                || productoActualizado.getPrecio() == null || productoActualizado.getPrecio() <= 0
                || productoActualizado.getCategoria() == null || productoActualizado.getCategoria().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of(
                            MSG, "Formulario mal ingresado, intente de nuevo.",
                            STATUS, 400));
        }

        // validar producto duplicado
        Optional<Producto> duplicado = productos.stream()
                .filter(p -> p.getNombre().equalsIgnoreCase(productoActualizado.getNombre())).findFirst();
        if (duplicado.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    Map.of(
                            MSG, "Ya existe un producto con ese nombre",
                            STATUS, 409));
        }

        Producto prod = existente.get();
        prod.setNombre(productoActualizado.getNombre());
        prod.setPrecio(productoActualizado.getPrecio());
        prod.setCategoria(productoActualizado.getCategoria());

        return ResponseEntity.ok(
                Map.of(
                        MSG, "Producto actualizado correctamente",
                        STATUS, 200,
                        PRODUCTO, prod));

    }

    @PatchMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizarParcial(@PathVariable Long id, @RequestBody Producto cambios) {
        Optional<Producto> existente = productos.stream().filter(p -> p.getId().equals(id)).findFirst();

        // validar si existe el id
        if (existente.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of(
                            MSG, "Producto con id " + id + " no encontrado.",
                            STATUS, 404));
        }

        Producto producto = existente.get();

        // se actualiza solo los campos que ingresaron
        if (cambios.getNombre() != null) {
            if (cambios.getNombre().isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                        MSG, "El campo nombre no puede estar vacio.",
                        STATUS, 400));
            }
            producto.setNombre(cambios.getNombre());
        }

        if (cambios.getCategoria() != null) {
            if (cambios.getCategoria().isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                        MSG, "El campo categoria no puede estar vacio.",
                        STATUS, 400));
            }
            producto.setCategoria(cambios.getCategoria());
        }

        if (cambios.getPrecio() != null) {
            if (cambios.getPrecio() <= 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                        MSG, "El precio asignado debe ser mayor a 0.00",
                        STATUS, 400));
            }
            producto.setPrecio(cambios.getPrecio());
        }

        return ResponseEntity.ok(Map.of(
                MSG, "Producto actualizado parcialmente",
                STATUS, 200,
                PRODUCTO, producto));

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable Long id) {
        Optional<Producto> prodFind = productos.stream().filter(p -> p.getId().equals(id)).findFirst();

        // validar si existe el id
        if (prodFind.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of(
                            MSG, "Producto con id " + id + " no encontrado.",
                            STATUS, 404));
        }

        productos.remove(prodFind.get());
        return ResponseEntity.ok(Map.of(
            MSG,"Producto eliminado correctamente.",
            STATUS, 200,
            PRODUCTO, prodFind.get()
        ));

    }

}
