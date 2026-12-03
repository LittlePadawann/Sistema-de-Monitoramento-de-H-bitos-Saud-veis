package br.com.saude.usuarios.service;

import br.com.saude.usuarios.model.Usuario;
import br.com.saude.usuarios.repository.UsuarioRepository;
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
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repository;

    @InjectMocks
    private UsuarioService service;

    @Test
    @DisplayName("1. Deve criar usuário com sucesso quando dados forem válidos")
    void deveCriarUsuarioComDadosValidos() {
        Usuario rafael = new Usuario("Rafael", "rafael@email.com", "senha123", 85.0, 20);
        when(repository.save(any(Usuario.class))).thenReturn(rafael);

        Usuario salvo = service.criarUsuario(rafael);

        assertNotNull(salvo);
        assertEquals("Rafael", salvo.getNome());
        assertEquals(85.0, salvo.getPeso());
        verify(repository, times(1)).save(rafael);
    }

    @Test
    @DisplayName("2. Deve rejeitar criação de usuário com peso inválido ou negativo")
    void deveRejeitarUsuarioComPesoInvalido() {
        Usuario invalido = new Usuario("Rafael", "rafael@email.com", "senha123", -10.0, 20);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> service.criarUsuario(invalido));

        assertEquals("Peso e idade devem ser maiores que zero.", exception.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("3. Deve autenticar login corretamente com credenciais válidas e rejeitar senha incorreta")
    void deveValidarCredenciaisDeLoginCorretamente() {
        Usuario rafael = new Usuario("Rafael", "rafael@email.com", "senha123", 85.0, 20);
        when(repository.findByEmail("rafael@email.com")).thenReturn(Optional.of(rafael));

        assertTrue(service.fazerLogin("rafael@email.com", "senha123"));
        assertFalse(service.fazerLogin("rafael@email.com", "senhaErrada"));
    }

    @Test
    @DisplayName("4. Deve atualizar peso e idade no perfil do usuário com sucesso")
    void deveAtualizarPerfilComSucesso() {
        Usuario existente = new Usuario("Rafael", "rafael@email.com", "senha123", 85.0, 20);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));

        Usuario atualizado = service.editarPerfilMetas(1L, 80.0, 21);

        assertEquals(80.0, atualizado.getPeso());
        assertEquals(21, atualizado.getIdade());
    }
}