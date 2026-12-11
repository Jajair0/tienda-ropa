package com.melodys.tiendaropa.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record CrearPedidoRequest(
        @JsonProperty("id_usuario") Integer idUsuario,
        List<ItemPedido> productos) {

    public record ItemPedido(
            @JsonProperty("id_producto") Integer idProducto,
            Integer cantidad) {
    }
}
