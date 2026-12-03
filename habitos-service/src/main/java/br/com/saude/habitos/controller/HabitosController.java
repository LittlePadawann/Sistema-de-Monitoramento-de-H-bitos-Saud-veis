package br.com.saude.habitos.controller;

import br.com.saude.habitos.model.RegistroHabitos;
import br.com.saude.habitos.service.HabitosService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;

import java.util.Map;

@RestController
@RequestMapping("/api/habitos")
public class HabitosController {

    private final HabitosService service;

    public HabitosController(HabitosService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> registrar(@RequestBody RegistroHabitos registro) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(service.salvarRegistro(registro));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<?> listarPorUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(service.listarPorUsuario(usuarioId));
    }

    @GetMapping("/{registroId}/avaliacao")
    public ResponseEntity<?> avaliarDia(@PathVariable Long registroId) {
        try {
            return ResponseEntity.ok(service.avaliarDesempenhoDiario(registroId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", e.getMessage()));
        } catch (RestClientException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("erro", "Falha ao comunicar com o metas-service (porta 8082): " + e.getMessage()));
        }
    }
}