# Sistema de Monitoramento de Hábitos Saudáveis — Arquitetura de Microsserviços (Sprint 08)

Este repositório contém a arquitetura baseada em microsserviços independentes do sistema de gestão de hábitos e saúde, com comunicação via API REST, testes unitários automatizados (JUnit 5 + Mockito), containerização com **Docker**, pipeline de **CI/CD no GitHub Actions** e deploy em nuvem no **Render.com (`render.yaml`)**.

## 📁 Estrutura do Repositório

- `/.github/workflows` — Pipeline automatizado de CI/CD no GitHub Actions (build, testes unitários e deploy no Render).
- `/usuarios-service` — Microsserviço de Gestão de Usuários, Perfil e LGPD (Porta `8081`) + `Dockerfile`.
- `/metas-service` — Microsserviço de Cálculo Biométrico de Metas Diárias — RN01 (Porta `8082`) + `Dockerfile`.
- `/habitos-service` — Microsserviço de Registro Diário de Hábitos e Avaliação de Desempenho (Porta `8083`) + `Dockerfile`.
- `/docs` — Diagrama da arquitetura, documentação completa ([`ARQUITETURA.md`](docs/ARQUITETURA.md)) e evidências de execução (`Sincronizacao_feita_no_render.png`).
- `/render.yaml` — Arquivo Blueprint de Infraestrutura como Código (IaC) para provisionamento dos microsserviços no Render.

---

## ⚙️ 1. Preparação do Ambiente e Dependências

### Pré-requisitos
- **Java JDK 21** (ou JDK 17+)
- **Apache Maven 3.8+**
- **Docker** (opcional, para execução local via containers)
- **cURL** (ou Postman/Insomnia) para testes de integração REST

### Mecanismos de Persistência
Cada microsserviço utiliza seu próprio banco de dados relacional **H2 Database** com persistência em arquivo local (`./data/db_usuarios`, `./data/db_metas` e `./data/db_habitos`), configurado automaticamente via `application.properties` (não requer instalação de SGBD externo).

---

## 🚀 2. Como Inicializar Cada Microsserviço (Execução Local via Maven)

Abra **três terminais independentes** (ou execute cada classe `*Application.java` pela IDE IntelliJ IDEA):

**Terminal 1 — Subir o `usuarios-service` (Porta 8081):**
```bash
cd usuarios-service
mvn spring-boot:run
```

**Terminal 2 — Subir o `metas-service` (Porta 8082):**
```bash
cd metas-service
mvn spring-boot:run
```

**Terminal 3 — Subir o `habitos-service` (Porta 8083):**
```bash
cd habitos-service
mvn spring-boot:run
```

---

## 🐳 3. Containerização com Docker

Cada microsserviço possui seu próprio `Dockerfile` para empacotamento e execução isolada. Para rodar o ecossistema localmente em containers conectados na mesma rede Docker:

```bash
# 1. Criar uma rede compartilhada para comunicação entre os microsserviços
docker network create habitos-net

# 2. Construir as imagens Docker
docker build -t saude-usuarios-service ./usuarios-service
docker build -t saude-metas-service ./metas-service
docker build -t saude-habitos-service ./habitos-service

# 3. Subir os containers (injetando METAS_SERVICE_URL no serviço de hábitos)
docker run -d --name saude-usuarios-service --network habitos-net -p 8081:8081 saude-usuarios-service
docker run -d --name saude-metas-service --network habitos-net -p 8082:8082 saude-metas-service
docker run -d --name saude-habitos-service --network habitos-net -p 8083:8083 -e METAS_SERVICE_URL=http://saude-metas-service:8082 saude-habitos-service
```

---

## 🔄 4. Pipeline de CI/CD (GitHub Actions) e Deploy no Render

A entrega contínua do projeto integra **GitHub Actions** e **Render.com** em duas etapas encadeadas:

### 4.1. Pipeline de CI/CD (`CI/CD - Microsserviços`)
Disparado automaticamente em `push` e `pull_request` para a branch `main`:

1. **CI — Build e Testes (`build-and-test`):** executa em matriz paralela (`usuarios-service`, `metas-service` e `habitos-service`) em `ubuntu-latest` com **Java 21 (Temurin)** e cache Maven, rodando `mvn -B clean package` para compilar, validar os 12 testes unitários e empacotar cada serviço.
2. **CD — Deploy no Render.com (`deploy-render`):** executado exclusivamente em eventos de `push` na branch `main` e condicionado à aprovação de todos os serviços no CI (`needs: build-and-test`). Dispara os *Deploy Hooks* do Render via `curl -fsS -X POST` utilizando os *Secrets* configurados no repositório:
    - `RENDER_DEPLOY_HOOK_USUARIOS`
    - `RENDER_DEPLOY_HOOK_METAS`
    - `RENDER_DEPLOY_HOOK_HABITOS`

