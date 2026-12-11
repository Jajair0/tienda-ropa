package com.melodys.tiendaropa.service;

import com.melodys.tiendaropa.dto.CrearPedidoRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PedidoService {
    private final JdbcTemplate jdbc;

    public PedidoService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional
    public Map<String, Object> crear(CrearPedidoRequest request) {
        if (request.idUsuario() == null || request.idUsuario() < 1
                || request.productos() == null || request.productos().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datos del pedido incompletos");
        }

        Map<Integer, Integer> cantidades = new LinkedHashMap<>();
        for (CrearPedidoRequest.ItemPedido item : request.productos()) {
            if (item.idProducto() == null || item.idProducto() < 1
                    || item.cantidad() == null || item.cantidad() < 1) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Los productos y cantidades no son válidos");
            }
            cantidades.merge(item.idProducto(), item.cantidad(), Integer::sum);
        }

        Map<Integer, BigDecimal> precios = new LinkedHashMap<>();
        BigDecimal total = BigDecimal.ZERO;
        for (var entry : cantidades.entrySet()) {
            var productos = jdbc.queryForList("""
                    SELECT precio, stock
                    FROM productos
                    WHERE id_producto = ?
                    FOR UPDATE
                    """, entry.getKey());
            if (productos.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "El producto " + entry.getKey() + " no existe");
            }
            var producto = productos.get(0);
            int stock = ((Number) producto.get("stock")).intValue();
            if (stock < entry.getValue()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Stock insuficiente para el producto " + entry.getKey());
            }
            BigDecimal precio = (BigDecimal) producto.get("precio");
            precios.put(entry.getKey(), precio);
            total = total.add(precio.multiply(BigDecimal.valueOf(entry.getValue())));
        }

        total = total.setScale(2, RoundingMode.HALF_UP);
        Map<String, Object> pedido = jdbc.queryForMap("""
                INSERT INTO pedidos (id_usuario, estado, total)
                VALUES (?, 'PENDIENTE', ?)
                RETURNING id_pedido
                """, request.idUsuario(), total);
        int idPedido = ((Number) pedido.get("id_pedido")).intValue();

        for (var entry : cantidades.entrySet()) {
            jdbc.update("""
                    INSERT INTO detalle_pedido (id_pedido, id_producto, cantidad, precio)
                    VALUES (?, ?, ?, ?)
                    """, idPedido, entry.getKey(), entry.getValue(), precios.get(entry.getKey()));
            jdbc.update("""
                    UPDATE productos
                    SET stock = stock - ?
                    WHERE id_producto = ?
                    """, entry.getValue(), entry.getKey());
        }

        return Map.of(
                "mensaje", "Pedido creado correctamente",
                "id_pedido", idPedido,
                "total", total.toPlainString());
    }
}
