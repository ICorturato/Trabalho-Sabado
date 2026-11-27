package com.novosiga.novosiga.produto.dto;

public record ProdutoSugestaoDTO(
    Integer id,
    String descricao,
    String marca,
    String modelo,
    Double valor,
    String fotoUrl
) {}
