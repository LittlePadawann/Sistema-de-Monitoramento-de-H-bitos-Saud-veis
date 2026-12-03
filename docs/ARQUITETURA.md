# Documentação Arquitetural e de Testes — Sistema de Gestão de Hábitos e Saúde (Sprint 07)

## 1. Arquitetura Proposta e Identificação dos Microsserviços (Partes 2.1 e 6.2)

A arquitetura evoluída do sistema de monitoramento de hábitos saudáveis foi projetada aplicando os princípios de *Domain-Driven Design* (DDD) e separação de responsabilidades (*Single Responsibility Principle*), dividindo o monolito original em **5 microsserviços de negócio independentes**, dos quais **3 foram selecionados para implementação prática nesta Sprint**.

| Microsserviço | Status na Sprint 07 | Porta | Responsabilidade Principal | Funcionalidades Oferecidas | Dados sob Responsabilidade (Persistência) | Principais Operações (Endpoints) | Dependências e Comunicação |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **`usuarios-service`** | **Implementado** | `8081` | Gestão de identidade, autenticação, dados biométricos (peso/idade) e conformidade com a LGPD. | Cadastro de usuário, autenticação de login, consulta de perfil, atualização de peso/idade e exclusão definitiva de conta (LGPD). | Banco H2 isolado (`db_usuarios`), tabela `usuarios` (`id`, `nome`, `email`, `senha`, `peso`, `idade`). | `POST /api/usuarios`<br>`GET /api/usuarios/{id}`<br>`PUT /api/usuarios/{id}/perfil`<br>`POST /api/usuarios/login`<br>`DELETE /api/usuarios/{id}` | Independente. Não depende de outros serviços para operar. |
| **`metas-service`** | **Implementado** | `8082` | Motor de cálculo e recomendação de metas diárias de saúde baseado em parâmetros biométricos. | Sugestão automática de meta hídrica (RN01: 35ml/kg), meta de sono por faixa etária (9h para <18 anos, 8h para adultos) e meta de treino (30 min), além de recálculo por variação de peso. | Banco H2 isolado (`db_metas`), tabela `metas` (`id`, `usuarioId`, `metaAguaMl`, `metaSonoHoras`, `metaTreinoMinutos`). | `POST /api/metas/sugerir`<br>`PUT /api/metas/usuario/{usuarioId}/recalcular`<br>`GET /api/metas/usuario/{usuarioId}` | Fornece dados de metas via REST para o `habitos-service` e (futuramente) para o `gamificacao-service`. |
| **`habitos-service`** | **Implementado** | `8083` | Registro diário de hábitos de saúde, monitoramento de humor e avaliação de desempenho diário. | Registro de consumo de água, horas de sono, tempo de treino e humor; listagem de histórico; geração de avaliação de progresso hídrico (%) e recomendação de higiene do sono (<7h). | Banco H2 isolado (`db_habitos`), tabela `registros_habitos` (`id`, `usuarioId`, `dataHora`, `qtdeAgua`, `horasSono`, `tempoTreino`, `estadoHumor`). | `POST /api/habitos`<br>`GET /api/habitos/usuario/{usuarioId}`<br>`GET /api/habitos/{registroId}/avaliacao` | **Consome o `metas-service` via REST** (`GET /api/metas/usuario/{usuarioId}`) para calcular o percentual de hidratação atingido no dia. |
| **`gamificacao-service`** | *Planejado (Arquitetura)* | `8084` | Engajamento do usuário por meio de sequências (*streaks*) e concessão de medalhas (*badges*). | Validação diária de ofensiva (RN02: incrementa streak se meta atingida ou zera em caso de falha) e concessão de medalhas ao completar 7 dias consecutivos. | Banco próprio previsto (`db_gamificacao`), tabela `conquistas_streak` (`id`, `usuarioId`, `nomeMedalha`, `streakAtual`). | `POST /api/gamificacao/{usuarioId}/validar-streak`<br>`GET /api/gamificacao/{usuarioId}/medalhas` | Prevê comunicação REST com `habitos-service` e `metas-service` para validar se o consumo diário superou a meta. |
| **`notificacoes-service`** | *Planejado (Arquitetura)* | `8085` | Agendamento e disparo de lembretes Push respeitando regras de bem-estar digital. | Configuração de horários de lembretes (água, treino) e bloqueio automático de envios durante o Horário Silencioso (RN04: entre 22h e 07h). | Banco próprio previsto (`db_notificacoes`), tabela `lembretes_config` (`id`, `usuarioId`, `tipo`, `horario`). | `POST /api/notificacoes`<br>`PUT /api/notificacoes/{id}/horario`<br>`POST /api/notificacoes/{id}/disparar` | Opera de forma desacoplada para envio de notificações Push. |

