-- Dados fictícios para demonstração (CPFs inventados).
INSERT INTO departamento (nome) VALUES ('Tecnologia'), ('Marketing'), ('Financeiro'), ('Recursos Humanos');

INSERT INTO cargo (nome, salario_base) VALUES
    ('Desenvolvedor Jr', 3200.00),
    ('Desenvolvedor Pleno', 5500.00),
    ('Analista de Marketing', 3800.00),
    ('Analista Financeiro', 4200.00),
    ('Assistente de RH', 2600.00);

INSERT INTO funcionario (nome, cpf, data_admissao, cargo_id, departamento_id, salario, ativo) VALUES
    ('Camila Torres',  '900.100.001-01', '2024-03-04', 1, 1, 3200.00, TRUE),
    ('Rafael Mendes',  '900.100.002-02', '2022-08-15', 2, 1, 5500.00, TRUE),
    ('Larissa Prado',  '900.100.003-03', '2023-01-09', 3, 2, 3800.00, TRUE),
    ('Eduardo Nunes',  '900.100.004-04', '2021-06-21', 4, 3, 4200.00, TRUE),
    ('Patrícia Gomes', '900.100.005-05', '2025-02-03', 5, 4, 2600.00, TRUE),
    ('Marcos Vieira',  '900.100.006-06', '2020-11-30', 1, 1, 3200.00, FALSE);
