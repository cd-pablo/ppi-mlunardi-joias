CREATE DATABASE IF NOT EXISTS mlunardi_joias
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE mlunardi_joias;

CREATE TABLE IF NOT EXISTS administrador (
  id_administrador INT NOT NULL AUTO_INCREMENT,
  nome VARCHAR(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  login VARCHAR(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  senha VARCHAR(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (id_administrador),
  UNIQUE KEY login (login)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS cliente (
  id_cliente INT AUTO_INCREMENT PRIMARY KEY,
  nome VARCHAR(100) NOT NULL,
  contato VARCHAR(30),
  email VARCHAR(100),
  empresa VARCHAR(100),
  cpf VARCHAR(14) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS banho (
  id_banho INT AUTO_INCREMENT PRIMARY KEY,
  codigo VARCHAR(10) NOT NULL UNIQUE,
  valor_por_grama DECIMAL(10,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS produto (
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS venda (
  id_venda INT AUTO_INCREMENT PRIMARY KEY,
  id_produto INT NOT NULL,
  id_cliente INT NOT NULL,
  quantidade INT NOT NULL DEFAULT 1,
  valor_venda DECIMAL(10,2) NOT NULL,
  parcelas INT NOT NULL DEFAULT 0,
  data_venda DATE NOT NULL,
  FOREIGN KEY (id_produto) REFERENCES produto(id_produto),
  FOREIGN KEY (id_cliente) REFERENCES cliente(id_cliente)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO banho (codigo, valor_por_grama) VALUES
  ('P5', 0.00),
  ('O3', 0.00),
  ('O7', 0.00);