---

## 2. Justificativa Arquitetural (Partes 2.3 e 6.3)

### 2.1. Por que o sistema foi dividido nesses microsserviços?
O sistema monolítico original concentrava em um único processo responsabilidades com ciclos de vida, taxas de acesso e regras de negócio distintas: gestão cadastral/LGPD (`Usuario`), algoritmos biométricos (`CalculadoraMetas`), coleta diária de telemetria de hábitos e análise de desempenho (`RegistroHabitos` e `VisualizadorDesempenho`), regras de jogos/recompensas (`ConquistaBadge`) e mensageria de alertas (`SistemaNotificacao`). A divisão em 5 microsserviços permite que o núcleo de registro diário (`habitos-service`) e o cálculo de metas (`metas-service`) evoluam e escalem sem impactar o serviço de identidade (`usuarios-service`) ou os módulos periféricos de engajamento (`gamificacao-service` e `notificacoes-service`).

### 2.2. Quais critérios foram utilizados para separar suas responsabilidades?
Foram utilizados três critérios principais:
1. **Coesão Funcional e Contextos Delimitados (Bounded Contexts):** As classes `RegistroHabitos` e `VisualizadorDesempenho` foram unificadas no `habitos-service` porque operam diretamente sobre a mesma estrutura de dados temporais (o registro do dia e sua avaliação imediata de sono e hidratação), evitando a antiprática de criar um microsserviço anêmico apenas para visualização.
2. **Isolamento de Dados Sensíveis (LGPD):** O `usuarios-service` isola dados pessoais identificáveis (`nome`, `email`, `senha`), permitindo que os demais microsserviços operem apenas com o identificador numérico (`usuarioId`), aumentando a privacidade.
3. **Independência das Regras de Negócio:** As fórmulas de cálculo biométrico (RN01: 35ml/kg e faixas etárias de sono) foram isoladas no `metas-service`, permitindo alterar diretrizes médicas/nutricionais sem recompilar o serviço de usuários ou de hábitos.

### 2.3. Critérios para seleção dos três microsserviços implementados (`usuarios`, `metas` e `habitos`)
Os serviços `usuarios-service`, `metas-service` e `habitos-service` foram selecionados para implementação na Sprint 07 por formarem a **jornada essencial (Core Domain)** do produto: cadastrar o usuário, definir seus parâmetros biométricos ideais e acompanhar sua rotina diária de saúde comparando o realizado com o planejado.

### 2.4. Quais microsserviços precisam se comunicar e como ocorre essa comunicação? (Parte 3.2)
Na implementação realizada nesta Sprint, a comunicação ocorre de forma **síncrona via API REST sobre HTTP utilizando payloads em formato JSON**, por meio do componente `RestClient` do Spring Framework:
- **Serviço que inicia a comunicação:** `habitos-service` (porta `8083`), quando o cliente aciona o endpoint `GET /api/habitos/{registroId}/avaliacao`.
- **Serviço que recebe a requisição:** `metas-service` (porta `8082`).
- **Endpoint utilizado internamente:** `GET http://localhost:8082/api/metas/usuario/{usuarioId}`.
- **Dados enviados:** O parâmetro de rota `usuarioId` correspondente ao dono do registro de hábito.
- **Resposta recebida:** Objeto JSON (`MetaDTO`) contendo `{"usuarioId": 1, "metaAguaMl": 2975, "metaSonoHoras": 8, "metaTreinoMinutos": 30}`.
- **Tratamento de falhas de comunicação:** Caso o `metas-service` esteja indisponível (fora do ar) ou o usuário não possua meta cadastrada (HTTP 404), o `habitos-service` captura a exceção (`RestClientException` / `IllegalStateException`) no `HabitosController` e retorna o código **`HTTP 503 Service Unavailable`** com uma mensagem JSON estruturada informando a indisponibilidade temporária da dependência, evitando falhas não tratadas (*stack traces* expostos).

### 2.5. Como foi definida a responsabilidade sobre os dados? (Parte 3.3)
Foi adotado o padrão **Database per Service (Um Banco de Dados por Microsserviço)**. Cada um dos três serviços implementados possui sua própria instância de banco de dados relacional H2 persistida em arquivo local independente (`./data/db_usuarios`, `./data/db_metas` e `./data/db_habitos`). Nenhum microsserviço acessa tabelas de outro serviço via SQL/JPA; o compartilhamento de informações ocorre exclusivamente por chamadas HTTP REST utilizando o `usuarioId` como referência lógica.

