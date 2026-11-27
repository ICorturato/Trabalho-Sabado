package com.novosiga.novosiga.produto.entity;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.novosiga.novosiga.pedido.entity.ItemDoPedido;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer idProduto;

    @Column(nullable = false, length = 120)
    private String descricaoProduto;

    @Column(name = "descricao", nullable = false, length = 120)
    private String descricaoSchema;

    @Column(nullable = false, length = 60)
    private String marcaProduto;

    @Column(name = "marca", nullable = false, length = 60)
    private String marcaSchema;

    @Column(nullable = false, length = 80)
    private String modeloProduto;

    @Column(name = "modelo", nullable = false, length = 80)
    private String modeloSchema;

    @Column(nullable = false)
    private Double valorProduto;

    @Column(name = "valor", nullable = false)
    private Double valorSchema;

    @JsonIgnore
    @Lob
    private byte[] fotoProduto;

    @Column(length = 60)
    private String tipoFoto;

    @JsonIgnore
    @OneToMany(mappedBy = "produto")
    private List<ItemDoPedido> itens;

    @PrePersist
    @PreUpdate
    private void sincronizarColunasLegadas() {
        descricaoSchema = descricaoProduto;
        marcaSchema = marcaProduto;
        modeloSchema = modeloProduto;
        valorSchema = valorProduto;
    }

    @PostLoad
    private void carregarLegadas() {
        if (descricaoProduto == null) descricaoProduto = descricaoSchema;
        if (marcaProduto == null) marcaProduto = marcaSchema;
        if (modeloProduto == null) modeloProduto = modeloSchema;
        if (valorProduto == null) valorProduto = valorSchema;
    }

}
