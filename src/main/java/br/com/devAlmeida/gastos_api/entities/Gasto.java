package br.com.devAlmeida.gastos_api.entities;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter @Setter
public class Gasto {
    private Long id;
    private Double valor;
    private String descricao;
    private LocalDateTime dataHora;
    private Usuario usuario;    // Relacionamento com Usuário
    private Recebedor recebedor; // Relacionamento com Recebedor
}
