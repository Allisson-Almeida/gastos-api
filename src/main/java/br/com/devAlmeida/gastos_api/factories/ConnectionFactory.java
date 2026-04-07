package br.com.devAlmeida.gastos_api.factories;

import java.sql.Connection;
import java.sql.DriverManager;

public class ConnectionFactory {

    /*
        Método para gerar e retornar uma conexão
        com um banco de dados PostgreSQL
     */

    public Connection getConnection() throws Exception{

        //Variáveis
        var host = "jdbc:postgresql://localhost:5432/gastos_db";
        var user = "postgres";
        var pass = "A_@lm3id488";

        // Abrindo e retornando a conexão com o banco
        return DriverManager.getConnection(host,user,pass);
    }

}
