# Product Catalog - API de Produtos

API REST para catálogo de produtos construída com **Quarkus** e **GraalVM Native Image**, oferecendo operações CRUD completas com validações de negócio e testes automatizados.

## 🚀 Tecnologias

- **Quarkus 3.36.2** - Framework cloud-native
- **Java 21** - Runtime e compilação
- **GraalVM / Mandrel** - Native image compiler
- **Hibernate ORM + Panache** - Persistência com padrão Repository
- **PostgreSQL 16** - Banco de dados relacional (produção)
- **H2 Database** - Banco de dados em memória (testes)
- **Docker / Docker Compose** - Containerização e orquestração
- **REST Assured + JUnit 5** - Testes de integração
- **JaCoCo** - Cobertura de código

## 📐 Arquitetura

```
┌──────────────────────────────────────────────┐
│              ProductResource                  │  ◄── Resource (Jakarta REST)
│           (controller / endpoint)              │
├──────────────────────────────────────────────┤
│              ProductService                   │  ◄── Service (regras de negócio)
│         + BusinessException                    │
├──────────────────────────────────────────────┤
│            ProductRepository                  │  ◄── Repository (Panache)
├──────────────────────────────────────────────┤
│                Product                        │  ◄── Entity (JPA)
├──────────────────────────────────────────────┤
│           PostgreSQL / H2                     │  ◄── Database
└──────────────────────────────────────────────┘
│         ProductRequest                        │
│         ProductResponse                      │  ◄── DTOs (records imutáveis)
│         ProductSummary                       │
│         ErrorResponse                        │
└──────────────────────────────────────────────┘
```

## ⚙️ Funcionalidades

- ✅ Listagem de produtos
- ✅ Busca de produto por ID
- ✅ Cadastro de novos produtos com validação de regras de negócio
- ✅ Atualização de produtos
- ✅ Exclusão de produtos
- ✅ Tratamento global de exceções com `ExceptionMapper`
- ✅ Build nativo com inicialização instantânea (~50ms)

## 📡 Endpoints da API

| Método | Path                     | Descrição             | Status         |
|--------|--------------------------|-----------------------|----------------|
| GET    | `/api/products`          | Listar produtos       | 200 OK         |
| GET    | `/api/products/{id}`     | Buscar produto por ID | 200 / 409      |
| POST   | `/api/products`          | Criar produto         | 201 / 409      |
| PUT    | `/api/products/{id}`     | Atualizar produto     | 200 / 409      |
| DELETE | `/api/products/{id}`     | Remover produto       | 204 / 409      |

## 🛠️ Pré-requisitos

- Java 21+ (`JAVA_HOME` configurado)
- Docker Desktop
- Maven 3.9+ (ou utilizar o wrapper `./mvnw`)
- gh CLI 2.x (para publish no GitHub)

## ⚙️ Configuração

### 1. Clone o repositório
```bash
git clone https://github.com/Ivictors/product-catalog.git
cd product-catalog
```

### 2. Configure o ambiente
```bash
cp .env.example .env
```

Ou crie manualmente o arquivo `.env`:
```env
DB_KIND=postgresql
DB_URL=jdbc:postgresql://db:5432/productdb
DB_USER=admin
DB_PASSWORD=defina-localmente
DB_GENERATION=drop-and-create
HTTP_PORT=8080
LOG_LEVEL=INFO
LOG_SQL=true
```

### 3. Execute com Docker Compose
```bash
docker compose up --build
```

A aplicação estará disponível em: `http://localhost:8080/api/products`

### 4. Modo desenvolvimento
```bash
./mvnw quarkus:dev
```

Hot reload automático. Banco H2 em memória (não requer PostgreSQL).

### 5. Executar testes
```bash
./mvnw test
```

Com relatório de cobertura:
```bash
./mvnw test jacoco:report
```

Relatório disponível em: `target/site/jacoco/index.html`

## 🏗️ Build Nativo (GraalVM)

O objetivo principal deste projeto é explorar a compilação nativa com GraalVM.

### Build nativo via container Docker
```bash
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

### Build nativo + imagem Docker
```bash
./mvnw package -Dnative \
  -Dquarkus.native.container-build=true \
  -Dquarkus.container-image.build=true
```

## 🔐 Variáveis de Ambiente

| Variável         | Descrição                    | Default         |
|------------------|------------------------------|-----------------|
| `DB_KIND`        | Tipo do banco de dados       | postgresql      |
| `DB_URL`         | URL de conexão JDBC          | jdbc:postgresql://db:5432/productdb |
| `DB_USER`        | Usuário do banco             | admin           |
| `DB_PASSWORD`    | Senha do banco               | defina-localmente |
| `DB_GENERATION`  | Estratégia de schema         | drop-and-create |
| `HTTP_PORT`      | Porta da aplicação           | 8080            |
| `LOG_LEVEL`      | Nível de log                 | INFO            |
| `LOG_SQL`        | Exibir SQL no log            | true            |

## 📁 Estrutura do Projeto

```
product-catalog/
├── .env                           # Variáveis de ambiente (não versionado)
├── .env.example                   # Template para configuração
├── .gitignore
├── .dockerignore
├── docker-compose.yml             # PostgreSQL + app native
├── pom.xml
├── mvnw / mvnw.cmd                # Maven Wrapper
└── src/
    ├── main/
    │   ├── docker/
    │   │   └── Dockerfile.native  # Multi-stage build (GraalVM → ubi-minimal)
    │   ├── java/com/victor/
    │   │   ├── dto/               # ProductRequest, ProductResponse, ProductSummary, ErrorResponse
    │   │   ├── entity/            # Product (JPA)
    │   │   ├── exceptions/        # BusinessException, BusinessExceptionMapper
    │   │   ├── repository/        # ProductRepository (Panache)
    │   │   ├── resources/         # ProductResource (REST)
    │   │   └── service/           # ProductService (regras de negócio)
    │   └── resources/
    │       ├── application.properties
    │       └── import.sql         # Dados iniciais (dev)
    └── test/
        └── java/com/victor/
            ├── service/           # ProductServiceTest
            └── resource/          # ProductResourceTest
```

## 🧪 Testes

Os testes seguem o padrão **Triple A** (Arrange, Act, Assert) e cobrem:

- **ProductServiceTest** (10 cenários): Fluxo feliz e exceções para cada operação CRUD
- **ProductResourceTest** (8 cenários): Status HTTP e validações via REST Assured

```bash
# Executar todos os testes
./mvnw test

# Testes com cobertura
./mvnw test jacoco:report
```

## 💻 Como testar a API

### Listar produtos
```bash
curl http://localhost:8080/api/products
```

### Buscar produto por ID
```bash
curl http://localhost:8080/api/products/1
```

### Criar produto
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name": "Notebook Dell", "description": "Inspiron 16", "price": 4500.00}'
```

### Atualizar produto
```bash
curl -X PUT http://localhost:8080/api/products/1 \
  -H "Content-Type: application/json" \
  -d '{"name": "Notebook Atualizado", "description": "Nova versão", "price": 5000.00}'
```

### Remover produto
```bash
curl -X DELETE http://localhost:8080/api/products/1
```

### Testar validações (deve retornar 409)
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name": "", "description": "inválido", "price": 0}'
```
