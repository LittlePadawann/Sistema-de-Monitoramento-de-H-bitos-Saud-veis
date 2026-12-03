package br.com.saude.metas.model;

import jakarta.persistence.*;

@Entity
@Table(name = "metas")
public class MetaUsuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private Long usuarioId;
    private int metaAguaMl;
    private int metaSonoHoras;
    private int metaTreinoMinutos;

    public MetaUsuario() {}

    public MetaUsuario(Long usuarioId, int metaAguaMl, int metaSonoHoras, int metaTreinoMinutos) {
        this.usuarioId = usuarioId;
        this.metaAguaMl = metaAguaMl;
        this.metaSonoHoras = metaSonoHoras;
        this.metaTreinoMinutos = metaTreinoMinutos;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public int getMetaAguaMl() { return metaAguaMl; }
    public void setMetaAguaMl(int metaAguaMl) { this.metaAguaMl = metaAguaMl; }
    public int getMetaSonoHoras() { return metaSonoHoras; }
    public void setMetaSonoHoras(int metaSonoHoras) { this.metaSonoHoras = metaSonoHoras; }
    public int getMetaTreinoMinutos() { return metaTreinoMinutos; }
    public void setMetaTreinoMinutos(int metaTreinoMinutos) { this.metaTreinoMinutos = metaTreinoMinutos; }
}