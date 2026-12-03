package br.com.saude.metas.controller;

import br.com.saude.metas.service.CalculadoraMetasService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/metas")
public class MetaController {

    private final CalculadoraMetasService service;

    public MetaController(CalculadoraMetasService service) {
        this.service = service;
    }

    @PostMapping("/sugerir")
    public ResponseEntity<?> sugerir(@RequestBody Map<String, Number> payload) {
        try {
            Long usuarioId = payload.get("usuarioId").longValue();
            double peso = payload.get("peso").doubleValue();
            int idade = payload.get("idade").intValue();
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(service.sugerirMetas(usuarioId, peso, idade));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PutMapping("/usuario/{usuarioId}/recalcular")
    public ResponseEntity<?> recalcular(@PathVariable Long usuarioId, @RequestBody Map<String, Number> payload) {
        try {
            double novoPeso = payload.get("novoPeso").doubleValue();
            return ResponseEntity.ok(service.recalcularMetas(usuarioId, novoPeso));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<?> buscarPorUsuario(@PathVariable Long usuarioId) {
        try {
            return ResponseEntity.ok(service.buscarPorUsuarioId(usuarioId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", e.getMessage()));
        }
    }
}