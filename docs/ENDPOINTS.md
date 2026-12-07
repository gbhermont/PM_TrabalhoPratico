# Endpoints da API

Base: aplicação Spring Boot (porta padrão 8080). Erros padronizados via `ErroResposta`
(400 = regra de negócio/validação/filtro inválido, 404 = recurso não encontrado).

## /pacientes

| Método | Rota             | Status sucesso | Erros        |
|--------|------------------|----------------|--------------|
| POST   | /pacientes       | 201 + Location | 400          |
| GET    | /pacientes       | 200            | -            |
| GET    | /pacientes/{id}  | 200            | 404          |
| PUT    | /pacientes/{id}  | 200            | 400, 404     |
| DELETE | /pacientes/{id}  | 204            | 404          |

## /profissionais

| Método | Rota                             | Status sucesso | Erros        |
|--------|----------------------------------|----------------|--------------|
| POST   | /profissionais                   | 201 + Location | 400          |
| GET    | /profissionais?especialidade=    | 200            | 400 (filtro) |
| GET    | /profissionais/{id}              | 200            | 404          |
| PUT    | /profissionais/{id}              | 200            | 400, 404     |
| DELETE | /profissionais/{id}              | 204            | 404          |
| POST   | /profissionais/{id}/procedimentos| 201            | 400, 404     |
| GET    | /profissionais/{id}/procedimentos| 200            | 400, 404     |

## /consultas (atendimentos: rotina, especializada, emergência, cirúrgico)

| Método | Rota                              | Status sucesso | Erros        |
|--------|-----------------------------------|----------------|--------------|
| POST   | /consultas                        | 201 + Location | 400, 404     |
| GET    | /consultas?tipo=&pacienteId=&profissionalId=&situacao= | 200 | 400 (filtro) |
| GET    | /consultas/emergencias            | 200            | -            |
| GET    | /consultas/{id}                   | 200            | 404          |
| PATCH  | /consultas/{id}/situacao          | 200            | 400, 404     |
| PATCH  | /consultas/{id}/observacoes       | 200            | 400, 404     |
| POST   | /consultas/{id}/encaminhamento    | 201 + Location | 400, 404     |

`GET /consultas/emergencias` retorna a fila de emergência: apenas atendimentos de
emergência, ordenados por prioridade em ordem decrescente (`CRITICA`, `ALTA`,
`MODERADA`, `BAIXA`); entre iguais, por ordem de chegada (id). Cada item tem o mesmo
formato de um atendimento retornado por `GET /consultas`.

`PATCH /consultas/{id}/observacoes` registra uma observação. Corpo:
`{ "texto": "...", "momento": "PRE_OPERATORIA|POS_OPERATORIA" }`. O `texto` é
obrigatório; `momento` só é usado (e exigido) em procedimentos cirúrgicos. Nas consultas
a observação só é aceita em `EM_ATENDIMENTO` ou `CONCLUIDA`; na cirurgia, a pré-operatória
só antes do início (`AGENDADO`) e a pós-operatória durante ou após (`EM_ANDAMENTO`,
`CONCLUIDO`); atendimentos de emergência não têm observações. O atendimento retornado
passa a incluir o campo `observacoesMedicas` (preenchido apenas para consultas).

## /internacoes

| Método | Rota                        | Status sucesso | Erros        |
|--------|-----------------------------|----------------|--------------|
| POST   | /internacoes                | 201 + Location | 400, 404     |
| GET    | /internacoes?pacienteId=    | 200            | 404 (paciente)|
| GET    | /internacoes/{id}           | 200            | 404          |
| PUT    | /internacoes/{id}/alta      | 200            | 400, 404     |

Sem DELETE: o histórico de internação não é apagado.

## /salas (salas cirúrgicas)

| Método | Rota                        | Status sucesso | Erros        |
|--------|-----------------------------|----------------|--------------|
| POST   | /salas                      | 201 + Location | 400          |
| GET    | /salas?areaCirurgica=       | 200            | 400 (filtro) |
| GET    | /salas/{id}                 | 200            | 404          |
| PUT    | /salas/{id}                 | 200            | 400, 404     |
| DELETE | /salas/{id}                 | 204            | 400, 404     |

O procedimento cirúrgico (`POST /consultas` com `tipo=CIRURGICO`) exige `salaId`.
A sala tem uma área cirúrgica; o cirurgião responsável precisa atuar nessa mesma
área, e a sala não pode ter dois procedimentos ativos no mesmo período (mesma
data e horário).

## /quartos

| Método | Rota                        | Status sucesso | Erros        |
|--------|-----------------------------|----------------|--------------|
| POST   | /quartos                    | 201 + Location | 400          |
| GET    | /quartos?tipo=&situacao=    | 200            | 400 (filtro) |
| GET    | /quartos/{id}               | 200            | 404          |
| PUT    | /quartos/{id}               | 200            | 400, 404     |
| DELETE | /quartos/{id}               | 204            | 400, 404     |

## /indicadores

Indicadores gerenciais (somente leitura). Uma consulta conta como **realizada**
quando sua situação é `CONCLUIDA`.

| Método | Rota                                              | Status sucesso | Erros        |
|--------|---------------------------------------------------|----------------|--------------|
| GET    | /indicadores/consultas-realizadas?inicio=&fim=    | 200            | 400 (datas)  |
| GET    | /indicadores/atendimentos-por-modalidade          | 200            | -            |
| GET    | /indicadores/quartos                              | 200            | -            |
| GET    | /indicadores/atendimentos-por-profissional        | 200            | -            |

### GET /indicadores/consultas-realizadas

Parâmetros obrigatórios `inicio` e `fim` no formato ISO `yyyy-MM-dd`; o intervalo é
inclusivo nas duas pontas. Data em formato inválido ou `fim` anterior a `inicio`
retornam 400. Resposta:

```json
{ "total": 7 }
```

### GET /indicadores/atendimentos-por-modalidade

Contagem de atendimentos por modalidade. As chaves são os valores de
`TipoAtendimento` (`ROTINA`, `ESPECIALIZADA`, `EMERGENCIA`, `CIRURGICO`); modalidades
sem atendimentos são omitidas.

```json
{ "ROTINA": 12, "ESPECIALIZADA": 5, "EMERGENCIA": 3, "CIRURGICO": 2 }
```

### GET /indicadores/quartos

Quantidade de quartos disponíveis e ocupados.

```json
{ "disponiveis": 8, "ocupados": 4 }
```

### GET /indicadores/atendimentos-por-profissional

Contagem de atendimentos por profissional responsável, com o nome do profissional
como chave. Emergências que ainda não têm médico definido são ignoradas.

```json
{ "Dra. Ana Lima": 9, "Dr. João Souza": 4 }
```
