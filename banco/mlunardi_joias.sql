CREATE DATABASE mlunardi_joias;
USE mlunardi_joias;

DROP TABLE IF EXISTS administrador;
CREATE TABLE IF NOT EXISTS administrador (
  id_administrador int NOT NULL AUTO_INCREMENT,
  nome varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  login varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  senha varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (id_administrador),
  UNIQUE KEY login (login)
);

CREATE TABLE cliente (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    contato VARCHAR(30),
    email VARCHAR(100),
    empresa VARCHAR(100),
    cpf VARCHAR(14) NOT NULL UNIQUE
);

CREATE TABLE banho (
    id_banho INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(10) NOT NULL UNIQUE,
    valor_por_grama DECIMAL(10,2) NOT NULL
);

CREATE TABLE produto (
    id_produto INT AUTO_INCREMENT PRIMARY KEY,
    codigo INT NOT NULL UNIQUE,
    fornecedor VARCHAR(100),
    nome VARCHAR(100) NOT NULL,
    peso DECIMAL(10,2) NOT NULL,
    quantidade INT NOT NULL,
    valor_bruto DECIMAL(10,2) NOT NULL,
    porcentagem_lucro DECIMAL(5,2) NOT NULL,
    id_banho INT NOT NULL,
    FOREIGN KEY (id_banho) REFERENCES banho(id_banho)
);

CREATE TABLE venda (
    id_venda INT AUTO_INCREMENT PRIMARY KEY,
    id_produto INT NOT NULL,
    id_cliente INT NOT NULL,
    quantidade INT NOT NULL DEFAULT 1,
    valor_venda DECIMAL(10,2) NOT NULL,
    parcelas INT NOT NULL DEFAULT 0,
    data_venda DATE NOT NULL,
    FOREIGN KEY (id_produto) REFERENCES produto(id_produto),
    FOREIGN KEY (id_cliente) REFERENCES cliente(id_cliente)
);


USE mlunardi_joias;
INSERT INTO banho (codigo, valor_por_grama) VALUES
('O7', 10),
('P5', 20),
('O3', 30);

-- Login do sistema: admin / 1234 (a senha fica gravada como SHA-256)
INSERT INTO administrador (nome, login, senha) VALUES
('Administrador', 'admin', SHA2('1234', 256));

INSERT INTO cliente (nome, contato, email, empresa, cpf) VALUES
('Luiza', '55999990001', 'luiza@gmail.com', 'Unimed', '11111111111'),
('Pablo', '55999990002', 'pablo@gmail.com', 'Bnet', '22222222222'),
('Marcio', '55999990003', 'marcio@gmail.com', 'Empresa 1', '33333333333'),
('Filipi', '55999990004', 'filipi@gmail.com', 'Empresa 2', '44444444444');

INSERT INTO produto
(codigo, fornecedor, nome, peso, quantidade, valor_bruto, porcentagem_lucro, id_banho)
VALUES
(1, 'Fornecedor 1', 'Pulseira de prata', 10, 10, 30, 100, 2),
(2, 'Fornecedor 2', 'Anel de prata', 20, 2, 12, 80, 2),
(3, 'Fornecedor 3', 'Gargantilha', 30, 30, 20, 90, 3),
(4, 'Fornecedor 4', 'Brinco de pérola', 40, 4, 8, 70, 1);

INSERT INTO venda
(id_produto, id_cliente, valor_venda, parcelas, data_venda)
VALUES
(1, 1, 100, 0, '2026-07-02'),
(2, 2, 200, 3, '2026-09-09'),
(3, 3, 300, 2, '2026-09-03'),
(4, 4, 400, 0, '2026-08-12');


USE mlunardi_joias;
CREATE VIEW view_estoque AS
SELECT
    produto.id_produto,
    produto.codigo,
    produto.fornecedor,
    produto.nome AS produto,
    banho.codigo AS banho,
    produto.peso,
    produto.quantidade,
    produto.valor_bruto,
    (produto.valor_bruto + (produto.peso * banho.valor_por_grama)) AS custo_total,
    (produto.valor_bruto + (produto.peso * banho.valor_por_grama)) *
    (1 + produto.porcentagem_lucro / 100) AS valor_final
FROM produto
JOIN banho ON produto.id_banho = banho.id_banho;

CREATE VIEW view_vendasdetalhadas AS
SELECT
    venda.id_venda,
    produto.codigo AS codigo_produto,
    produto.nome AS produto,
    cliente.nome AS cliente,
    cliente.contato,
    cliente.email,
    venda.quantidade,
    venda.valor_venda,
    venda.parcelas,
    venda.data_venda
FROM venda 
JOIN produto ON venda.id_produto = produto.id_produto
JOIN cliente ON venda.id_cliente = cliente.id_cliente;

CREATE VIEW view_produtos_baixoestoque AS
SELECT *
FROM view_estoque
WHERE quantidade <= 10;


-- Listar estoque com valores calculados
SELECT * FROM view_estoque;

-- Buscar produto pelo codigo
SELECT * FROM view_estoque
WHERE codigo = 1;

-- Listar produtos com baixo estoque
SELECT * FROM view_produtos_baixoestoque;

-- Listar todas as vendas
SELECT * FROM view_vendasdetalhadas;

-- Listar vendas de uma data especifica
SELECT * FROM view_vendasdetalhadas
WHERE data_venda = '2026-07-02';

-- Total vendido por cliente
SELECT
    cliente,
    SUM(valor_venda) AS total_gasto
FROM view_vendasdetalhadas
GROUP BY cliente;
