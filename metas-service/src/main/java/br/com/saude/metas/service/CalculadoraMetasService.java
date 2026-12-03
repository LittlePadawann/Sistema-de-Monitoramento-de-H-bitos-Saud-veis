package br.com.saude.metas.service;

import br.com.saude.metas.model.MetaUsuario;
import br.com.saude.metas.repository.MetaRepository;
import org.springframework.stereotype.Service;

@Service
public class CalculadoraMetasService {

    private final MetaRepository repository;

    public CalculadoraMetasService(MetaRepository repository) {
        this.repository = repository;
    }

    public MetaUsuario sugerirMetas(Long usuarioId, double peso, int idade) {
        if (peso <= 0 || idade <= 0) {
            throw new IllegalArgumentException("Peso e idade devem ser maiores que zero para calcular metas.");
        }
        // Regra de Negócio RN01: 35ml por kg
        int metaAguaMl = (int) (peso * 35);
        int metaSonoHoras = (idade < 18) ? 9 : 8;
        int metaTreinoMinutos = 30;

        MetaUsuario meta = repository.findByUsuarioId(usuarioId)
                .orElse(new MetaUsuario());
        meta.setUsuarioId(usuarioId);
        meta.setMetaAguaMl(metaAguaMl);
        meta.setMetaSonoHoras(metaSonoHoras);
        meta.setMetaTreinoMinutos(metaTreinoMinutos);

        return repository.save(meta);
    }

    public MetaUsuario recalcularMetas(Long usuarioId, double novoPeso) {
        if (novoPeso <= 0) {
            throw new IllegalArgumentException("O novo peso deve ser maior que zero.");
        }
        MetaUsuario meta = buscarPorUsuarioId(usuarioId);
        meta.setMetaAguaMl((int) (novoPeso * 35));
        return repository.save(meta);
    }

    public MetaUsuario buscarPorUsuarioId(Long usuarioId) {
        return repository.findByUsuarioId(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Metas não encontradas para o usuário informado."));
    }
}