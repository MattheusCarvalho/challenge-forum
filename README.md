# FórumHub API 🗣️

> API REST para gerenciamento de tópicos de fórum — Alura One Challenge

![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4-green?style=for-the-badge&logo=spring)
![MySQL](https://img.shields.io/badge/MySQL-8-blue?style=for-the-badge&logo=mysql)
![JWT](https://img.shields.io/badge/JWT-Auth-red?style=for-the-badge)
![Maven](https://img.shields.io/badge/Maven-4-orange?style=for-the-badge&logo=apache-maven)

---

## 📋 Sobre o projeto

O **FórumHub** é uma API REST que replica o back-end de um fórum de perguntas e respostas. Desenvolvida com Spring Boot 3, a API permite criar, listar, atualizar e excluir tópicos com autenticação JWT e segurança via Spring Security.

### Funcionalidades

- ✅ Cadastro de novo tópico
- ✅ Listagem de todos os tópicos (paginada, ordenada por data de criação)
- ✅ Filtragem por nome de curso e ano
- ✅ Detalhamento de tópico específico
- ✅ Atualização de tópico (apenas o autor)
- ✅ Exclusão de tópico (apenas o autor)
- ✅ Autenticação com JWT (Bearer Token)
- ✅ Validação de regras de negócio (sem tópicos duplicados)

---

## 🛠️ Tecnologias utilizadas

| Tecnologia | Versão |
|---|---|
| Java | 17 |
| Spring Boot | 3.4.3 |
| Spring Security | 6 |
| Spring Data JPA | 3 |
| Flyway (migrations) | 10 |
| MySQL | 8+ |
| Auth0 Java JWT | 4.4.0 |
| Lombok | Latest |
| Maven | 4 |

---

## 🚀 Como executar o projeto

### Pré-requisitos

- Java 17+
- Maven 4+
- Acesso a um banco de dados MySQL (local ou cloud)

### 1️⃣ Configurar o banco de dados

Você pode usar um banco MySQL gratuito online:
- **FreeSQLDatabase**: https://www.freesqldatabase.com/
- **Railway**: https://railway.app/
- **PlanetScale**: https://planetscale.com/

### 2️⃣ Configurar variáveis de ambiente

Edite o arquivo `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://<HOST>:<PORT>/<DATABASE>
spring.datasource.username=<USUARIO>
spring.datasource.password=<SENHA>
api.security.token.secret=<SUA_CHAVE_SECRETA_JWT>
```

Ou use variáveis de ambiente:

```bash
DATASOURCE_URL=jdbc:mysql://...
DATASOURCE_USERNAME=...
DATASOURCE_PASSWORD=...
JWT_SECRET=...
```

### 3️⃣ Executar

```bash
cd forumhub
./mvnw spring-boot:run
```

A API estará disponível em `http://localhost:8080`.

> O Flyway aplicará automaticamente as migrations ao iniciar (criando as tabelas e inserindo dados de seed).

---

## 🔐 Autenticação

A API usa **JWT Bearer Token**. A maioria dos endpoints requer autenticação.

### Obter token

**POST** `/login`

```json
{
  "login": "admin@forumhub.com",
  "senha": "123456"
}
```

**Resposta:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

Use o token nas próximas requisições no header:
```
Authorization: Bearer <token>
```

---

## 📡 Endpoints

| Método | URI | Descrição | Auth |
|--------|-----|-----------|------|
| `POST` | `/login` | Autenticar usuário | ❌ |
| `POST` | `/topicos` | Criar novo tópico | ✅ |
| `GET` | `/topicos` | Listar todos os tópicos | ✅ |
| `GET` | `/topicos/{id}` | Detalhar tópico | ✅ |
| `PUT` | `/topicos/{id}` | Atualizar tópico | ✅ (autor) |
| `DELETE` | `/topicos/{id}` | Excluir tópico | ✅ (autor) |

### Parâmetros opcionais em GET /topicos

| Parâmetro | Tipo | Descrição |
|-----------|------|-----------|
| `nomeCurso` | String | Filtrar por nome do curso |
| `ano` | Integer | Filtrar por ano de criação |
| `page` | Integer | Número da página (padrão: 0) |
| `size` | Integer | Itens por página (padrão: 10) |

### Criar tópico — corpo da requisição

```json
{
  "titulo": "Dúvida sobre Spring Boot",
  "mensagem": "Como configurar o banco de dados?",
  "nomeCurso": "Spring Boot"
}
```

### Atualizar tópico — corpo da requisição

```json
{
  "titulo": "Título atualizado",
  "mensagem": "Mensagem atualizada",
  "status": "RESPONDIDO"
}
```

> Status possíveis: `ABERTO`, `RESPONDIDO`, `FECHADO`, `SOLUCIONADO`

---

## 🗃️ Banco de dados

O projeto utiliza **Flyway** para migrations automáticas. As seguintes tabelas são criadas:

```sql
-- V1: usuarios (id, nome, email, senha)
-- V2: cursos (id, nome, categoria)
-- V3: topicos (id, titulo, mensagem, data_criacao, status, usuario_id, curso_id)
-- V4: Dados iniciais (usuário admin + cursos padrão)
```

### Diagrama ER simplificado

```
usuarios ──< topicos >── cursos
```

---

## 🧪 Testando com Insomnia / Postman

1. Importe a coleção abaixo ou crie as requisições manualmente
2. Execute `POST /login` para obter o token
3. Adicione o token como `Bearer Token` nas requisições autenticadas
4. Teste o CRUD completo de tópicos

**Fluxo de teste sugerido:**
1. `POST /login` → salvar token
2. `POST /topicos` (com token) → criar tópico
3. `GET /topicos` → listar tópicos
4. `GET /topicos/1` → ver detalhes
5. `PUT /topicos/1` (com token, mesmo usuário) → atualizar
6. `DELETE /topicos/1` (com token, mesmo usuário) → excluir

---

## 📁 Estrutura do projeto

```
forumhub/
├── src/main/java/br/com/alura/forumhub/
│   ├── ForumhubApplication.java
│   ├── controller/
│   │   ├── AutenticacaoController.java
│   │   └── TopicosController.java
│   ├── domain/
│   │   ├── curso/
│   │   │   ├── Curso.java
│   │   │   └── CursoRepository.java
│   │   ├── topico/
│   │   │   ├── Topico.java
│   │   │   ├── TopicoRepository.java
│   │   │   ├── StatusTopico.java (enum)
│   │   │   ├── DadosCadastroTopico.java
│   │   │   ├── DadosAtualizacaoTopico.java
│   │   │   ├── DadosListagemTopico.java
│   │   │   └── DadosDetalhamentoTopico.java
│   │   └── usuario/
│   │       ├── Usuario.java
│   │       ├── UsuarioRepository.java
│   │       └── DadosAutenticacao.java
│   └── infra/
│       ├── exception/
│       │   ├── TratadorDeErros.java
│       │   └── ValidacaoException.java
│       └── security/
│           ├── SecurityConfigurations.java
│           ├── SecurityFilter.java
│           ├── TokenService.java
│           └── DadosTokenJWT.java
├── src/main/resources/
│   ├── application.properties
│   └── db/migration/
│       ├── V1__create-table-usuarios.sql
│       ├── V2__create-table-cursos.sql
│       ├── V3__create-table-topicos.sql
│       └── V4__insert-seed-data.sql
└── pom.xml
```

---

## ⚙️ Regras de negócio

- 📌 Todos os campos do tópico são obrigatórios (título, mensagem, nomeCurso)
- 🚫 Tópicos com o mesmo título **e** mensagem são rejeitados (duplicatas)
- 👤 Apenas usuários autenticados podem criar, atualizar ou excluir tópicos
- 🔒 Apenas o **autor** do tópico pode atualizá-lo ou excluí-lo
- 📅 A data de criação é definida automaticamente pelo servidor

---

## 👨‍💻 Desenvolvido com

[Alura One](https://www.alura.com.br/one) — Challenge FórumHub
