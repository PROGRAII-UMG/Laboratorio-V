package org.realiquez.laboratorio_v_apis.controller;

import org.realiquez.laboratorio_v_apis.model.Pedido;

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
@RequestMapping("/api/v1/pedidos")
public class PedidoController {
    private final List<Pedido> pedidos = new ArrayList<>();
    private Long siguienteId = 1L;

    // evitar literales duplicados
    private static final String MSG = "mensaje";
    private static final String STATUS = "status";
    private static final String DATO = "dato";
    private static final String DATOS = "datos";
    private static final String TOTAL = "total";

    public PedidoController() {
        pedidos.add(new Pedido(siguienteId++, "Juan Perez", "Laptop", 1, 7799.99, "PENDIENTE"));
        pedidos.add(new Pedido(siguienteId++, "Laura Lopez", "iPhone", 1, 13500.99, "ENVIADO"));
        pedidos.add(new Pedido(siguienteId++, "Diego Martinez", "Pasta Colgate", 2, 71.0, "ENTREGADO"));
        pedidos.add(new Pedido(siguienteId++, "Elena Garcia", "Hidravida", 3, 75.75, "PENDIENTE"));
        pedidos.add(new Pedido(siguienteId++, "Pedro Hernandez", "Fanta Naranja", 4, 55.96, "ENVIADO"));
    }

    private Optional<Pedido> buscarPorId(Long id) {
        return pedidos.stream().filter(pedido -> pedido.getId().equals(id)).findFirst();
    }

    private boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }

    private boolean datosInvalidos(Pedido pedido) {
        return vacio(pedido.getCliente()) || vacio(pedido.getProducto()) || pedido.getCantidad() == null
                || pedido.getCantidad() <= 0 || pedido.getTotal() == null || pedido.getTotal() <= 0
                || vacio(pedido.getEstado());
    }

    private ResponseEntity<Map<String, Object>> noEncontrado() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(MSG, "Pedido no encontrado", STATUS, 404));
    }

    private ResponseEntity<Map<String, Object>> malDato(String mensaje) {
        return ResponseEntity.badRequest().body(Map.of(MSG, mensaje, STATUS, 400));
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> obtenerTodos() {
        return ResponseEntity
                .ok(Map.of(MSG, "Pedidos obtenidos correctamente", STATUS, 200, TOTAL, pedidos.size(), DATOS, pedidos));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtenerPorId(@PathVariable Long id) {
        Optional<Pedido> pedido = buscarPorId(id);
        if (pedido.isEmpty())
            return noEncontrado();
        return ResponseEntity.ok(Map.of(MSG, "Pedido encontrado", STATUS, 200, DATO, pedido.get()));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@RequestBody Pedido pedido) {
        if (datosInvalidos(pedido))
            return malDato("Formulario mal ingresado");
        pedido.setId(siguienteId++);
        pedidos.add(pedido);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(MSG, "Pedido creado correctamente", STATUS, 201, DATO, pedido));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizar(@PathVariable Long id, @RequestBody Pedido cambios) {
        Optional<Pedido> encontrado = buscarPorId(id);
        if (encontrado.isEmpty())
            return noEncontrado();
        if (datosInvalidos(cambios))
            return malDato("Formulario mal ingresado");
        Pedido pedido = encontrado.get();
        pedido.setCliente(cambios.getCliente());
        pedido.setProducto(cambios.getProducto());
        pedido.setCantidad(cambios.getCantidad());
        pedido.setTotal(cambios.getTotal());
        pedido.setEstado(cambios.getEstado());
        return ResponseEntity.ok(Map.of(MSG, "Pedido actualizado correctamente", STATUS, 200, DATO, pedido));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizarParcial(@PathVariable Long id, @RequestBody Pedido cambios) {
        Optional<Pedido> encontrado = buscarPorId(id);
        if (encontrado.isEmpty())
            return noEncontrado();
        Pedido pedido = encontrado.get();
        if (cambios.getCliente() != null) {
            if (vacio(cambios.getCliente()))
                return malDato("El cliente no puede estar vacio");
            pedido.setCliente(cambios.getCliente());
        }
        if (cambios.getProducto() != null) {
            if (vacio(cambios.getProducto()))
                return malDato("El producto no puede estar vacio");
            pedido.setProducto(cambios.getProducto());
        }
        if (cambios.getCantidad() != null) {
            if (cambios.getCantidad() <= 0)
                return malDato("La cantidad debe ser mayor a cero");
            pedido.setCantidad(cambios.getCantidad());
        }
        if (cambios.getTotal() != null) {
            if (cambios.getTotal() <= 0)
                return malDato("El total debe ser mayor a cero");
            pedido.setTotal(cambios.getTotal());
        }
        if (cambios.getEstado() != null) {
            if (vacio(cambios.getEstado()))
                return malDato("El estado no puede estar vacio");
            pedido.setEstado(cambios.getEstado());
        }
        return ResponseEntity.ok(Map.of(MSG, "Pedido actualizado parcialmente", STATUS, 200, DATO, pedido));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable Long id) {
        Optional<Pedido> pedido = buscarPorId(id);
        if (pedido.isEmpty())
            return noEncontrado();
        pedidos.remove(pedido.get());
        return ResponseEntity.ok(Map.of(MSG, "Pedido eliminado correctamente", STATUS, 200, DATO, pedido.get()));
    }
}
