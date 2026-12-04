-- =====================================================================
-- MecâniQA API - Script do banco de dados (MySQL 8)
-- DDL: criação do banco e das tabelas | DML: carga inicial
-- Execução: mysql -u root -p < database/mecaniqa.sql
-- =====================================================================

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS mecaniqa
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE mecaniqa;

DROP TABLE IF EXISTS peca;
DROP TABLE IF EXISTS servico;

-- ---------------------------------------------------------------------
-- DDL
-- ---------------------------------------------------------------------
CREATE TABLE peca (
    codigo              BIGINT        NOT NULL AUTO_INCREMENT,
    codigo_barras       VARCHAR(14)   NOT NULL,
    fornecedor          VARCHAR(120)  NOT NULL,
    quantidade_estoque  INT           NOT NULL DEFAULT 0,
    preco_custo         DECIMAL(10,2) NOT NULL,
    preco_venda         DECIMAL(10,2) NOT NULL,
    data_cadastro       DATETIME      NOT NULL,
    ultima_atualizacao  DATETIME      NOT NULL,
    tamanho             VARCHAR(30),
    cor                 VARCHAR(30),
    categoria           VARCHAR(20)   NOT NULL,
    CONSTRAINT pk_peca PRIMARY KEY (codigo),
    CONSTRAINT uk_peca_codigo_barras UNIQUE (codigo_barras),
    CONSTRAINT ck_peca_estoque CHECK (quantidade_estoque >= 0),
    CONSTRAINT ck_peca_precos CHECK (preco_custo > 0 AND preco_venda >= preco_custo),
    CONSTRAINT ck_peca_categoria CHECK (categoria IN
        ('MOTOR', 'SUSPENSAO', 'FREIOS', 'ELETRICA', 'ACESSORIOS'))
) ENGINE = InnoDB;

CREATE TABLE servico (
    codigo                  BIGINT        NOT NULL AUTO_INCREMENT,
    nome                    VARCHAR(100)  NOT NULL,
    tempo_estimado_minutos  INT           NOT NULL,
    custo                   DECIMAL(10,2) NOT NULL,
    data_criacao            DATETIME      NOT NULL,
    ultima_atualizacao      DATETIME      NOT NULL,
    CONSTRAINT pk_servico PRIMARY KEY (codigo),
    CONSTRAINT ck_servico_tempo CHECK (tempo_estimado_minutos > 0),
    CONSTRAINT ck_servico_custo CHECK (custo >= 0)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- DML (carga inicial)
-- ---------------------------------------------------------------------
INSERT INTO peca (codigo_barras, fornecedor, quantidade_estoque, preco_custo, preco_venda,
                  data_cadastro, ultima_atualizacao, tamanho, cor, categoria)
VALUES ('7891234567895', 'Bosch',     20,  45.90,  79.90, NOW(), NOW(), 'Padrão', 'Preto',    'FREIOS'),
       ('7899876543210', 'Monroe',     8, 210.00, 329.00, NOW(), NOW(), 'Dianteiro', NULL,    'SUSPENSAO'),
       ('7895551234567', 'NGK',       50,  18.50,  34.90, NOW(), NOW(), NULL,     NULL,       'MOTOR');

INSERT INTO servico (nome, tempo_estimado_minutos, custo, data_criacao, ultima_atualizacao)
VALUES ('Troca de óleo e filtro',        40,  120.00, NOW(), NOW()),
       ('Alinhamento e balanceamento',   60,  150.00, NOW(), NOW()),
       ('Revisão do sistema de freios', 120,  280.00, NOW(), NOW());
