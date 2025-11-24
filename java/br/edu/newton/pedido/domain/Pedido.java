package br.edu.newton.pedido.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Pedido {

    private final String id;
    private BigDecimal valor;
    private PedidoStatus status;
    private LocalDateTime criadoEm;
    private String usuario;

    public Pedido() {
        this.id = UUID.randomUUID().toString();
        this.criadoEm = LocalDateTime.now();
        this.status = PedidoStatus.CRIADO;
    }

    public String getId() {
        return id;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public PedidoStatus getStatus() {
        return status;
    }

    public void setStatus(PedidoStatus status) {
        this.status = status;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(LocalDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }
}
