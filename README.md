# V — Rede Social para Alunos

Sistema web completo desenvolvido em **arquitetura MVC** com **Spring Boot** (API RESTful) e **Angular** (SPA) para a **Avaliação IV** da disciplina **Linguagem de Programação III** — Colegiado de Sistemas de Informação, Universidade do Estado da Bahia (UNEB), Campus I (Semestre 2026.2, Prof. Vagner Fonseca).

## Tema

**Rede Social para Alunos** — plataforma acadêmica onde estudantes podem gerenciar seus perfis, publicar e interagir em postagens (curtidas, comentários e denúncias com ocultação automática), seguir colegas, buscar alunos por nome ou curso e participar de grupos de estudo por disciplina com postagens e chat em tempo real.

## Integrantes

- Enzo Schubach
- Felipe Tinel
- Leticia da Mata
- Mirella Costa

## Tecnologias e Versões

### Backend
- **Java:** 21
- **Spring Boot:** 4.1.2
- **Spring Web MVC / Spring Data JPA (Hibernate) / Spring Validation / Spring Security / Spring WebSocket**
- **Banco de dados:** H2 Database (em memória, com console H2 habilitado em `/h2-console`)
- **Lombok**
- **Build:** Maven Wrapper (`./mvnw`)

### Frontend
- **Angular:** 22.2.0 (Standalone Components, Signals, Reactive Forms, Angular Router)
- **TypeScript:** 6.0.2
- **Tailwind CSS:** 4.1.12
- **RxJS:** 7.8.0
- **Testes:** Vitest 5.0.0 (`ng test`)
- **Gerenciador de pacotes:** npm 10.9.8

## Arquitetura do Projeto

```text
RedeSocialAluno-Lp3/
├── backend/src/main/java/com/redesocial/backend/
│   ├── config/        # CORS, DataSeeder (carga inicial), WebSocketConfig
│   ├── controller/    # Camada REST (apenas validação e delegação)
│   ├── dto/           # DTOs de entrada e saída (sem expor entidades JPA)
│   ├── exception/     # GlobalExceptionHandler (@RestControllerAdvice) e exceções de domínio
│   ├── model/         # Entidades JPA e relacionamentos (@OneToMany, @ManyToOne, @ManyToMany)
│   ├── repository/    # Spring Data JPA e consultas JPQL parametrizadas
│   ├── security/      # Spring Security com sessão HTTP (JSESSIONID)
│   ├── service/       # Regras de negócio (RN01–RN05)
│   └── websocket/     # Handlers de chat e notificações em tempo real
├── frontend/src/app/
│   ├── features/      # auth, feed, posts, students, study-groups, notification
│   └── shared/        # ConfirmDialog, DateBrPipe, interceptors, DTOs e utilitários
└── docs/
    └── thunder-collection-rede-social-alunos.json   # Coleção de requisições (Thunder Client)
```

## Como Executar o Projeto

### Pré-requisitos
- **Java JDK 21+**
- **Node.js 20+** e **npm 10+**

### 1. Executar o Backend (porta `8080`)

```bash
cd backend
./mvnw spring-boot:run
```

> No Windows (PowerShell/CMD), use `mvnw.cmd spring-boot:run`.

- A API ficará disponível em: `http://localhost:8080`
- O console do banco H2 ficará em: `http://localhost:8080/h2-console`
  - **JDBC URL:** `jdbc:h2:mem:redesocial_db`
  - **User:** `sa`
  - **Password:** `123`

### 2. Executar o Frontend (porta `4200`)

Em outro terminal:

```bash
cd frontend
npm install
npm start
```

- A aplicação ficará disponível em: `http://localhost:4200`

### 3. Executar Testes

```bash
# Backend
cd backend && ./mvnw test

# Frontend
cd frontend && npx ng test --watch=false
```

## Dados de Teste (Carga Inicial — `DataSeeder`)

Ao iniciar o backend, o `DataSeeder` popula automaticamente o banco H2 com:
- **5 alunos** (todos com senha **`123456`**):

| ID | Nome | Matrícula | E-mail institucional | Curso | Semestre |
|---|---|---|---|---|---|
| 1 | Ana Souza | `202610001` | `ana.souza@uneb.br` | Sistemas de Informação | 4 |
| 2 | Bruno Lima | `202610002` | `bruno.lima@uneb.br` | Sistemas de Informação | 5 |
| 3 | Carla Mendes | `202610003` | `carla.mendes@uneb.br` | Ciência da Computação | 3 |
| 4 | Diego Santos | `202610004` | `diego.santos@uneb.br` | Sistemas de Informação | 6 |
| 5 | Elena Costa | `202610005` | `elena.costa@uneb.br` | Engenharia de Software | 2 |

