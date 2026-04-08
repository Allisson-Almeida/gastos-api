package br.com.devAlmeida.gastos_api.controllers;

import br.com.devAlmeida.gastos_api.dtos.GastoRequestDTO;
import br.com.devAlmeida.gastos_api.entities.Gasto;
import br.com.devAlmeida.gastos_api.repositories.GastoRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/v1/gastos")
public class GastoController {

    /*
        Método para retornar na API a consulta de gastos

     */

    @GetMapping
    public List<Gasto> getAll() throws Exception{

        //instanciando a classe do repósitorio
        var repo = new GastoRepository();

        //retornar os dados da consulta
        return repo.consultar();
    }

    @PostMapping
    public void post(@RequestBody GastoRequestDTO dto) throws Exception {
        var repository = new GastoRepository();

        // Convertendo o DTO para a Entity Gasto antes de mandar para o banco
        repository.cadastrar(dto);
    }

}
