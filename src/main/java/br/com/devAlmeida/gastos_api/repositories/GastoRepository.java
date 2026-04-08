package br.com.devAlmeida.gastos_api.repositories;

import br.com.devAlmeida.gastos_api.dtos.GastoRequestDTO;
import br.com.devAlmeida.gastos_api.entities.Gasto;
import br.com.devAlmeida.gastos_api.entities.Recebedor;
import br.com.devAlmeida.gastos_api.entities.Usuario;
import br.com.devAlmeida.gastos_api.factories.ConnectionFactory;

import java.sql.Timestamp;
import java.time.LocalDateTime;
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
                r.nome AS recebedor_nome,
                r.documento AS recebedor_doc,
                u.id AS usuario_id,
                u.nome AS usuario_nome,
                u.email AS usuario_email
            FROM tb_gasto g
            INNER JOIN tb_recebedor r ON g.recebedor_id = r.id
            INNER JOIN tb_usuario u ON g.usuario_id = u.id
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
            gasto.setDataHora(result.getTimestamp("data_hora").toLocalDateTime());

            // --------------- Vinculando o Recebedor ao Gasto ------------------------------

            //Instanciando a classe Recebedor
            var recebedor = new Recebedor();
            recebedor.setId(result.getLong("recebedor_id"));
            recebedor.setNome(result.getString("recebedor_nome"));
            recebedor.setDocumento(result.getString("recebedor_doc"));
            // Vincula o recebedor ao gasto
            gasto.setRecebedor(recebedor);

            // --- Usuário (Resolvendo o null do objeto usuário) ---
            var usuario = new Usuario();
            usuario.setId(result.getLong("usuario_id"));
            usuario.setNome(result.getString("usuario_nome"));
            usuario.setEmail(result.getString("usuario_email"));
            gasto.setUsuario(usuario); // <--- Vinculando o dono do gasto

            // Guarda na lista
            lista.add(gasto);

        }

        // Fechando a conexão com o banco de dados
        connection.close();
        return lista;
    }


    /*
        Método para cadastrar um gasto
     */


    public void cadastrar(GastoRequestDTO dto) throws Exception {

        // 1. Criamos a entidade Recebedor a partir dos dados do DTO
        var recebedor = new Recebedor();
        recebedor.setNome(dto.getRecebedorNome());
        recebedor.setDocumento(dto.getRecebedorDocumento());

        // 2. Resolvemos o ID do recebedor (sua lógica inteligente de busca/criação)
        var recebedorId = buscarOuCriarRecebedor(recebedor);

        // 3. SQL de inserção (Exatamente como você já fez)
        var sql = """
        INSERT INTO tb_gasto (valor, descricao, data_hora, usuario_id, recebedor_id) 
        VALUES (?, ?, ?, ?, ?)
    """;

        try (var connection = factory.getConnection();
             var statement = connection.prepareStatement(sql)) {

            statement.setDouble(1, dto.getValor());
            statement.setString(2, dto.getDescricao());
            statement.setTimestamp(3, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now()));
            statement.setLong(4, dto.getUsuarioId()); // Pegando direto do DTO
            statement.setLong(5, recebedorId);

            statement.executeUpdate();
        }
    }


    /*
        Método Verifica se o documento existe ou cria um novo
     */
    private Long buscarOuCriarRecebedor(Recebedor recebedor) throws Exception {
        var connection = factory.getConnection();

        // 1. Normalização dos dados
        var documentoLimpo = recebedor.getDocumento().replaceAll("\\D", ""); // Remove . - /
        var nomeNormalizado = recebedor.getNome().toUpperCase().trim();     // TUDO MAIÚSCULO e sem espaços sobrando

        // 2. Busca (Pelo documento, que é infalível)
        var sqlBusca = "SELECT id FROM tb_recebedor WHERE documento = ?";
        var stmtBusca = connection.prepareStatement(sqlBusca);
        stmtBusca.setString(1, documentoLimpo);
        var rs = stmtBusca.executeQuery();

        if (rs.next()) {
            var id = rs.getLong("id");
            connection.close();
            return id;
        }

        // 3. Cadastro (Usando os dados já limpinhos)
        var sqlInsert = "INSERT INTO tb_recebedor (nome, documento) VALUES (?, ?) RETURNING id";
        var stmtInsert = connection.prepareStatement(sqlInsert);
        stmtInsert.setString(1, nomeNormalizado); // <--- Aqui entra o nome em CAIXA ALTA
        stmtInsert.setString(2, documentoLimpo);

        var rsInsert = stmtInsert.executeQuery();
        rsInsert.next();
        var novoId = rsInsert.getLong("id");

        connection.close();
        return novoId;
    }

}