### 4.2. Provisionamento em Nuvem (`render.yaml`)
O arquivo **`render.yaml`** na raiz define os três serviços web via **Render Blueprints** (`runtime: docker`, `plan: free` e `autoDeploy: false`). A opção `autoDeploy: false` é proposital para impedir que o Render publique alterações diretamente sem validação — garantindo que apenas código aprovado no CI do GitHub Actions dispare o deploy em produção.

| Serviço no Render | Diretório (`rootDir`) | Porta Local | URL em Produção |
| :--- | :---: | :---: | :--- |
| `saude-usuarios-service` | `usuarios-service` | `8081` | `https://saude-usuarios-service.onrender.com` |
| `saude-metas-service` | `metas-service` | `8082` | `https://saude-metas-service.onrender.com` |
| `saude-habitos-service` | `habitos-service` | `8083` | `https://saude-habitos-service.onrender.com` |

*Variável de ambiente provisionada no `saude-habitos-service`:* `METAS_SERVICE_URL=https://saude-metas-service.onrender.com`.

> **Nota sobre o plano `free`:** instâncias gratuitas do Render hibernam após períodos de inatividade e utilizam sistema de arquivos efêmero. Por isso, a primeira requisição após o repouso pode levar alguns segundos extras (*cold start*) e os dados salvos localmente no H2 são reiniciados a cada hibernação ou novo deploy.

### Evidência de Sincronização no Render
![Sincronização dos microsserviços no Render](docs/Sincronizacao_feita_no_render.png)

---

## 📡 5. Como Executar as Requisições REST e Reproduzir a Comunicação entre Serviços

Com os 3 serviços ativos, execute os comandos abaixo em um novo terminal (para testar em produção no Render, substitua `http://localhost:8081`, `http://localhost:8082` e `http://localhost:8083` pelas respectivas URLs da tabela acima):

### Passo 1: Criar um Usuário (Porta 8081)
```bash
curl.exe -i -X POST http://localhost:8081/api/usuarios -H "Content-Type: application/json" -d "{\"nome\":\"Rafael\",\"email\":\"rafael@email.com\",\"senha\":\"senha123\",\"peso\":85.0,\"idade\":20}"
```

### Passo 2: Calcular as Metas Diárias do Usuário — RN01: 35ml/kg (Porta 8082)
```bash
curl.exe -i -X POST http://localhost:8082/api/metas/sugerir -H "Content-Type: application/json" -d "{\"usuarioId\":1,\"peso\":85.0,\"idade\":20}"
```

### Passo 3: Consultar a Meta Criada (Porta 8082)
```bash
curl.exe -i -X GET http://localhost:8082/api/metas/usuario/1
```

### Passo 4: Registrar os Hábitos do Dia (Porta 8083)
```bash
curl.exe -i -X POST http://localhost:8083/api/habitos -H "Content-Type: application/json" -d "{\"usuarioId\":1,\"qtdeAgua\":3000,\"horasSono\":6.5,\"tempoTreino\":45,\"estadoHumor\":\"Feliz/Energetico\"}"
```

### Passo 5: Reproduzir a Comunicação REST entre `habitos-service` (8083) e `metas-service` (8082)
O endpoint abaixo faz o `habitos-service` consultar via HTTP GET o `metas-service` (usando `METAS_SERVICE_URL` no Render/Docker ou `localhost:8082` localmente) para comparar os `3000ml` ingeridos com a meta de `2975ml` e avaliar as `6.5h` de sono:
```bash
curl.exe -i -X GET http://localhost:8083/api/habitos/1/avaliacao
```

### Passo 6: Testar Validação de Erro (`400 Bad Request` e `404 Not Found`)
```bash
curl.exe -i -X POST http://localhost:8081/api/usuarios -H "Content-Type: application/json" -d "{\"nome\":\"Invalido\",\"email\":\"inv@email.com\",\"senha\":\"123\",\"peso\":-5.0,\"idade\":20}"

curl.exe -i -X GET http://localhost:8081/api/usuarios/999
```

---

## 🧪 6. Como Executar os Testes Unitários Automatizados (12 Casos de Teste)

Para rodar a suíte de testes unitários (JUnit 5 + Mockito) de cada microsserviço isoladamente via terminal:

```bash
# 4 testes unitários do serviço de Usuários
cd usuarios-service && mvn test

# 4 testes unitários do serviço de Metas
cd ../metas-service && mvn test

# 4 testes unitários do serviço de Hábitos (com Mock do cliente REST)
cd ../habitos-service && mvn test
```