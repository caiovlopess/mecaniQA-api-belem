# mecaniQA-api

API REST da MecâniQA (Spring Boot) na disciplina de Desenvolvimento Web Orientado a Objetos da Unex.

## OAT 3 — Persistindo os meus Dados

Persistência em **MySQL** com **JDBC nativo** (sem ORM, JPA ou Hibernate) e queries SQL escritas manualmente.

| Camada | Pacote | Responsabilidade |
| :--- | :--- | :--- |
| Controller | `api.controller` | Recebe DTOs, chama o Service e devolve o Status HTTP (try/catch manual) |
| Service | `api.service` | Regras de negócio, validações e cálculos; única camada que usa os repositórios |
| Repository | `api.repository` | `Repository<T, ID>` genérica + `PecaRepository` e `ServicoRepository` com `PreparedStatement` |
| Mapper | `api.mapper` | Converte cada linha do `ResultSet` em objeto de modelo |
| Exceções | `api.exception` | `PecaNaoEncontradaException`, `ServicoNaoEncontradoException`, `DadosInvalidosException`, `CodigoBarrasDuplicadoException`, `PersistenciaException` |
| Modelo | `model` | `Peca`, `Servico`, `CategoriaPeca` |

Script do banco (DDL + DML): [`database/mecaniqa.sql`](database/mecaniqa.sql)

### Como executar

```bash
docker compose up -d          # MySQL 8.4 com o script já aplicado
./gradlew bootRun             # API em http://localhost:8080
```

Sem Docker: `mysql -u root -p < database/mecaniqa.sql` e ajuste `DB_URL`, `DB_USUARIO` e `DB_SENHA` (variáveis de ambiente) se necessário.

### Endpoints

| Verbo | Rota | Sucesso | Erros |
| :--- | :--- | :--- | :--- |
| POST | `/pecas` | 201 | 400, 409 |
| GET | `/pecas` | 200 | — |
| GET | `/pecas/{codigo}` | 200 | 404 |
| PUT | `/pecas/{codigo}` | 200 | 400, 404, 409 |
| DELETE | `/pecas/{codigo}` | 204 | 404 |
| POST | `/servicos` | 201 | 400 |
| GET | `/servicos` | 200 | — |
| GET | `/servicos/{codigo}` | 200 | 404 |
| PUT | `/servicos/{codigo}` | 200 | 400, 404 |
| DELETE | `/servicos/{codigo}` | 204 | 404 |

Falhas de acesso ao banco retornam 500.
