package br.com.devAlmeida.gastos_api.dtos;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GastoRequestDTO {

    private Double valor;
    private String descricao;
    private Long usuarioId;         // Apenas o ID de quem está gastando
    private String recebedorNome;   // Nome do local
    private String recebedorDocumento; // CPF/CNPJ para a nossa lógica de unicidade

}
