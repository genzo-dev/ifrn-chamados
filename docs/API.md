# Contrato REST do Sistema de Chamados v2

As requisições com corpo usam `Content-Type: application/json`. O cadastro e o login são públicos. A documentação é pública em requisições `GET` e `HEAD` para `/docs`, `/swagger-ui/**`, `/v3/api-docs`, `/v3/api-docs/swagger-config` e `/v3/api-docs.yaml`. As operações protegidas exigem `Authorization: Bearer <token>` e as permissões do perfil.

## Autenticação e técnicos

| Método e rota | Perfil | Corpo | Sucesso |
| --- | --- | --- | --- |
| `POST /auth/registrar` | Público | `name`, `email`, `registrationNumber`, `password` | `201`, conta SOLICITANTE |
| `POST /auth/login` | Público | `email`, `password` | `200`, `token`, `tokenType` e `expiresIn` em segundos |
| `POST /user` | ADMIN | `name`, `email`, `registrationNumber`, `password`, `departmentId` | `201`, conta TECNICO |
| `GET /user` | ADMIN | — | `200`, página de técnicos |
| `GET /user/{id}` | ADMIN | — | `200`, técnico |
| `PUT /user/{id}` | ADMIN | Qualquer combinação de `name`, `email`, `departmentId` e `password` | `200`, técnico atualizado |
| `PATCH /user/{id}/deactivate` | ADMIN | — | `200`, técnico desativado |

A matrícula deve ter sete caracteres. Senhas são cadastradas com até 72 bytes em UTF-8 e armazenadas em BCrypt. Os DTOs de resposta de usuários têm `id`, `name`, `email`, `registrationNumber`, `userType`, `departmentId` e `active`. O e-mail é normalizado para login. Ao alterar e-mail ou senha de um técnico, seus tokens anteriores deixam de valer. A desativação também invalida os tokens e impede novos logins. Campos ausentes ou nulos na edição parcial são preservados.

A listagem de técnicos aceita `name` e `departmentId`. Se um técnico em atendimento é desativado ou transferido, os chamados em atendimento voltam a `ABERTO` sem técnico. Os chamados resolvidos preservam o técnico no histórico.

## Setores e categorias

Todas as rotas desta seção exigem ADMIN.

| Método | Setor | Categoria | Sucesso |
| --- | --- | --- | --- |
| POST | `/department` | `/category` | `201` |
| GET | `/department` | `/category` | `200`, página de resultados |
| GET | `/department/{id}` | `/category/{id}` | `200` |
| PUT | `/department/{id}` | `/category/{id}` | `200` |
| DELETE | `/department/{id}` | `/category/{id}` | `200` |

- Setor usa `name` e `abbreviation`. A sigla é única. A listagem aceita `nome`.
- Para criar uma categoria, envie `name`, `description` e `department_id`. Para atualizar, envie `name`, `description` e `departmentId`. A resposta traz `department_id`. A listagem aceita `name` e `departmentId`.
- `GET /department/{id}/category` retorna uma lista de categorias do setor.
- A troca de setor de uma categoria move seus chamados para o novo setor. Chamados em atendimento voltam a `ABERTO` e ficam sem técnico.
- Se houver vínculos que impeçam a exclusão de um setor ou categoria, a API retorna `409`.

## Chamados e interações

O setor do chamado é o da categoria associada. As prioridades são `BAIXA`, `MEDIA` e `ALTA`. O fluxo de atendimento é `ABERTO → EM_ATENDIMENTO → RESOLVIDO`. O solicitante pode cancelar enquanto o chamado está `ABERTO`.

| Método e rota | Acesso | Corpo | Sucesso |
| --- | --- | --- | --- |
| `POST /ticket` | SOLICITANTE | `title`, `description`, `location`, `categoryId`, `priority` opcional | `201`, chamado `ABERTO`; prioridade padrão `MEDIA` |
| `GET /ticket` | ADMIN vê todos, SOLICITANTE vê os próprios, TECNICO vê os do setor | — | `200`, página de chamados |
| `GET /ticket/{id}` | SOLICITANTE dono | — | `200`, detalhes com `interactions` |
| `PATCH /ticket/{id}/assign` | TECNICO do setor | — | `200`, chamado passa de `ABERTO` a `EM_ATENDIMENTO` |
| `PATCH /ticket/{id}/resolve` | TECNICO responsável, no setor | `solution` | `200`, chamado `RESOLVIDO` com `closingDate` |
| `PATCH /ticket/{id}/cancel` | SOLICITANTE dono | — | `200`, chamado `CANCELADO` |
| `POST /ticket/{id}/interaction` | SOLICITANTE dono ou TECNICO responsável, no setor | `text` | `201`, interação com `dateTime`, `authorId` e `authorName` |

O token identifica o solicitante na abertura, o técnico na atribuição e resolução e o autor da interação. Chamados resolvidos ou cancelados rejeitam novas interações. O detalhe inclui as interações da mais antiga à mais recente.

A listagem aceita `status`, `priority`, `setorId`, `categoriaId`, `solicitanteId`, `tecnicoId`, `dataInicio` e `dataFim`. As datas usam formato ISO local, por exemplo `2026-12-01T08:00:00`. Os filtros podem restringir os resultados dentro do acesso do usuário autenticado.

## Paginação e erros

Listagens paginadas usam `page` a partir de zero, `size` de até 50 e `sort`, como `sort=name,asc`. Os itens ficam em `content`.

| Status | Códigos de exemplo | Quando ocorre |
| --- | --- | --- |
| `400` | `INVALID_REQUEST`, `VALIDATION_ERROR` | JSON, parâmetros ou campos inválidos |
| `401` | `UNAUTHORIZED` | Login inválido ou token ausente, inválido, expirado ou revogado |
| `403` | `FORBIDDEN` | Perfil, dono ou setor incompatível |
| `404` | `RESOURCE_NOT_FOUND` | Recurso solicitado ou referência inexistente |
| `409` | `INVALID_STATE`, `DUPLICATE_RESOURCE`, `RESOURCE_IN_USE`, `DATA_INTEGRITY_VIOLATION` | Estado incompatível, duplicidade ou conflito de integridade |

Os erros seguem o formato `ProblemDetail`, com `type`, `title`, `status`, `detail`, `instance` e `code`. Erros de validação de campos incluem `errors`.

```json
{
  "type": "about:blank",
  "title": "Acesso negado",
  "status": 403,
  "detail": "Apenas o solicitante dono pode acessar este chamado.",
  "instance": "/ticket/123",
  "code": "FORBIDDEN"
}
```
