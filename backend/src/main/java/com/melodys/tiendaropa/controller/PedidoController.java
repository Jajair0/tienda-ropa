package com.melodys.tiendaropa.controller;

import com.melodys.tiendaropa.dto.CrearPedidoRequest;
import com.melodys.tiendaropa.dto.PagarPedidoRequest;
import com.melodys.tiendaropa.service.PedidoService;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {
    private final JdbcTemplate jdbc;
    private final PedidoService pedidoService;

    public PedidoController(JdbcTemplate jdbc, PedidoService pedidoService) {
        this.jdbc = jdbc;
        this.pedidoService = pedidoService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crearPedido(@RequestBody CrearPedidoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.crear(request));
    }

    @GetMapping("/usuario/{idUsuario}")
    public List<Map<String, Object>> obtenerPedidos(@PathVariable int idUsuario) {
        return jdbc.queryForList("""
                SELECT id_pedido, fecha_pedido, estado, total
                FROM pedidos
                WHERE id_usuario = ?
                ORDER BY fecha_pedido DESC
                """, idUsuario);
    }

    @PostMapping("/{id}/pagar")
    public Map<String, Object> pagarPedido(
            @PathVariable int id,
            @RequestBody(required = false) PagarPedidoRequest request) {
        if (id < 1 || request == null || request.idUsuario() == null || request.idUsuario() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El pedido y el usuario son obligatorios");
        }

        var usuarios = jdbc.queryForList("SELECT rol FROM usuarios WHERE id_usuario = ?", request.idUsuario());
        if (usuarios.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el cliente");
        }
        if (!"CLIENTE".equals(usuarios.get(0).get("rol"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo los clientes pueden pagar pedidos");
        }

        var actualizados = jdbc.queryForList("""
                UPDATE pedidos
                SET estado = 'PAGADO'
                WHERE id_pedido = ? AND id_usuario = ? AND estado = 'PENDIENTE'
                RETURNING id_pedido, estado, total
                """, id, request.idUsuario());
        if (!actualizados.isEmpty()) {
            return Map.of(
                    "mensaje", "Pago de demostración registrado correctamente",
                    "pedido", actualizados.get(0));
        }

        Integer existe = jdbc.queryForObject("""
                SELECT COUNT(*) FROM pedidos WHERE id_pedido = ? AND id_usuario = ?
                """, Integer.class, id, request.idUsuario());
        if (existe == null || existe == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el pedido de este cliente");
        }
        throw new ResponseStatusException(HttpStatus.CONFLICT, "El pedido ya fue pagado o no está pendiente");
    }
}
