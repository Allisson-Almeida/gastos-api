-- 1. Limpeza total para garantir consistência
DROP TABLE IF EXISTS tb_gasto CASCADE;
DROP TABLE IF EXISTS tb_recebedor CASCADE;
DROP TABLE IF EXISTS tb_usuario CASCADE;

-- 2. Tabela de Usuários (Quem gasta)
CREATE TABLE tb_usuario (
                            id SERIAL PRIMARY KEY,
                            nome VARCHAR(100) NOT NULL,
                            email VARCHAR(100) UNIQUE NOT NULL
);

-- 3. Tabela de Recebedores (Para quem pagamos)
CREATE TABLE tb_recebedor (
                              id SERIAL PRIMARY KEY,
                              nome VARCHAR(150) NOT NULL,
                              documento VARCHAR(14) UNIQUE NOT NULL
);

-- 4. Tabela de Gastos (O elo entre Usuário e Recebedor)
CREATE TABLE tb_gasto (
                          id SERIAL PRIMARY KEY,
                          valor DECIMAL(10,2) NOT NULL,
                          descricao TEXT,
                          data_hora TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                          usuario_id INTEGER NOT NULL,
                          recebedor_id INTEGER NOT NULL,

    -- Chaves Estrangeiras
                          CONSTRAINT fk_gasto_usuario
                              FOREIGN KEY (usuario_id) REFERENCES tb_usuario(id) ON DELETE CASCADE,
                          CONSTRAINT fk_gasto_recebedor
                              FOREIGN KEY (recebedor_id) REFERENCES tb_recebedor(id) ON DELETE CASCADE
);

-- 5. Inserindo dados iniciais para teste
INSERT INTO tb_usuario (nome, email) VALUES ('Allison', 'allison@email.com');
INSERT INTO tb_usuario (nome, email) VALUES ('Esposa', 'esposa@email.com');