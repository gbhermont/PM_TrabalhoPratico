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
  `spring-boot-starter-validation` (validação de beans) e `spring-boot-starter-thymeleaf`.
- Testes com JUnit 5 (Jupiter), Mockito e MockMvc.
- Front-end estático em HTML, CSS e JavaScript puro, sem frameworks
  (`src/main/resources/static`).

Persistência: os dados ficam apenas em memória. Os repositórios estendem
`RepositorioEmMemoria`, que guarda as entidades em um `ConcurrentHashMap`; portanto, tudo é
perdido ao reiniciar a aplicação. Não há banco de dados configurado no `pom.xml`.

## Como executar

A partir da pasta `SistemaHospitalar/`, no PowerShell:

```powershell
# subir a aplicação
.\mvnw.cmd spring-boot:run

# rodar os testes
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
| `agendamento-consulta.html` | Agenda um atendimento (rotina, especializada, emergência ou cirúrgico) | `GET /pacientes`, `GET /profissionais`, `POST /consultas` |
| `atendimentos.html` | Lista, filtra e altera a situação dos atendimentos | `GET /pacientes`, `GET /profissionais`, `GET /consultas`, `PATCH /consultas/{id}/situacao` |
| `registro-internacao.html` | Registra internações e dá alta | `GET /pacientes`, `GET /profissionais`, `GET /quartos?situacao=DISPONIVEL`, `GET /internacoes`, `POST /internacoes`, `PUT /internacoes/{id}/alta` |
| `historico-medico.html` | Consulta o histórico de um paciente | `GET /pacientes`, `GET /profissionais`, `GET /pacientes/{id}`, `GET /consultas?pacienteId=`, `GET /internacoes?pacienteId=` |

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
        │   │   ├── repository/    repositórios em memória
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
