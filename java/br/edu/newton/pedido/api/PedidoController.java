package br.edu.newton.pedido.api;

import br.edu.newton.pedido.domain.Pedido;
import br.edu.newton.pedido.service.PedidoService;
import io.micrometer.core.annotation.Timed;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    @Timed(value = "pedidos.criar.tempo", description = "Tempo para criar pedidos")
    @PostMapping
    public ResponseEntity<Pedido> criar(@RequestBody Pedido pedido) {
        Pedido criado = service.criarPedido(pedido);
        return ResponseEntity.ok(criado);
    }

    @GetMapping
    public ResponseEntity<List<Pedido>> listarTodos() {
        return ResponseEntity.ok(service.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pedido> buscarPorId(@PathVariable String id) {
        return service.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/processar")
    public ResponseEntity<Pedido> processar(@PathVariable String id,
                                            @RequestParam(defaultValue = "true") boolean sucesso) {
        return service.processarPedido(id, sucesso)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