- **5 grupos de estudo** por disciplina (`LP3`, `Estrutura de Dados`, `Banco de Dados`, `Desenvolvimento Web`, `Engenharia de Software`)
- **5 postagens**, **5 comentários**, **5 curtidas** e **10 relações de seguidores**
- **2 denúncias iniciais** na postagem 4 (de Diego Santos, feitas por Bruno e Carla) — logando como `ana.souza@uneb.br`, basta registrar mais **1 denúncia** para atingir o limite de 3 e ocultar automaticamente a postagem do feed (**RF09**).

## Autenticação

A API utiliza autenticação baseada em sessão HTTP (`JSESSIONID`, cookie `HttpOnly`).
- No frontend, o `authInterceptor` envia `withCredentials: true` em todas as chamadas.
- No **Thunder Client**, execute primeiro `POST /auth/login`; o cliente armazena o cookie `JSESSIONID` automaticamente para as requisições autenticadas seguintes.

## Coleção de Requisições (Thunder Client)

O arquivo [docs/thunder-collection-rede-social-alunos.json](docs/thunder-collection-rede-social-alunos.json) contém todos os endpoints prontos para importação no **Thunder Client** (VS Code → Thunder Client → **Collections** → **Import**).

## Endpoints da API e Exemplos de JSON

### Autenticação (`/auth`)

| Método | Endpoint | Descrição | Status |
|---|---|---|---|
| `POST` | `/auth/register` | Cadastra novo aluno e inicia sessão | `201` |
| `POST` | `/auth/login` | Autentica aluno por e-mail e senha | `200` |
| `GET` | `/auth/me` | Retorna o aluno autenticado na sessão | `200` |
| `POST` | `/auth/logout` | Encerra a sessão atual | `200` |

**Exemplo — `POST /auth/login` (Request):**
```json
{
  "email": "ana.souza@uneb.br",
  "password": "123456"
}
```

**Exemplo — `POST /auth/register` (Request):**
```json
{
  "registration": "202610099",
  "name": "Lucas Ferreira",
  "email": "lucas.ferreira@uneb.br",
  "password": "123456",
  "course": "Sistemas de Informação",
  "semester": 3,
  "bio": "Interessado em Java e Angular.",
  "avatarUrl": null
}
```

**Exemplo — Resposta (`200` / `201`):**
```json
{
  "student": {
    "id": 1,
    "name": "Ana Souza",
    "email": "ana.souza@uneb.br",
    "course": "Sistemas de Informação",
    "semester": 4,
    "avatarUrl": null
  }
}
```

---

### Alunos, Perfis e Seguidores (`/api/students`)

| Método | Endpoint | Descrição | Status |
|---|---|---|---|
| `GET` | `/api/students?searchTerm=&page=0&size=10` | Lista/busca alunos ativos por nome ou curso (paginado) | `200` |
| `GET` | `/api/students/me` | Perfil completo do aluno autenticado | `200` |
| `GET` | `/api/students/{id}` | Perfil de um aluno por ID | `200` |
| `PUT` | `/api/students/{id}` | Atualiza o próprio perfil | `200` |
| `DELETE` | `/api/students/{id}` | Exclui (soft delete) o próprio perfil e encerra sessão | `204` |
| `POST` | `/api/students/{targetId}/followers` | Segue outro aluno (RN03) | `201` |
| `DELETE` | `/api/students/{targetId}/followers` | Deixa de seguir um aluno | `204` |

**Exemplo — `PUT /api/students/1` (Request):**
```json
{
  "registration": "202610001",
  "name": "Ana Souza",
  "email": "ana.souza@uneb.br",
  "course": "Sistemas de Informação",
  "semester": 5,
  "bio": "Desenvolvedora full-stack em formação.",
  "avatarUrl": "https://example.com/ana.png",
  "bannerColor": "#4f46e5"
}
```

**Exemplo — `GET /api/students/me` (Response `200`):**
```json
{
  "id": 1,
  "registration": "202610001",
  "name": "Ana Souza",
  "email": "ana.souza@uneb.br",
  "course": "Sistemas de Informação",
  "semester": 4,
  "avatarUrl": null,
  "bio": "Apaixonada por desenvolvimento web e café.",
  "bannerColor": "#4f46e5",
  "followersCount": 3,
  "followingCount": 3,
  "isFollowing": false,
  "isMe": true
}
```

---

### Postagens, Comentários, Curtidas e Denúncias (`/api/posts`)

