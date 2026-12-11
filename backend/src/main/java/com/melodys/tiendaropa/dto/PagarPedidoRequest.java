package com.melodys.tiendaropa.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PagarPedidoRequest(@JsonProperty("id_usuario") Integer idUsuario) {
}
