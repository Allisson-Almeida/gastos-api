package br.com.devAlmeida.gastos_api.entities;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
public class Gasto {

    // Atributos
    private Long id;
    private LocalDateTime data;
    private Double valor;
    private String descricao;
    private Recebedor recebedor;
}
