CREATE TABLE departamento (
    id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome  VARCHAR(80) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE cargo (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome          VARCHAR(80) NOT NULL,
    salario_base  DECIMAL(10,2) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE funcionario (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome             VARCHAR(120) NOT NULL,
    cpf              VARCHAR(14) NOT NULL UNIQUE,
    data_admissao    DATE NOT NULL,
    cargo_id         BIGINT NOT NULL,
    departamento_id  BIGINT NOT NULL,
    salario          DECIMAL(10,2) NOT NULL,
    ativo            BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_funcionario_cargo FOREIGN KEY (cargo_id) REFERENCES cargo(id),
    CONSTRAINT fk_funcionario_departamento FOREIGN KEY (departamento_id) REFERENCES departamento(id)
) ENGINE=InnoDB;

CREATE TABLE folha_pagamento (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    funcionario_id  BIGINT NOT NULL,
    mes_referencia  VARCHAR(7) NOT NULL,
    salario_bruto   DECIMAL(10,2) NOT NULL,
    desconto_inss   DECIMAL(10,2) NOT NULL,
    desconto_irrf   DECIMAL(10,2) NOT NULL,
    desconto_vt     DECIMAL(10,2) NOT NULL,
    beneficio_va    DECIMAL(10,2) NOT NULL,
    salario_liquido DECIMAL(10,2) NOT NULL,
    data_geracao    DATETIME(6) NOT NULL,
    CONSTRAINT fk_folha_funcionario FOREIGN KEY (funcionario_id) REFERENCES funcionario(id),
    CONSTRAINT uq_folha_funcionario_mes UNIQUE (funcionario_id, mes_referencia)
) ENGINE=InnoDB;

CREATE TABLE ausencia (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    funcionario_id  BIGINT NOT NULL,
    tipo            VARCHAR(20) NOT NULL,
    data_inicio     DATE NOT NULL,
    data_fim        DATE NOT NULL,
    observacao      VARCHAR(300),
    CONSTRAINT fk_ausencia_funcionario FOREIGN KEY (funcionario_id) REFERENCES funcionario(id),
    CONSTRAINT ck_ausencia_periodo CHECK (data_fim >= data_inicio)
) ENGINE=InnoDB;
