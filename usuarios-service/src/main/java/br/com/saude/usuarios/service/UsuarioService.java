package br.com.saude.usuarios.service;

import br.com.saude.usuarios.model.Usuario;
import br.com.saude.usuarios.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;

    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    public Usuario criarUsuario(Usuario usuario) {
        if (usuario.getPeso() <= 0 || usuario.getIdade() <= 0) {
            throw new IllegalArgumentException("Peso e idade devem ser maiores que zero.");
        }
        if (usuario.getEmail() == null || !usuario.getEmail().contains("@")) {
            throw new IllegalArgumentException("E-mail inválido.");
        }
        return repository.save(usuario);
    }

    public Usuario buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));
    }

    public boolean fazerLogin(String email, String senha) {
        return repository.findByEmail(email)
                .map(u -> u.getSenha().equals(senha))
                .orElse(false);
    }

    public Usuario editarPerfilMetas(Long id, double novoPeso, int novaIdade) {
        if (novoPeso <= 0 || novaIdade <= 0) {
            throw new IllegalArgumentException("Novos dados de peso e idade devem ser positivos.");
        }
        Usuario usuario = buscarPorId(id);
        usuario.setPeso(novoPeso);
        usuario.setIdade(novaIdade);
        return repository.save(usuario);
    }

    public void excluirConta(Long id) {
        Usuario usuario = buscarPorId(id);
        repository.delete(usuario);
    }
}