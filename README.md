# Board API (Java, Spring Boot, Liquibase)

Uma API simples ao estilo "board" (kanban), com colunas e cartões, parecida com projetos da DIO.

## Tecnologias
- Java 17
- Spring Boot 3 (Web, Data JPA)
- Liquibase
- H2 (default) e perfil Postgres de exemplo
- Gradle Kotlin DSL

## Como rodar (H2 em memória)
```bash
./gradlew bootRun
# ou
./gradlew build && java -jar build/libs/board-0.0.1-SNAPSHOT.jar
```

## Endpoints principais
- `GET /api/columns` – lista as colunas com seus cartões (ordenados por `position`).
- `POST /api/columns` – cria coluna. Body: `{ "name": "Backlog", "position": 4 }` (position opcional).
- `POST /api/cards` – cria cartão. Body: `{ "columnId": "<uuid>", "title": "...", "description": "...", "position": 1 }` (position opcional).
- `PATCH /api/cards/{id}` – atualiza título/descrição. Body: `{ "title": "...", "description": "..." }`.
- `PATCH /api/cards/{id}/move` – move cartão. Body: `{ "targetColumnId": "<uuid>", "targetPosition": 2 }` (targetPosition opcional = final da coluna).
- `DELETE /api/cards/{id}` – remove cartão e compensa ordenação da coluna.

## Banco
- Liquibase cria as tabelas `board_column` e `card`. Há um seed com 3 colunas (To Do, Doing, Done) e 1 card de exemplo.
- Para usar Postgres, inicie com o profile:
```bash
SPRING_PROFILES_ACTIVE=postgres ./gradlew bootRun
```
e ajuste `spring.datasource` no `application.yml`.

## Teste rápido (curl)
```bash
curl http://localhost:8080/api/columns

# criar coluna
curl -X POST http://localhost:8080/api/columns -H "Content-Type: application/json" -d '{"name":"Review"}'

# criar card na coluna "To Do"
curl -X POST http://localhost:8080/api/cards -H "Content-Type: application/json" -d '{"columnId":"00000000-0000-0000-0000-000000000001","title":"Nova tarefa"}'

# mover card
curl -X PATCH http://localhost:8080/api/cards/10000000-0000-0000-0000-000000000001/move -H "Content-Type: application/json" -d '{"targetColumnId":"00000000-0000-0000-0000-000000000002","targetPosition":1}'
```

## Observações
- O projeto não inclui o *Gradle Wrapper*; se necessário, gere com `gradle wrapper`.
- Esse é um esqueleto funcional e simples, ideal para expandir com autenticação, validação, DTOs de resposta, testes, etc.
