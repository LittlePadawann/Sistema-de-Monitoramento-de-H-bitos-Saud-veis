package br.com.saude.habitos.client;

import br.com.saude.habitos.dto.MetaDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class MetasClient {

    private final RestClient restClient;

    public MetasClient(@Value("${metas.service.url}") String metasUrl) {
        this.restClient = RestClient.builder().baseUrl(metasUrl).build();
    }

    public MetaDTO buscarMetaDoUsuario(Long usuarioId) {
        return restClient.get()
                .uri("/api/metas/usuario/{usuarioId}", usuarioId)
                .retrieve()
                .body(MetaDTO.class);
    }
}