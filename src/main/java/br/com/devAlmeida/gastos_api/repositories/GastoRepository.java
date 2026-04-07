package br.com.devAlmeida.gastos_api.repositories;

import br.com.devAlmeida.gastos_api.entities.Gasto;
import br.com.devAlmeida.gastos_api.entities.Recebedor;
import br.com.devAlmeida.gastos_api.factories.ConnectionFactory;

import java.util.ArrayList;
import java.util.List;

public class GastoRepository {

    // Atributo
    private ConnectionFactory factory = new ConnectionFactory();

    /*
        Método para consultar todos os gastos cadastrados
     */

    public List<Gasto> consultar() throws Exception{

        // Escrevendo a consulta que será executada no banco de dados

        var sql = """
        SELECT 
            g.id AS gasto_id, 
            g.data_hora, 
            g.valor, 
            g.descricao, 
            r.id AS recebedor_id, 
            r.nome AS recebedor_nome
        FROM tb_gasto g
        INNER JOIN tb_recebedor r ON g.recebedor_id = r.id
        ORDER BY g.data_hora DESC""";


        //Abrindo conexão com o banco de dados
        var connection = factory.getConnection();

        // Executando o comando SQL para consultar os gastos da tabela do banco
        var statement = connection.prepareStatement(sql);
        var result = statement.executeQuery();

        //criando uma lista de gastos(Collection)
        var lista = new ArrayList<Gasto>();

        while (result.next()){
            //Lendo cada registro obtido da consulta

            //Criando um objeto da classe Gasto
            var gasto = new Gasto();

            //Ler dados do gasto obtido no banco
            gasto.setId(result.getLong("gasto_id"));
            gasto.setValor(result.getDouble("valor"));
            gasto.setDescricao(result.getString("descricao"));

            // Convertendo o Timestamp do Postgres para o LocalDateTime do Java
            gasto.setData(result.getTimestamp("data_hora").toLocalDateTime());

            // --------------- Vinculando o Recebedor ao Gasto ------------------------------

            //Instanciando a classe Recebedor
            var recebedor = new Recebedor();
            recebedor.setId(result.getLong("recebedor_id"));
            recebedor.setNome(result.getString("recebedor_nome"));

            // Vincula o recebedor ao gasto
            gasto.setRecebedor(recebedor);

            // Guarda na lista
            lista.add(gasto);

        }

        // Fechando a conexão com o banco de dados
        connection.close();

        return lista;

    }

}
