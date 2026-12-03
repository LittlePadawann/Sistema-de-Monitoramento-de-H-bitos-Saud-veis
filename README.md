# Sistema de Monitoramento de Hábitos Saudáveis — Arquitetura de Microsserviços (Sprint 07)

Este repositório contém a evolução arquitetural do sistema de gestão de hábitos e saúde para uma arquitetura baseada em microsserviços independentes com comunicação via API REST e testes unitários automatizados (JUnit 5 + Mockito).

## 📁 Estrutura do Repositório

- `/usuarios-service` — Microsserviço de Gestão de Usuários, Perfil e LGPD (Porta `8081`).
- `/metas-service` — Microsserviço de Cálculo Biométrico de Metas Diárias — RN01 (Porta `8082`).
- `/habitos-service` — Microsserviço de Registro Diário de Hábitos e Avaliação de Desempenho (Porta `8083`).
- `/docs` — Diagrama da arquitetura, documentação completa (`ARQUITETURA.md`) e evidências de execução.

---

## ⚙️ 1. Preparação do Ambiente e Dependências

### Pré-requisitos
- **Java JDK 21** (ou JDK 17+)
- **Apache Maven 3.8+**
- **cURL** (ou Postman/Insomnia) para testes de integração REST

### Mecanismos de Persistência
Cada microsserviço utiliza seu próprio banco de dados relacional **H2 Database** com persistência em arquivo local (`./data/db_usuarios`, `./data/db_metas` e `./data/db_habitos`), configurado automaticamente via `application.properties` (não requer instalação de SGBD externo).

---

## 🚀 2. Como Inicializar Cada Microsserviço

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

## 📡 3. Como Executar as Requisições REST e Reproduzir a Comunicação entre Serviços

Com os 3 serviços ativos, execute os comandos abaixo em um novo terminal:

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
O endpoint abaixo faz o `habitos-service` consultar via HTTP GET o `metas-service` para comparar os `3000ml` ingeridos com a meta de `2975ml` e avaliar as `6.5h` de sono:
```bash
curl.exe -i -X GET http://localhost:8083/api/habitos/1/avaliacao
```

### Passo 6: Testar Validação de Erro (`400 Bad Request` e `404 Not Found`)
```bash
curl.exe -i -X POST http://localhost:8081/api/usuarios -H "Content-Type: application/json" -d "{\"nome\":\"Invalido\",\"email\":\"inv@email.com\",\"senha\":\"123\",\"peso\":-5.0,\"idade\":20}"

curl.exe -i -X GET http://localhost:8081/api/usuarios/999
```

---

## 🧪 4. Como Executar os Testes Unitários Automatizados (12 Casos de Teste)

Para rodar a suíte de testes unitários (JUnit 5 + Mockito) de cada microsserviço isoladamente via terminal:

```bash
# 4 testes unitários do serviço de Usuários
cd usuarios-service && mvn test

# 4 testes unitários do serviço de Metas
cd ../metas-service && mvn test

# 4 testes unitários do serviço de Hábitos (com Mock do cliente REST)
cd ../habitos-service && mvn test
```