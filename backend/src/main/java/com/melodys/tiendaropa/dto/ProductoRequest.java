package com.melodys.tiendaropa.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public record ProductoRequest(
        String nombre,
        String descripcion,
        BigDecimal precio,
        Integer stock,
        String talla,
        @JsonProperty("id_categoria") Integer idCategoria) {
}
