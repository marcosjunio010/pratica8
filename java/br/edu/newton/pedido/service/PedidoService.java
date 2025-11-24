package br.edu.newton.pedido.service;

import br.edu.newton.pedido.domain.Pedido;
import br.edu.newton.pedido.domain.PedidoStatus;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.DistributionSummary;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PedidoService {

    private static final Logger log = LoggerFactory.getLogger(PedidoService.class);

    private final Map<String, Pedido> pedidos = new ConcurrentHashMap<>();

    private final Counter pedidosCriados;
    private final Counter pedidosProcessadosComSucesso;
    private final Counter pedidosComFalha;
    private final DistributionSummary valorPedidos;

    public PedidoService(MeterRegistry registry) {
        this.pedidosCriados = registry.counter("pedidos_criados_total");
        this.pedidosProcessadosComSucesso = registry.counter("pedidos_sucesso_total");
        this.pedidosComFalha = registry.counter("pedidos_falha_total");
        this.valorPedidos = DistributionSummary.builder("pedidos.valor")
                .description("Valor dos pedidos criados")
                .baseUnit("BRL")
                .register(registry);
    }

    public Pedido criarPedido(Pedido pedidoEntrada) {
        Pedido pedido = new Pedido();
        pedido.setUsuario(pedidoEntrada.getUsuario());
        pedido.setValor(pedidoEntrada.getValor());

        pedidos.put(pedido.getId(), pedido);

        pedidosCriados.increment();
        if (pedido.getValor() != null) {
            valorPedidos.record(pedido.getValor().doubleValue());
        }

        log.info("Pedido criado id={}, usuario={}, valor={}",
                pedido.getId(), pedido.getUsuario(), pedido.getValor());

        return pedido;
    }

    public Optional<Pedido> buscarPorId(String id) {
        return Optional.ofNullable(pedidos.get(id));
    }

    public List<Pedido> listarTodos() {
        return new ArrayList<>(pedidos.values());
    }

    public Optional<Pedido> processarPedido(String id, boolean sucesso) {
        Pedido pedido = pedidos.get(id);
        if (pedido == null) {
            return Optional.empty();
        }

        if (sucesso) {
            pedido.setStatus(PedidoStatus.PROCESSADO);
            pedidosProcessadosComSucesso.increment();
        } else {
            pedido.setStatus(PedidoStatus.FALHOU);
            pedidosComFalha.increment();
        }

        log.info("Pedido processado id={}, status={}", pedido.getId(), pedido.getStatus());
        return Optional.of(pedido);
    }
}