### 2.6. Benefícios e dificuldades dessa arquitetura para o projeto
- **Benefícios:** Desacoplamento de código e banco de dados; facilidade para testar regras de negócio isoladamente com mocks; tolerância a falhas parciais (o usuário ainda consegue registrar seus hábitos diários na porta `8083` mesmo que o serviço de metas na porta `8082` esteja em manutenção); e escalabilidade independente.
- **Dificuldades:** Aumento da complexidade operacional (necessidade de gerenciar múltiplos processos e portas simultaneamente); latência de rede nas chamadas REST entre `habitos-service` e `metas-service`; e necessidade de tratar consistência eventual e falhas de rede (`HTTP 503`).

---

## 3. Documentação das APIs REST Implementadas (Parte 6.4)

### 3.1. Microsserviço de Usuários (`usuarios-service` — Porta `8081`)

| Método HTTP | Endpoint | Finalidade da Operação | Corpo da Requisição (JSON) | Exemplo de Resposta (JSON) | Códigos HTTP |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/usuarios` | Cadastra um novo usuário validando peso, idade e e-mail. | `{"nome": "Rafael", "email": "rafael@email.com", "senha": "123", "peso": 85.0, "idade": 20}` | `{"id": 1, "nome": "Rafael", "email": "rafael@email.com", "peso": 85.0, "idade": 20}` | `201 Created`<br>`400 Bad Request` |
| `GET` | `/api/usuarios/{id}` | Consulta os dados de perfil de um usuário pelo ID. | *N/A* | `{"id": 1, "nome": "Rafael", "email": "rafael@email.com", "peso": 85.0, "idade": 20}` | `200 OK`<br>`404 Not Found` |
| `PUT` | `/api/usuarios/{id}/perfil` | Atualiza o peso e a idade do usuário no perfil. | `{"peso": 80.0, "idade": 21}` | `{"id": 1, "nome": "Rafael", "email": "rafael@email.com", "peso": 80.0, "idade": 21}` | `200 OK`<br>`400 Bad Request` |
| `POST` | `/api/usuarios/login` | Valida as credenciais de acesso do usuário. | `{"email": "rafael@email.com", "senha": "123"}` | `{"mensagem": "Login realizado com sucesso."}` | `200 OK`<br>`401 Unauthorized` |
| `DELETE` | `/api/usuarios/{id}` | Exclui definitivamente a conta do usuário conforme a LGPD. | *N/A* | `{"mensagem": "Conta excluída definitivamente conforme LGPD."}` | `200 OK`<br>`404 Not Found` |

### 3.2. Microsserviço de Metas (`metas-service` — Porta `8082`)

| Método HTTP | Endpoint | Finalidade da Operação | Corpo da Requisição (JSON) | Exemplo de Resposta (JSON) | Códigos HTTP |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/metas/sugerir` | Calcula e salva metas diárias (RN01: 35ml/kg de água, 8h/9h sono, 30min treino). | `{"usuarioId": 1, "peso": 85.0, "idade": 20}` | `{"id": 1, "usuarioId": 1, "metaAguaMl": 2975, "metaSonoHoras": 8, "metaTreinoMinutos": 30}` | `201 Created`<br>`400 Bad Request` |
| `PUT` | `/api/metas/usuario/{usuarioId}/recalcular` | Recalcula a meta diária de água com base no novo peso corporal. | `{"novoPeso": 80.0}` | `{"id": 1, "usuarioId": 1, "metaAguaMl": 2800, "metaSonoHoras": 8, "metaTreinoMinutos": 30}` | `200 OK`<br>`400 Bad Request` |
| `GET` | `/api/metas/usuario/{usuarioId}` | Consulta as metas ativas de um usuário (consumido pelo `habitos-service`). | *N/A* | `{"id": 1, "usuarioId": 1, "metaAguaMl": 2975, "metaSonoHoras": 8, "metaTreinoMinutos": 30}` | `200 OK`<br>`404 Not Found` |

### 3.3. Microsserviço de Hábitos (`habitos-service` — Porta `8083`)

