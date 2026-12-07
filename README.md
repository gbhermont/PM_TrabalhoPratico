# Sistema Hospitalar

Sistema de gestão hospitalar que cobre o cadastro de pacientes, profissionais de saúde e
quartos, além do agendamento e acompanhamento de atendimentos (consultas, emergências e
procedimentos cirúrgicos) e do registro de internações. Trabalho prático da disciplina de
Programação Modular, PUC Minas, Engenharia de Software.

## Integrantes

David Aurélio Pedrosa  
Daniel Eiji Serra Tsuruga  
Gabriel de Souza Junqueira Hermont  
Arthur Moraes Braga Araujo

## Tecnologias

- Spring Boot 4.1.1 (herdado de `spring-boot-starter-parent`).
- Java 25 (`java.version` no `pom.xml`).
- Maven, via wrapper (`mvnw` / `mvnw.cmd`).
- Dependências de runtime: `spring-boot-starter-webmvc` (web MVC),
  `spring-boot-starter-validation` (validação de beans), `spring-boot-starter-thymeleaf` e
  `spring-boot-starter-data-mongodb` (persistência).
- Testes com JUnit 5 (Jupiter), Mockito e MockMvc.
- Front-end estático em HTML, CSS e JavaScript puro, sem frameworks
  (`src/main/resources/static`).

### Persistência

O armazenamento é plugável, escolhido por perfil do Spring:

- **Sem perfil ativo (padrão):** os dados ficam em memória. Os repositórios usam o
  `ArmazenamentoEmMemoria` (um `ConcurrentHashMap`), então tudo é perdido ao reiniciar. É
  o modo usado pelos testes.
- **Perfil `mongo`:** os dados são persistidos no MongoDB (Atlas). O domínio não é anotado;
  uma camada de persistência separada (`repository/mongo`) traduz cada agregado para um
  documento e reconstrói o grafo de objetos ao carregar, de modo que as regras de
  disponibilidade continuem valendo após um reinício. Os identificadores permanecem `Long`
  sequenciais, gerados por uma coleção de contadores.

A URI de conexão (com usuário, senha e banco) **não** fica no repositório: ela é lida da
variável de ambiente `SPRING_DATA_MONGODB_URI`. No Spring Boot 4, a propriedade de conexão
é `spring.mongodb.uri` (ver `application-mongo.properties`).

## Como executar

A partir da pasta `SistemaHospitalar/`, no PowerShell:

```powershell
# subir a aplicação em memória (dados perdidos ao reiniciar)
.\mvnw.cmd spring-boot:run

# subir a aplicação persistindo no MongoDB Atlas
$env:SPRING_DATA_MONGODB_URI = "mongodb+srv://usuario:senha@cluster/sistema_hospitalar?retryWrites=true&w=majority"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mongo"

# rodar os testes (sempre em memória, sem depender do banco)
.\mvnw.cmd test
```

Requisito: JDK 25 (conforme `java.version` do `pom.xml`).

A aplicação fica disponível em http://localhost:8080. O `application.properties` não define
`server.port`, então vale a porta padrão 8080.

## Telas do sistema

As páginas estão em `src/main/resources/static/pages`.

| Arquivo | Função | Endpoints usados |
| --- | --- | --- |
| `cadastro-paciente.html` | Cadastra um paciente | `POST /pacientes` |
| `cadastro-profissional.html` | Cadastra um profissional de saúde | `POST /profissionais` |
| `cadastro-quarto.html` | Cadastra um quarto | `POST /quartos` |
| `agendamento-consulta.html` | Agenda um atendimento (rotina, especializada, emergência ou cirúrgico); para procedimento, escolhe a sala cirúrgica | `GET /pacientes`, `GET /profissionais`, `GET /salas`, `POST /consultas` |
| `atendimentos.html` | Lista, filtra e altera a situação dos atendimentos; registra observações; tem o modo "Fila de emergência" | `GET /pacientes`, `GET /profissionais`, `GET /consultas`, `GET /consultas/emergencias`, `PATCH /consultas/{id}/situacao`, `PATCH /consultas/{id}/observacoes` |
| `registro-internacao.html` | Registra internações e dá alta | `GET /pacientes`, `GET /profissionais`, `GET /quartos?situacao=DISPONIVEL`, `GET /internacoes`, `POST /internacoes`, `PUT /internacoes/{id}/alta` |
| `cadastro-sala.html` | Cadastra salas cirúrgicas e lista as existentes | `GET /salas`, `POST /salas` |
| `historico-medico.html` | Consulta o histórico de um paciente | `GET /pacientes`, `GET /profissionais`, `GET /pacientes/{id}`, `GET /consultas?pacienteId=`, `GET /internacoes?pacienteId=` |
| `indicadores.html` | Exibe os indicadores gerenciais | `GET /indicadores/consultas-realizadas`, `GET /indicadores/atendimentos-por-modalidade`, `GET /indicadores/quartos`, `GET /indicadores/atendimentos-por-profissional` |

A `index.html` é a página inicial, com as áreas do sistema agrupadas. O menu lateral de
navegação é gerado por `js/nav.js` e incluído em todas as páginas.

## API REST

Recursos expostos pelos controladores:

- `/pacientes` — pacientes.
- `/profissionais` — profissionais de saúde.
- `/consultas` — atendimentos (consultas, emergências e procedimentos cirúrgicos),
  incluindo a fila de emergência em `/consultas/emergencias`.
- `/internacoes` — internações.
- `/quartos` — quartos.
- `/salas` — salas cirúrgicas.
- `/indicadores` — indicadores gerenciais (consultas realizadas por período,
  atendimentos por modalidade, ocupação de quartos e atendimentos por profissional).

