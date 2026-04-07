-- Primeiro, limpamos as tabelas se elas já existirem (útil para testes)
DROP TABLE IF EXISTS tb_gasto;
DROP TABLE IF EXISTS tb_recebedor;


-- Tabela independente tb_recebedor
CREATE TABLE tb_recebedor (
                              id BIGSERIAL PRIMARY KEY, -- O BIGSERIAL equivale ao Long com auto-incremento
                              nome VARCHAR(100) NOT NULL
);


-- Tabela que depende do recebedor tb_gasto
CREATE TABLE tb_gasto (
                          id BIGSERIAL PRIMARY KEY,
                          data_hora TIMESTAMP NOT NULL, -- Para o LocalDateTime
                          valor DECIMAL(10, 2) NOT NULL, -- Precisão financeira
                          descricao TEXT,
                          recebedor_id BIGINT NOT NULL, -- O "elo" com o Recebedor

    -- Definindo a Chave Estrangeira (Constraint) -> -- A "ponte" entre as duas tabelas
                          CONSTRAINT fk_gasto_recebedor
                              FOREIGN KEY (recebedor_id)
                                  REFERENCES tb_recebedor (id)
);