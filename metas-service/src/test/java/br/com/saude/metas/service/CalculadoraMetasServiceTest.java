package br.com.saude.metas.service;

import br.com.saude.metas.model.MetaUsuario;
import br.com.saude.metas.repository.MetaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalculadoraMetasServiceTest {

    @Mock
    private MetaRepository repository;

    @InjectMocks
    private CalculadoraMetasService service;

    @Test
    @DisplayName("1. Deve calcular metas corretamente para adulto segundo a RN01 (35ml/kg e 8h de sono)")
    void deveSugerirMetasParaAdultoCorretamente() {
        when(repository.findByUsuarioId(1L)).thenReturn(Optional.empty());
        when(repository.save(any(MetaUsuario.class))).thenAnswer(i -> i.getArgument(0));

        MetaUsuario meta = service.sugerirMetas(1L, 85.0, 20);

        assertEquals(2975, meta.getMetaAguaMl());
        assertEquals(8, meta.getMetaSonoHoras());
        assertEquals(30, meta.getMetaTreinoMinutos());
    }

    @Test
    @DisplayName("2. Deve sugerir 9 horas de sono para usuário menor de 18 anos")
    void deveSugerirNoveHorasDeSonoParaMenorDeIdade() {
        when(repository.findByUsuarioId(2L)).thenReturn(Optional.empty());
        when(repository.save(any(MetaUsuario.class))).thenAnswer(i -> i.getArgument(0));

        MetaUsuario meta = service.sugerirMetas(2L, 60.0, 16);

        assertEquals(2100, meta.getMetaAguaMl());
        assertEquals(9, meta.getMetaSonoHoras());
    }

    @Test
    @DisplayName("3. Deve recalcular meta de água quando o usuário atualizar o peso")
    void deveRecalcularMetaAguaComNovoPeso() {
        MetaUsuario existente = new MetaUsuario(1L, 2975, 8, 30);
        when(repository.findByUsuarioId(1L)).thenReturn(Optional.of(existente));
        when(repository.save(any(MetaUsuario.class))).thenAnswer(i -> i.getArgument(0));

        MetaUsuario recalculada = service.recalcularMetas(1L, 80.0);

        assertEquals(2800, recalculada.getMetaAguaMl());
    }

    @Test
    @DisplayName("4. Deve rejeitar cálculo de metas quando peso ou idade forem inválidos")
    void deveRejeitarCalculoComPesoOuIdadeInvalidos() {
        assertThrows(IllegalArgumentException.class,
                () -> service.sugerirMetas(1L, 0.0, 20));

        verify(repository, never()).save(any());
    }
}