A relação detalhada de rotas, parâmetros e corpos está em
[docs/ENDPOINTS.md](docs/ENDPOINTS.md).

## Regras de negócio implementadas

- Profissionais têm três categorias (pacote `model/profissional`): clínico geral,
  especialista e cirurgião.
- Atendimentos têm quatro modalidades (pacote `model/atendimento`): consulta de rotina,
  consulta especializada, atendimento de emergência e procedimento cirúrgico.
- Situação da consulta (`SituacaoConsulta`) com transições controladas:
  `AGENDADA → CONFIRMADA | CANCELADA | NAO_COMPARECEU`;
  `CONFIRMADA → EM_ATENDIMENTO | CANCELADA | NAO_COMPARECEU`;
  `EM_ATENDIMENTO → CONCLUIDA | CANCELADA`;
  `CONCLUIDA`, `CANCELADA` e `NAO_COMPARECEU` são finais.
- Status da emergência (`StatusEmergencia`): `AGUARDANDO_AVALIACAO`, `EM_ATENDIMENTO`,
  `CONCLUIDO`.
- Status do procedimento cirúrgico (`StatusProcedimento`) com transições:
  `AGENDADO → EM_ANDAMENTO | CANCELADO`; `EM_ANDAMENTO → CONCLUIDO | CANCELADO`;
  `CONCLUIDO` e `CANCELADO` são finais (um procedimento não chega a concluído sem ser
  iniciado).
- Tipos de quarto (`TipoQuarto`) com faixa de capacidade validada: Individual 1,
  Enfermaria 2 a 6, UTI 1 a 2, Isolamento 1.
- A internação ocupa uma vaga do quarto ao ser criada e libera a vaga ao registrar a alta
  (`Internacao`).
- Fila de emergência: `GET /consultas/emergencias` lista os atendimentos de emergência
  ordenados pela prioridade (`Prioridade.getNivel()`) em ordem decrescente, do mais ao
  menos urgente.
- Indicadores (pacote `service/IndicadorService`): consultas realizadas (situação
  `CONCLUIDA`) num período, atendimentos por modalidade, quartos disponíveis e ocupados,
  e atendimentos por profissional (emergências sem médico não entram nesse total).
- Disponibilidade de agenda: ao registrar um atendimento (`Atendimento.registrar`),
  nem o paciente (`Paciente.estaDisponivel`) nem o profissional
  (`ProfissionalSaude.estaDisponivel`) podem ter outro atendimento ativo na mesma data e
  horário; atendimentos cancelados, concluídos ou com não comparecimento não ocupam a agenda.
- Sala cirúrgica (`SalaCirurgica`): todo procedimento cirúrgico exige uma sala
  (`ProcedimentoCirurgico`); a sala não pode ter dois procedimentos ativos na mesma data e
  horário (`SalaCirurgica.estaDisponivel`); e a área cirúrgica do cirurgião deve coincidir
  com a da sala.
- Exceções de negócio (pacote `exception`), todas estendendo `RegraDeNegocioException` e
  convertidas em HTTP 400 pelo `GlobalExceptionHandler`:
  `AtendimentoIndisponivelException` (horário de paciente, profissional ou sala já ocupado),
  `ProfissionalIncompativelException` (responsável não é cirurgião ou atua em área diferente
  da sala) e `QuartoSemVagasException` (tentativa de ocupar um quarto sem vaga).
- Registro de observações (`PATCH /consultas/{id}/observacoes`): nas consultas
  (`Consulta.registrarObservacoes`) só em atendimento ou concluída; na cirurgia
  (`ProcedimentoCirurgico`) a pré-operatória só antes do início e a pós-operatória durante
  ou após o procedimento; atendimentos de emergência não possuem observações.
- Interfaces funcionais: filtragem e ordenação genéricas com `Predicate` e `Comparator`
  em `util/Filtros`, usadas por `AtendimentoService` e `QuartoService`; os indicadores
  agregam os dados com `Function` e `Collectors.groupingBy` (`IndicadorService`).

## Estrutura de pastas

```
PM_TrabalhoPratico/
├── docs/                      documentação (endpoints, diagramas, cartões CRC)
├── README.md
└── SistemaHospitalar/         projeto Spring Boot (Maven wrapper)
    └── src/
        ├── main/
        │   ├── java/com/example/SistemaHospitalar/
        │   │   ├── config/        configuração (ex.: relógio)
        │   │   ├── controller/    controladores REST
        │   │   ├── dto/           objetos de requisição e resposta
        │   │   ├── exception/     exceções e tratamento global de erros
        │   │   ├── model/         entidades, enums e regras de domínio
        │   │   ├── repository/    repositórios (armazenamento em memória ou MongoDB)
        │   │   │   └── mongo/      camada de persistência MongoDB (documentos e mapeadores)
        │   │   └── service/       serviços de aplicação
        │   └── resources/static/  front-end (HTML, CSS, JavaScript)
        └── test/                  testes automatizados
```

## Testes

A partir de `SistemaHospitalar/`:

```powershell
.\mvnw.cmd test
```

A suíte cobre model, repository, service, controller e tratamento de erros.

## Documentação

- [docs/ENDPOINTS.md](docs/ENDPOINTS.md)
- [docs/Diagrama de Classes.puml](docs/Diagrama%20de%20Classes.puml)
- [docs/Diagrama de Classes.pdf](docs/Diagrama%20de%20Classes.pdf)
- [docs/Diagrama de Classes S2.pdf](docs/Diagrama%20de%20Classes%20S2.pdf)
- [docs/Cartão CRC.docx](docs/Cart%C3%A3o%20CRC.docx)
- [docs/CRC-Profissionais.md](docs/CRC-Profissionais.md)
- [docs/CRC-Modalidades.md](docs/CRC-Modalidades.md)
