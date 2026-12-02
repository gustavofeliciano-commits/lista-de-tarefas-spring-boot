# Lista de Tarefas

Projeto da faculdade para cadastrar, listar, editar, concluir, reabrir e excluir tarefas. A API REST e a tela Thymeleaf usam o mesmo serviço e o mesmo banco de dados H2 em memória. As tarefas são apagadas ao encerrar a aplicação.

## Como rodar

Instale o JDK 17 ou 21 e abra o terminal na pasta que contém o `pom.xml`. Na primeira execução, o Maven Wrapper baixa o Maven e as dependências.

No Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

No Linux ou macOS:

```sh
sh ./mvnw spring-boot:run
```

| Endereço local | O que abre |
| --- | --- |
| [localhost:8080/tarefas](http://localhost:8080/tarefas) | Tela para gerenciar as tarefas |
| [localhost:8080/api/tarefas](http://localhost:8080/api/tarefas) | Lista em JSON |
| [localhost:8080/h2-console](http://localhost:8080/h2-console) | Console do H2 |

No console H2, use `jdbc:h2:mem:testdb`, usuário `sa` e deixe a senha vazia. Depois execute `SELECT * FROM TB_TAREFAS;`.

## Teste da API no YARC

Use `http://localhost:8080` antes das rotas da tabela. Nas requisições com corpo, use o cabeçalho `Content-Type: application/json`.

| Método e rota | Corpo de exemplo | Resposta esperada |
| --- | --- | --- |
| `GET /api/tarefas` | — | `200` com a lista |
| `POST /api/tarefas` | `{"descricao":"Estudar Spring Boot"}` | `201`, com ID gerado e `concluida: false` |
| `GET /api/tarefas/{id}` | — | `200` com a tarefa |
| `PUT /api/tarefas/{id}` | `{"descricao":"Revisar API REST","concluida":true}` | `200` com a tarefa atualizada |
| `PATCH /api/tarefas/{id}/alternar` | — | `200` com o status invertido |
| `DELETE /api/tarefas/{id}` | — | `204` |

Use o ID retornado no cadastro nas outras requisições. Se o ID não existir, a API responde `404`. Uma descrição vazia retorna `400`.

Para executar o teste de integração, use `.\mvnw.cmd test` no Windows ou `sh ./mvnw test` no Linux ou macOS.

[Roteiro da atividade](https://ricardotecpro.github.io/portal_jekyll/catalogo-projetos/fullstack-tarefas-01-spring-api/index.html)
