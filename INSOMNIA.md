# Testes manuais no Insomnia — Sistema de Chamados v2

## Preparação

1. Configure a chave JWT e a senha inicial do ADMIN conforme o README. Execute `make run-dev` e aguarde a inicialização da API e do PostgreSQL. [Instruções de execução](README.md#subir-a-api-e-o-banco)
2. Importe a coleção v2 no Insomnia e selecione `Base Environment`. [Coleção de requisições](docs/insomnia/chamados.insomnia.yaml)
3. Preencha `admin_password` com o valor de `ADMIN_SEED_PASSWORD` e `test_password` com uma senha local para as quatro contas de teste. Se tiver mudado o endereço, ajuste `base_url` e `admin_email`. Para repetir em um banco já usado, escolha outro `run_id` de seis dígitos antes de começar.
4. Em um banco recém-criado, o setor A é COTIC (ID 1) e a categoria A é Internet/Wi-Fi (ID 1). O setor B é MANUT (ID 2) e a categoria B é Ar-condicionado (ID 3). Se estiver usando outro catálogo, consulte os IDs como ADMIN na pasta **02 - Catálogo ADMIN** e ajuste `department_a`, `department_b`, `category_a` e `category_b`.

Envie as requisições na ordem das pastas. Os scripts conferem os códigos HTTP e guardam tokens e IDs das respostas bem-sucedidas no ambiente. Os tokens são usados como Bearer nas requisições seguintes. Se um token expirar, repita o login da conta correspondente.

## 01 - Autenticação

1. Execute **Sem token** e **Token inválido**. As duas retornam `401` com `code: UNAUTHORIZED`.
2. Execute **Login ADMIN** e **Verificar API com token**. Espere `200` nas duas e `status: UP` na segunda.
3. Registre e autentique os solicitantes A e B. Cada cadastro retorna `201`, perfil `SOLICITANTE` e ID da conta. Cada login retorna `200` com o JWT. Confira que os corpos de cadastro não exibem senha.
4. Execute **Login com senha errada** e confirme `401`.

## 02 e 03 - Administração do catálogo e dos técnicos

1. Como ADMIN, liste os setores, liste as categorias e execute o CRUD dos registros descartáveis da pasta **02 - Catálogo ADMIN**. Criações retornam `201`, consultas, edições e exclusões retornam `200`.
2. Execute **Solicitante sem acesso ao catálogo** para confirmar `403`.
3. Cadastre os técnicos na pasta **03 - Técnicos** e faça os dois logins. O técnico A pertence ao setor A e o técnico B ao setor B.
4. Execute **Editar somente o nome do técnico A**. Confira a mudança no nome e a preservação do e-mail, da matrícula e do setor. As respostas da pasta usam o DTO de usuário sem senha.

## 04 - Abertura e atendimento

1. Abra um chamado como solicitante A na categoria A e outro como solicitante B na categoria B. Espere `201`, status `ABERTO` e prioridade `MEDIA`.
2. Compare **ADMIN lista todos**, **Solicitante A lista seus chamados** e **Técnico A lista chamados do seu setor**. Nos dois filtros que pedem dados fora do escopo, confira `totalElements: 0`.
3. Tente consultar o chamado A como B. Espere `403`. A requisição de chamado inexistente retorna `404` e a abertura sem dados obrigatórios retorna `400`.
4. Tente assumir o chamado A com o técnico B e interagir com o técnico A antes da atribuição. Ambas retornam `403`. Assuma com o técnico A e confirme `EM_ATENDIMENTO` e o ID do técnico da sessão.
5. Tente resolver usando o técnico B e confirme `403`. Adicione uma interação como técnico A e outra como solicitante A. Espere `201` e confira o autor em cada resposta.
6. Resolva como técnico A. O dono pode consultar o detalhe e conferir `RESOLVIDO`, a data de fechamento, a solução e as duas interações. Uma nova interação retorna `409`.

## 05 - Cancelamento

1. Como solicitante A, tente cancelar o chamado que B abriu. Confirme `403`.
2. Cancele usando o token de B. Confirme `200` e `CANCELADO`.
3. Repita o cancelamento como B e confirme `409`.

## 06 - Transferência e desativação

1. Crie uma categoria no setor A. Abra um chamado nela e assuma como técnico A. Transfira a categoria para o setor B como ADMIN. O detalhe deve mostrar `ABERTO` e `technicianId: null`.
2. Assuma o chamado com o técnico B. Transfira esse técnico para o setor A como ADMIN e confirme que o chamado volta a `ABERTO` sem técnico.
3. Abra outro chamado no setor A, assuma com o técnico A e desative o técnico como ADMIN. A resposta deve indicar `active: false`, e tanto o token anterior quanto um novo login devem retornar `401`.
4. Consulte os chamados como solicitante A. O atendimento pendente deve estar `ABERTO` sem técnico. O chamado resolvido deve continuar com o técnico registrado no histórico.

Para testar a expiração separadamente, use um tempo pequeno, como `JWT_EXPIRATION_SECONDS=10`, e recrie o serviço da API com o Compose. Faça login, aguarde mais de dez segundos e use o token em `GET /ticket`. A resposta esperada é `401`. Restaure o valor de desenvolvimento para continuar o roteiro.
