# Cartões CRC — Profissionais de saúde

Cartões Classe–Responsabilidade–Colaborador do pacote `model/profissional`. As
responsabilidades descrevem o que cada classe sabe e faz; os colaboradores são as
classes com que ela interage.

## ProfissionalSaude (abstrata)

| Responsabilidades | Colaboradores |
| --- | --- |
| Guardar dados comuns: nome, registro profissional, telefone e e-mail | Validacoes |
| Expor a categoria e a especialidade (abstratos, definidos nas subclasses) | CategoriaProfissional, Especialidade |
| Manter a lista de atendimentos e informar disponibilidade em uma data e horário | Atendimento, Consulta |
| Vincular um atendimento à sua agenda | Atendimento |

## ClinicoGeral

| Responsabilidades | Colaboradores |
| --- | --- |
| Ser a categoria `CLINICO_GERAL`; sua especialidade é `CLINICA_GERAL` | CategoriaProfissional, Especialidade |
| Encaminhar um paciente a um especialista, criando uma consulta especializada | Especialista, ConsultaEspecializada, Paciente |

## Especialista

| Responsabilidades | Colaboradores |
| --- | --- |
| Ser a categoria `ESPECIALISTA` e atuar em uma especialidade específica | CategoriaProfissional, Especialidade |
| Recusar `CLINICA_GERAL` como especialidade | RegraDeNegocioException |

## Cirurgiao

| Responsabilidades | Colaboradores |
| --- | --- |
| Ser a categoria `CIRURGIAO` e ter uma área cirúrgica de atuação | CategoriaProfissional, Especialidade |
| Registrar os procedimentos que realizou e expor esse histórico | RegistroProcedimento, Paciente |

## RegistroProcedimento (record)

| Responsabilidades | Colaboradores |
| --- | --- |
| Representar um procedimento realizado: data, paciente e descrição | Paciente, Validacoes |
| Validar que data, paciente e descrição estão presentes | Validacoes |
