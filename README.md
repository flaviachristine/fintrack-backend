# FinTrack API

API REST de controle financeiro pessoal: cadastro de receitas e despesas por categoria, com um dashboard que resume o mês e o ano.

Este é o **backend** do FinTrack. O frontend está em [fintrack-web](https://github.com/flaviachristine/fintrack-frontend).

## 🔗 Links

- **App:** [fintrack.vercel.app](fintrack-frontend-three-alpha.vercel.app)
- **Documentação da API (Swagger):** [fintrack-api-3uux.onrender.com/swagger-ui.html](https://fintrack-api-3uux.onrender.com/swagger-ui.html)

## ✨ Funcionalidades

- Cadastro e login com **JWT**
- Cada usuário novo já recebe **4 categorias padrão** (Alimentação, Faculdade, Salário, Mesada)
- CRUD de **categorias** (nome, tipo e cor)
- CRUD de **transações**, com filtro por mês
- Validação de regra de negócio: a transação precisa ter o mesmo tipo (receita/despesa) da categoria
- **Dashboard**: total de receitas, despesas e saldo do mês, gastos por categoria e evolução mês a mês no ano
- Cada usuário só acessa os próprios dados

## 🛠️ Tecnologias

| Camada | Tecnologias |
|---|---|
| Linguagem / Framework | Java 21, Spring Boot 4 |
| Segurança | Spring Security, JWT (jjwt), BCrypt |
| Persistência | Spring Data JPA (Hibernate), PostgreSQL 16, Flyway |
| Validação / Erros | Bean Validation, `@RestControllerAdvice` |
| Documentação | springdoc-openapi (Swagger UI) |
| Testes | JUnit 5, Mockito |
| Infra | Docker, Render (API), Neon (PostgreSQL) |

## 📡 Endpoints

Todas as rotas, exceto `/api/auth/**`, exigem o header `Authorization: Bearer <token>`.

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/api/auth/register` | Cria a conta e retorna o token |
| `POST` | `/api/auth/login` | Faz login e retorna o token |
| `GET` | `/api/categories` | Lista as categorias do usuário |
| `POST` | `/api/categories` | Cria uma categoria |
| `PUT` | `/api/categories/{id}` | Edita uma categoria |
| `DELETE` | `/api/categories/{id}` | Exclui uma categoria (bloqueado se ela tiver transações) |
| `GET` | `/api/transactions?month=AAAA-MM` | Lista as transações do mês |
| `POST` | `/api/transactions` | Cria uma transação |
| `PUT` | `/api/transactions/{id}` | Edita uma transação |
| `DELETE` | `/api/transactions/{id}` | Exclui uma transação |
| `GET` | `/api/dashboard?month=AAAA-MM` | Receitas, despesas e saldo do mês |
| `GET` | `/api/dashboard/categories?month=AAAA-MM` | Total gasto por categoria no mês |
| `GET` | `/api/dashboard/monthly?year=AAAA` | Receitas e despesas de cada mês do ano |


## 🗂️ Estrutura do projeto

```
src/main/java/portfolio/fintrack
├── config        # CORS, Swagger
├── controller    # Camada HTTP (recebe e devolve DTOs)
├── dto           # Records de request/response (auth, category, transaction, dashboard)
├── entity        # Entidades JPA: User, Category, Transaction
├── exception     # Exceções de negócio + GlobalExceptionHandler
├── repository    # Interfaces Spring Data JPA
├── security      # JwtService, JwtAuthFilter, SecurityConfig
└── service       # Regras de negócio

src/main/resources/db/migration   # Migrations do Flyway (V1 a V4)
```

## 💻 Como rodar localmente

**Pré-requisitos:** Java 21 e Docker.

1. Suba o PostgreSQL:
   ```bash
   docker compose up -d
   ```
2. Configure a variável `JWT_SECRET` (as outras já têm valores padrão para o ambiente local):

   | Variável | Obrigatória | Descrição | Padrão local |
      |---|---|---|---|
   | `JWT_SECRET` | ✅ | Chave de assinatura do JWT (mín. 32 caracteres) | — |
   | `DB_URL` | | URL JDBC do banco | `jdbc:postgresql://localhost:5432/fintrack` |
   | `DB_USERNAME` | | Usuário do banco | `fintrack` |
   | `DB_PASSWORD` | | Senha do banco | `fintrack` |
   | `CORS_ORIGINS` | | Origens liberadas, separadas por vírgula | `http://localhost:5173` |
   | `PORT` | | Porta do servidor | `8080` |

3. Rode a aplicação:
   ```bash
   ./mvnw spring-boot:run
   ```
   O Flyway cria as tabelas na primeira execução. O Swagger fica em `http://localhost:8080/swagger-ui.html`.

4. Rode os testes:
   ```bash
   ./mvnw test
   ```

## 👩‍💻 Autora

**Flávia**: [LinkedIn](https://www.linkedin.com/in/flaviachp/) · [GitHub](https://github.com/flaviachristine)