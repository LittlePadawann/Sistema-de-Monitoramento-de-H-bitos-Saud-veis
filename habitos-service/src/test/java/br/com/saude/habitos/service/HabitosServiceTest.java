package br.com.saude.habitos.service;

import br.com.saude.habitos.client.MetasClient;
import br.com.saude.habitos.dto.MetaDTO;
import br.com.saude.habitos.model.RegistroHabitos;
import br.com.saude.habitos.repository.RegistroHabitosRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HabitosServiceTest {

    @Mock
    private RegistroHabitosRepository repository;

    @Mock
    private MetasClient metasClient;

    @InjectMocks
    private HabitosService service;

    @Test
    @DisplayName("1. Deve salvar registro de hábitos com sucesso quando dados forem válidos")
    void deveSalvarRegistroValido() {
        RegistroHabitos hoje = new RegistroHabitos(1L, 3000, 6.5, 45, "Feliz/Energético");
        when(repository.save(any(RegistroHabitos.class))).thenReturn(hoje);

        RegistroHabitos salvo = service.salvarRegistro(hoje);

        assertNotNull(salvo);
        assertEquals(3000, salvo.getQtdeAgua());
        assertEquals("Feliz/Energético", salvo.getEstadoHumor());
    }

    @Test
    @DisplayName("2. Deve rejeitar registro quando horas de sono forem inválidas (maiores que 24h ou negativas)")
    void deveRejeitarHorasDeSonoInvalidas() {
        RegistroHabitos invalido = new RegistroHabitos(1L, 2000, 26.0, 30, "Cansado");

        assertThrows(IllegalArgumentException.class, () -> service.salvarRegistro(invalido));
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("3. Deve calcular progresso de hidratação e sugerir higiene do sono consultando Metas (Mock)")
    void deveAvaliarDesempenhoDiarioComMetaAtingidaEAvisoDeSono() {
        RegistroHabitos hoje = new RegistroHabitos(1L, 3000, 6.5, 45, "Feliz/Energético");
        MetaDTO metaSimulada = new MetaDTO(1L, 2975, 8, 30);

        when(repository.findById(1L)).thenReturn(Optional.of(hoje));
        when(metasClient.buscarMetaDoUsuario(1L)).thenReturn(metaSimulada);

        Map<String, Object> resultado = service.avaliarDesempenhoDiario(1L);

        assertEquals(100.8, resultado.get("progressoHidratacaoPercentual"));
        assertEquals(true, resultado.get("metaAguaAtingida"));
        assertTrue(resultado.get("dicaHigieneSono").toString().contains("Evite telas 1h antes de dormir"));
    }

    @Test
    @DisplayName("4. Deve lançar erro ao avaliar desempenho de um registro inexistente")
    void deveFalharQuandoRegistroNaoExistir() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.avaliarDesempenhoDiario(99L));
        verify(metasClient, never()).buscarMetaDoUsuario(any());
    }
}