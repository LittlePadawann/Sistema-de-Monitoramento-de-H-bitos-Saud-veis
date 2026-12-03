package br.com.saude.habitos.service;

import br.com.saude.habitos.client.MetasClient;
import br.com.saude.habitos.dto.MetaDTO;
import br.com.saude.habitos.model.RegistroHabitos;
import br.com.saude.habitos.repository.RegistroHabitosRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class HabitosService {

    private final RegistroHabitosRepository repository;
    private final MetasClient metasClient;

    public HabitosService(RegistroHabitosRepository repository, MetasClient metasClient) {
        this.repository = repository;
        this.metasClient = metasClient;
    }

    public RegistroHabitos salvarRegistro(RegistroHabitos registro) {
        if (registro.getQtdeAgua() < 0 || registro.getTempoTreino() < 0) {
            throw new IllegalArgumentException("Quantidade de água e tempo de treino não podem ser negativos.");
        }
        if (registro.getHorasSono() < 0 || registro.getHorasSono() > 24) {
            throw new IllegalArgumentException("Horas de sono devem estar entre 0 e 24.");
        }
        return repository.save(registro);
    }

    public List<RegistroHabitos> listarPorUsuario(Long usuarioId) {
        return repository.findByUsuarioId(usuarioId);
    }

    public Map<String, Object> avaliarDesempenhoDiario(Long registroId) {
        RegistroHabitos registro = repository.findById(registroId)
                .orElseThrow(() -> new IllegalArgumentException("Registro de hábito não encontrado."));

        MetaDTO meta = metasClient.buscarMetaDoUsuario(registro.getUsuarioId());
        if (meta == null || meta.metaAguaMl() <= 0) {
            throw new IllegalStateException("Não foi possível obter uma meta válida do serviço de Metas.");
        }

        double progressoAgua = Math.round(((double) registro.getQtdeAgua() / meta.metaAguaMl()) * 1000.0) / 10.0;
        boolean metaAguaAtingida = registro.getQtdeAgua() >= meta.metaAguaMl();

        String dicaSono = (registro.getHorasSono() < 7.0)
                ? "Dica: Evite telas 1h antes de dormir para melhorar suas " + registro.getHorasSono() + "h de sono."
                : "Ótimo descanso! Suas horas de sono estão dentro do recomendado.";

        Map<String, Object> avaliacao = new LinkedHashMap<>();
        avaliacao.put("usuarioId", registro.getUsuarioId());
        avaliacao.put("aguaConsumidaMl", registro.getQtdeAgua());
        avaliacao.put("metaAguaMl", meta.metaAguaMl());
        avaliacao.put("progressoHidratacaoPercentual", progressoAgua);
        avaliacao.put("metaAguaAtingida", metaAguaAtingida);
        avaliacao.put("dicaHigieneSono", dicaSono);
        return avaliacao;
    }
}