| Método HTTP | Endpoint | Finalidade da Operação | Corpo da Requisição (JSON) | Exemplo de Resposta (JSON) | Códigos HTTP |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/habitos` | Registra o consumo diário de água, horas de sono, treino e estado de humor. | `{"usuarioId": 1, "qtdeAgua": 3000, "horasSono": 6.5, "tempoTreino": 45, "estadoHumor": "Feliz/Energético"}` | `{"id": 1, "usuarioId": 1, "qtdeAgua": 3000, "horasSono": 6.5, "tempoTreino": 45, "estadoHumor": "Feliz/Energético"}` | `201 Created`<br>`400 Bad Request` |
| `GET` | `/api/habitos/usuario/{usuarioId}` | Lista o histórico de registros diários de um usuário. | *N/A* | `[{"id": 1, "usuarioId": 1, "qtdeAgua": 3000, ...}]` | `200 OK` |
| `GET` | `/api/habitos/{registroId}/avaliacao` | **Integra via REST com `metas-service`**, calcula o % de hidratação e gera dica de higiene do sono. | *N/A* | `{"usuarioId": 1, "aguaConsumidaMl": 3000, "metaAguaMl": 2975, "progressoHidratacaoPercentual": 100.8, "metaAguaAtingida": true, "dicaHigieneSono": "Dica: Evite telas 1h antes de dormir..."}` | `200 OK`<br>`404 Not Found`<br>`503 Service Unavailable` |

---

## 4. Documentação dos 12 Testes Unitários Automatizados (Parte 6.5)

Os testes unitários foram implementados com **JUnit 5** e **Mockito**, isolando a camada de regras de negócio (`Service`) de bancos de dados reais e simulando a comunicação HTTP externa (`MetasClient`).

| # | Microsserviço | Classe de Teste | Funcionalidade | Cenário Testado (Método) | Resultado Esperado |
| :-: | :--- | :--- | :--- | :--- | :--- |
| **01** | `usuarios-service` | `UsuarioServiceTest` | Criar usuário | Dados válidos (`deveCriarUsuarioComDadosValidos`) | Usuário salvo e retornado com sucesso. |
| **02** | `usuarios-service` | `UsuarioServiceTest` | Criar usuário | Peso inválido/negativo (`deveRejeitarUsuarioComPesoInvalido`) | Operação rejeitada com `IllegalArgumentException`. |
| **03** | `usuarios-service` | `UsuarioServiceTest` | Autenticar login | Credenciais corretas e senha incorreta (`deveValidarCredenciaisDeLoginCorretamente`) | Retorna `true` para senha correta e `false` para incorreta. |
| **04** | `usuarios-service` | `UsuarioServiceTest` | Atualizar perfil | Novos dados de peso e idade válidos (`deveAtualizarPerfilComSucesso`) | Peso (80kg) e idade (21) atualizados corretamente. |
| **05** | `metas-service` | `CalculadoraMetasServiceTest` | Sugerir metas (RN01) | Usuário adulto de 85kg e 20 anos (`deveSugerirMetasParaAdultoCorretamente`) | Calcula 2975ml de água (`85 * 35`), 8h de sono e 30min de treino. |
| **06** | `metas-service` | `CalculadoraMetasServiceTest` | Sugerir metas (Idade) | Usuário menor de idade com 16 anos (`deveSugerirNoveHorasDeSonoParaMenorDeIdade`) | Atribui meta de 9 horas de sono e 2100ml de água. |
| **07** | `metas-service` | `CalculadoraMetasServiceTest` | Recalcular metas | Novo peso corporal de 80kg (`deveRecalcularMetaAguaComNovoPeso`) | Meta de água recalculada para 2800ml (`80 * 35`). |
| **08** | `metas-service` | `CalculadoraMetasServiceTest` | Validar cálculo | Peso igual a zero ou negativo (`deveRejeitarCalculoComPesoOuIdadeInvalidos`) | Operação rejeitada com `IllegalArgumentException`. |
| **09** | `habitos-service` | `HabitosServiceTest` | Salvar hábito diário | Dados válidos de água, sono, treino e humor (`deveSalvarRegistroValido`) | Registro persistido com sucesso. |
| **10** | `habitos-service` | `HabitosServiceTest` | Validar horas de sono | Horas de sono acima de 24h (`deveRejeitarHorasDeSonoInvalidas`) | Operação rejeitada com `IllegalArgumentException`. |
| **11** | `habitos-service` | `HabitosServiceTest` | Avaliar desempenho (Integração Mock) | Consumo de 3000ml para meta de 2975ml e 6.5h de sono (`deveAvaliarDesempenhoDiarioComMetaAtingidaEAvisoDeSono`) | Calcula 100.8% de hidratação, `metaAguaAtingida = true` e alerta de higiene do sono. |
| **12** | `habitos-service` | `HabitosServiceTest` | Avaliar desempenho | ID de registro inexistente (`deveFalharQuandoRegistroNaoExistir`) | Lança `IllegalArgumentException` sem acionar o serviço externo. |