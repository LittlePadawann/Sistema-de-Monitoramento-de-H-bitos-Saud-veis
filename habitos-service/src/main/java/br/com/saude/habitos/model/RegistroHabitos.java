package br.com.saude.habitos.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "registros_habitos")
public class RegistroHabitos {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long usuarioId;
    private LocalDateTime dataHora;
    private int qtdeAgua;
    private double horasSono;
    private int tempoTreino;
    private String estadoHumor;

    public RegistroHabitos() {
        this.dataHora = LocalDateTime.now();
    }

    public RegistroHabitos(Long usuarioId, int qtdeAgua, double horasSono, int tempoTreino, String estadoHumor) {
        this.usuarioId = usuarioId;
        this.dataHora = LocalDateTime.now();
        this.qtdeAgua = qtdeAgua;
        this.horasSono = horasSono;
        this.tempoTreino = tempoTreino;
        this.estadoHumor = estadoHumor;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
    public int getQtdeAgua() { return qtdeAgua; }
    public void setQtdeAgua(int qtdeAgua) { this.qtdeAgua = qtdeAgua; }
    public double getHorasSono() { return horasSono; }
    public void setHorasSono(double horasSono) { this.horasSono = horasSono; }
    public int getTempoTreino() { return tempoTreino; }
    public void setTempoTreino(int tempoTreino) { this.tempoTreino = tempoTreino; }
    public String getEstadoHumor() { return estadoHumor; }
    public void setEstadoHumor(String estadoHumor) { this.estadoHumor = estadoHumor; }
}