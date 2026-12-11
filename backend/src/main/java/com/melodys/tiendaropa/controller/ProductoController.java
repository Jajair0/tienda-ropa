package com.melodys.tiendaropa.controller;

import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {
    private final JdbcTemplate jdbc;

    public ProductoController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    public List<Map<String, Object>> obtenerProductos() {
        return jdbc.queryForList("""
                SELECT p.id_producto, p.nombre, p.descripcion, p.precio, p.stock, p.talla,
                       c.nombre AS categoria
                FROM productos p
                INNER JOIN categorias c ON p.id_categoria = c.id_categoria
                ORDER BY p.id_producto
                """);
    }
}
