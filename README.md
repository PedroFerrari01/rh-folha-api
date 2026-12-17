# RH Folha API

[![CI](https://github.com/PedroFerrari01/rh-folha-api/actions/workflows/ci.yml/badge.svg)](https://github.com/PedroFerrari01/rh-folha-api/actions/workflows/ci.yml)

API REST de RH e folha de pagamento, em **Java 25 + Spring Boot 4 + MySQL**, com autenticação **JWT**, documentação **Swagger** e testes de integração contra um MySQL real (**Testcontainers**).

É a evolução do [RH Folha desktop](https://github.com/PedroFerrari01/Rh-Folha) (Swing + JDBC): o mesmo domínio e o mesmo cálculo de INSS/IRRF, agora como serviço HTTP.

## O que faz

- Departamentos, cargos e funcionários (desativar não apaga o histórico)
- Férias, atestados e faltas, com a contagem de dias
- **Folha do mês em lote**: INSS progressivo por faixa, IRRF com parcela a deduzir sobre a base pós-INSS, desconto de VT (6%) e vale-alimentação somado ao líquido
- Regras: não gera duas folhas do mesmo funcionário no mesmo mês (aplicação **e** constraint única no banco) e não inclui quem foi admitido depois do mês
- Relatórios: funcionários ativos e custo da folha por departamento
- Erros padronizados (RFC 9457 / `ProblemDetail`), validação de entrada e paginação

## Como rodar

Precisa de Docker. Copie `.env.example` para `.env`, troque as senhas e suba:

```bash
docker compose up --build
```

Swagger: <http://localhost:8080/swagger-ui.html>

```bash
# 1. login (usuário e senha são os do seu .env)
curl -s -X POST localhost:8080/api/auth/login -H "Content-Type: application/json" \
     -d '{"usuario":"rh","senha":"SUA_SENHA_DO_RH"}'

# 2. gerar a folha de um mês, com vale-alimentação de R$ 600
curl -s -X POST localhost:8080/api/folhas -H "Authorization: Bearer $TOKEN" \
     -H "Content-Type: application/json" -d '{"mes":"2026-12","valeAlimentacao":600.00}'
```

O banco já nasce com 4 departamentos, 5 cargos e 6 funcionários fictícios (migração `V2`).

## Deploy (Render + MySQL gerenciado)

O `render.yaml` cria o serviço a partir do `Dockerfile`. O Render não tem MySQL no plano grátis, então o banco fica num MySQL gerenciado (por exemplo o plano gratuito da Aiven):

1. No MySQL, crie um banco e um usuário só para a API (o Flyway precisa criar as tabelas):
   ```sql
   CREATE DATABASE rh_folha CHARACTER SET utf8mb4;
   CREATE USER 'rhfolha_app'@'%' IDENTIFIED BY '<senha forte>';
   GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES ON rh_folha.* TO 'rhfolha_app'@'%';
   ```
2. No Render: **New → Blueprint**, escolha este repositório e preencha as variáveis que ele pedir
   (`DB_URL` no formato `jdbc:mysql://HOST:PORTA/rh_folha?sslMode=REQUIRED`, `DB_USUARIO`, `DB_SENHA`, `JWT_SEGREDO` com 32+ caracteres e os usuários e senhas de RH e de consulta).
3. No plano grátis o serviço dorme sem visitas; a primeira chamada depois disso leva cerca de um minuto.

## Segurança

- Login troca usuário e senha por um JWT (HS256) com validade configurável; senhas guardadas com BCrypt
- Dois papéis: **RH** (lê e escreve) e **CONSULTA** (só lê). Rota sem regra é negada
- Nenhuma senha nem o segredo do JWT têm valor padrão no código: tudo vem do ambiente, e a aplicação não sobe sem eles
- Resposta de login igual para "usuário inexistente" e "senha errada"
- CSRF desligado de propósito: API sem sessão nem cookie, o token vai no cabeçalho

## Estrutura

```
src/main/java/com/pedroferrari/rhfolha/
├── calculo/       CalculadoraFolha (INSS, IRRF, VT; só BigDecimal)
├── dominio/       entidades JPA
├── repositorio/   Spring Data JPA
├── servico/       regras de negócio
├── seguranca/     JWT, papéis, login
└── web/           controllers, DTOs (records) e tratamento de erros
src/main/resources/db/migration/   schema e dados de exemplo (Flyway)
```

O schema é do Flyway; o Hibernate roda em `ddl-auto=validate` só para conferir que as entidades batem com ele.

## Testes

```bash
./mvnw verify
```

- Unitários da `CalculadoraFolha`, com os valores de INSS/IRRF conferidos à mão
- Integração com a aplicação inteira e um **MySQL 8.4 real** em container: login e papéis, validação, conflitos (CPF repetido), paginação, geração da folha, relatórios
- O GitHub Actions roda tudo isso a cada push

## Próximos passos

- [ ] Deploy público (Render + banco gerenciado)
- [ ] Cálculo de férias e 13º
- [ ] Tabelas de INSS/IRRF por vigência, em vez de constantes
- [ ] Exportar holerite em PDF
