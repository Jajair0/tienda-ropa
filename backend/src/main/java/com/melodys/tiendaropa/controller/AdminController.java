package com.melodys.tiendaropa.controller;

import com.melodys.tiendaropa.dto.ProductoRequest;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final JdbcTemplate jdbc;

    public AdminController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/estadisticas")
    public Map<String, Object> obtenerEstadisticas() {
        return jdbc.queryForMap("""
                SELECT
                    (SELECT COUNT(*) FROM usuarios) AS usuarios,
                    (SELECT COUNT(*) FROM productos) AS productos,
                    (SELECT COUNT(*) FROM pedidos) AS pedidos,
                    (SELECT COALESCE(SUM(total), 0) FROM pedidos) AS ventas
                """);
    }

    @GetMapping("/productos")
    public List<Map<String, Object>> obtenerProductos() {
        return jdbc.queryForList("""
                SELECT p.id_producto, p.id_categoria, p.nombre, p.descripcion, p.precio,
                       p.stock, p.talla, c.nombre AS categoria
                FROM productos p
                INNER JOIN categorias c ON p.id_categoria = c.id_categoria
                ORDER BY p.id_producto
                """);
    }

    @PostMapping("/productos")
    public ResponseEntity<Map<String, Object>> agregarProducto(@RequestBody ProductoRequest request) {
        validarProducto(request);
        Map<String, Object> producto = jdbc.queryForMap("""
                INSERT INTO productos (nombre, descripcion, precio, stock, talla, id_categoria)
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING id_producto, nombre, descripcion, precio, stock, talla, id_categoria
                """, request.nombre().trim(), nullableTrim(request.descripcion()), request.precio(),
                request.stock(), nullableTrim(request.talla()), request.idCategoria());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("mensaje", "Producto agregado correctamente", "producto", producto));
    }

    @PutMapping("/productos/{id}")
    public Map<String, Object> editarProducto(
            @PathVariable int id,
            @RequestBody ProductoRequest request) {
        validarProducto(request);
        var productos = jdbc.queryForList("""
                UPDATE productos
                SET nombre = ?, descripcion = ?, precio = ?, stock = ?, talla = ?, id_categoria = ?
                WHERE id_producto = ?
                RETURNING *
                """, request.nombre().trim(), nullableTrim(request.descripcion()), request.precio(),
                request.stock(), nullableTrim(request.talla()), request.idCategoria(), id);
        if (productos.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado");
        }
        return Map.of("mensaje", "Producto actualizado correctamente", "producto", productos.get(0));
    }

    @DeleteMapping("/productos/{id}")
    public Map<String, Object> eliminarProducto(@PathVariable int id) {
        try {
            var productos = jdbc.queryForList("""
                    DELETE FROM productos
                    WHERE id_producto = ?
                    RETURNING id_producto, nombre
                    """, id);
            if (productos.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el producto.");
            }
            return Map.of(
                    "mensaje", "Producto eliminado correctamente.",
                    "producto", productos.get(0));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar este producto porque está relacionado con pedidos.");
        }
    }

    @GetMapping("/pedidos")
    public List<Map<String, Object>> obtenerPedidos() {
        return jdbc.queryForList("""
                SELECT p.id_pedido, p.fecha_pedido AS fecha, p.estado, p.total,
                       u.nombre || ' ' || u.apellido AS cliente
                FROM pedidos p
                INNER JOIN usuarios u ON p.id_usuario = u.id_usuario
                ORDER BY p.fecha_pedido DESC
                """);
    }

    @GetMapping("/usuarios")
    public List<Map<String, Object>> obtenerUsuarios() {
        return jdbc.queryForList("""
                SELECT id_usuario, nombre, apellido, correo, rol
                FROM usuarios
                ORDER BY id_usuario DESC
                """);
    }

    private void validarProducto(ProductoRequest request) {
        if (request.nombre() == null || request.nombre().isBlank()
                || request.precio() == null || request.precio().compareTo(BigDecimal.ZERO) < 0
                || request.stock() == null || request.stock() < 0
                || request.idCategoria() == null || request.idCategoria() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Verifica los datos del producto");
        }
    }

    private String nullableTrim(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