| Método | Endpoint | Descrição | Status |
|---|---|---|---|
| `GET` | `/api/posts?page=0&size=10&authorId=` | Feed personalizado (próprios, seguidos e grupos) ou posts de um autor | `200` |
| `GET` | `/api/posts/{id}` | Detalhes de uma postagem | `200` |
| `POST` | `/api/posts` | Publica nova postagem (texto + imagem URL opcional) | `201` |
| `PUT` | `/api/posts/{id}` | Edita postagem (somente autor — RN01) | `200` |
| `DELETE` | `/api/posts/{id}` | Exclui postagem, comentários, curtidas e denúncias (RN01/RN05) | `204` |
| `GET` | `/api/posts/{postId}/comments` | Lista comentários da postagem | `200` |
| `POST` | `/api/posts/{postId}/comments` | Adiciona comentário à postagem | `201` |
| `DELETE` | `/api/posts/{postId}/comments/{commentId}` | Exclui próprio comentário (RN01) | `204` |
| `POST` | `/api/posts/{postId}/likes` | Curte a postagem (máx. 1 vez por aluno — RN02) | `201` |
| `DELETE` | `/api/posts/{postId}/likes` | Remove curtida da postagem | `200` |
| `POST` | `/api/posts/{postId}/reports` | Denuncia postagem; oculta automaticamente com 3 denúncias (RF09) | `201` |

**Exemplo — `POST /api/posts` (Request):**
```json
{
  "content": "Resumo da aula de arquitetura MVC com Spring Boot e Angular!",
  "imageUrl": "https://example.com/mvc.png"
}
```

**Exemplo — `POST /api/posts/1/comments` (Request):**
```json
{
  "content": "Excelente resumo, ajudou demais!"
}
```

**Exemplo — `POST /api/posts/4/reports` (Request):**
```json
{
  "reason": "Conteúdo fora do tema da disciplina."
}
```

**Exemplo — `POST /api/posts/4/reports` (Response `201`):**
```json
{
  "postId": 4,
  "reportsCount": 3,
  "hidden": true
}
```

---

### Grupos de Estudo (`/api/study-groups`)

| Método | Endpoint | Descrição | Status |
|---|---|---|---|
| `GET` | `/api/study-groups?subject=&memberId=&page=0&size=10` | Lista/filtra grupos por disciplina ou membro (paginado) | `200` |
| `GET` | `/api/study-groups/{id}` | Detalhes de um grupo | `200` |
| `POST` | `/api/study-groups` | Cria novo grupo de estudo | `201` |
| `PUT` | `/api/study-groups/{id}` | Edita grupo (somente criador) | `200` |
| `DELETE` | `/api/study-groups/{id}` | Exclui grupo (somente criador) | `204` |
| `GET` | `/api/study-groups/{id}/members` | Lista membros do grupo | `200` |
| `GET` | `/api/study-groups/{id}/membership` | Verifica participação do aluno no grupo | `200` |
| `POST` | `/api/study-groups/{id}/members` | Entra no grupo | `201` |
| `DELETE` | `/api/study-groups/{id}/members` | Sai do grupo | `200` |
| `GET` | `/api/study-groups/{groupId}/posts?page=0&size=10` | Lista postagens do grupo | `200` |
| `POST` | `/api/study-groups/{groupId}/posts` | Publica postagem no grupo (somente membros) | `201` |
| `GET` | `/api/study-groups/{groupId}/messages` | Lista mensagens do chat do grupo (somente membros) | `200` |
| `POST` | `/api/study-groups/{groupId}/messages` | Envia mensagem no chat do grupo | `201` |
| `DELETE` | `/api/study-groups/{groupId}/messages/{messageId}` | Exclui própria mensagem no chat | `204` |

**Exemplo — `POST /api/study-groups` (Request):**
```json
{
  "name": "Revisão Final de LP3",
  "subject": "Linguagem de Programação III",
  "description": "Grupo focado em Spring Boot, JPA, DTOs e Angular.",
  "imageUrl": null
}
```

**Exemplo — `POST /api/study-groups/1/messages` (Request):**
```json
{
  "content": "Pessoal, vamos revisar os endpoints hoje às 19h?"
}
```

---

### Notificações (`/api/notifications`)

| Método | Endpoint | Descrição | Status |
|---|---|---|---|
| `GET` | `/api/notifications?page=0&size=20` | Lista notificações do aluno autenticado (paginado) | `200` |
| `GET` | `/api/notifications/unread-count` | Retorna a quantidade de notificações não lidas | `200` |
| `PATCH` | `/api/notifications/{id}/read` | Marca uma notificação como lida | `204` |
| `PATCH` | `/api/notifications/read-all` | Marca todas as notificações como lidas | `204` |

**Exemplo — `GET /api/notifications` (item de `content` — Response `200`):**
```json
{
  "id": 1,
  "type": "COMMENT",
  "actorName": "Bruno Lima",
  "actorAvatarURL": null,
  "postID": 1,
  "postPreview": "Resumo da aula de arquitetura MVC...",
  "read": false,
  "createdAt": "2026-12-16T10:30:00"
}
```

---

### Formato Padrão de Erros (`GlobalExceptionHandler`)

Todos os erros (`400`, `401`, `403`, `404`, `409`, `500`) retornam JSON padronizado em português, sem stack trace (`server.error.include-stacktrace=never`):

```json
{
  "status": 409,
  "error": "Conflict",
  "message": "Você já curtiu esta postagem",
  "fieldErrors": null,
  "timestamp": "2026-12-15T20:00:00"
}
```
