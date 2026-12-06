# Cartões CRC — Modalidades de atendimento

Cartões Classe–Responsabilidade–Colaborador do pacote `model/atendimento`. As quatro
modalidades especializam `Atendimento`: consulta de rotina, consulta especializada,
atendimento de emergência e procedimento cirúrgico.

## Atendimento (abstrata)

| Responsabilidades | Colaboradores |
| --- | --- |
| Guardar paciente, profissional (opcional), data, horário e motivo | Paciente, ProfissionalSaude, Validacoes |
| Validar as condições da modalidade (`validar`, abstrato) | RegraDeNegocioException |
| Registrar o atendimento: validar, conferir disponibilidade e vincular paciente/profissional | Paciente, ProfissionalSaude, AtendimentoIndisponivelException |
| Informar se ocupa a agenda (`estaAtivo`, abstrato) | — |

## Consulta (abstrata)

| Responsabilidades | Colaboradores |
| --- | --- |
| Controlar a situação com transições válidas (agendada até concluída) | SituacaoConsulta, RegraDeNegocioException |
| Revalidar a modalidade ao confirmar ou iniciar o atendimento | — |
| Registrar observações médicas durante ou após a consulta | Validacoes |

## ConsultaRotina

| Responsabilidades | Colaboradores |
| --- | --- |
| Consulta de clínico geral; exige um `ClinicoGeral` como responsável | ClinicoGeral, ProfissionalIncompativelException |

## ConsultaEspecializada

| Responsabilidades | Colaboradores |
| --- | --- |
| Consulta de especialista em uma especialidade | Especialidade, Especialista |
| Exigir que a especialidade do profissional seja compatível com a da consulta | ProfissionalIncompativelException |

## AtendimentoEmergencia

| Responsabilidades | Colaboradores |
| --- | --- |
| Nascer sem médico, aguardando avaliação, classificado por prioridade | Prioridade, StatusEmergencia |
| Iniciar com um médico e depois concluir o atendimento | ProfissionalSaude, RegraDeNegocioException |
| Reclassificar a prioridade enquanto aguarda avaliação | Prioridade |

## ProcedimentoCirurgico

| Responsabilidades | Colaboradores |
| --- | --- |
| Agendar e executar uma cirurgia; guardar data/horário previstos e efetivos | TipoCirurgia, StatusProcedimento |
| Exigir um cirurgião cuja área seja compatível com a da sala | Cirurgiao, SalaCirurgica, ProfissionalIncompativelException |
| Reservar a sala e evitar sobreposição de horário | SalaCirurgica, AtendimentoIndisponivelException |
| Ao concluir, registrar o procedimento no histórico do cirurgião | Cirurgiao, RegistroProcedimento |
