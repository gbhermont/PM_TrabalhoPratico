// Listagem, filtro e mudança de situação de atendimentos.
(function () {
    var modo = "todos"; // "todos" | "fila"
    var atendimentoObservacao = null; // atendimento aberto no diálogo
    var momentoObservacao = null;     // null | "PRE_OPERATORIA" | "POS_OPERATORIA"

    function el(id) {
        return document.getElementById(id);
    }

    // Quando há observação a registrar, retorna { momento, titulo, textoAtual }; senão null.
    function observacaoDisponivel(a) {
        if (a.tipo === "ROTINA" || a.tipo === "ESPECIALIZADA") {
            if (a.situacao === "EM_ATENDIMENTO" || a.situacao === "CONCLUIDA") {
                return { momento: null, titulo: "Observações da consulta", textoAtual: a.observacoesMedicas };
            }
            return null;
        }
        if (a.tipo === "CIRURGICO") {
            if (a.situacao === "AGENDADO") {
                return {
                    momento: "PRE_OPERATORIA",
                    titulo: "Observações pré-operatórias",
                    textoAtual: a.observacoesPreOperatorias
                };
            }
            if (a.situacao === "EM_ANDAMENTO" || a.situacao === "CONCLUIDO") {
                return {
                    momento: "POS_OPERATORIA",
                    titulo: "Observações pós-operatórias",
                    textoAtual: a.observacoesPosOperatorias
                };
            }
            return null;
        }
        return null;
    }

    function formatarDataHora(iso) {
        if (!iso) {
            return "—";
        }
        var partes = String(iso).split("T");
        if (partes.length < 2) {
            return iso;
        }
        var d = partes[0].split("-");
        var h = partes[1].split(":");
        if (d.length !== 3 || h.length < 2) {
            return iso;
        }
        return d[2] + "/" + d[1] + "/" + d[0] + " " + h[0] + ":" + h[1];
    }

    // Retorna texto (string) ou um nó (etiqueta de prioridade na emergência).
    function detalhe(a) {
        if (a.tipo === "ESPECIALIZADA") {
            return a.especialidade ? rotuloEspecialidade(a.especialidade) : "—";
        }
        if (a.tipo === "EMERGENCIA") {
            return a.prioridade
                ? criarEtiqueta(rotuloPrioridade(a.prioridade), classePrioridade(a.prioridade))
                : "—";
        }
        if (a.tipo === "CIRURGICO") {
            var desc = a.descricao || "";
            var tc = a.tipoCirurgia ? "(" + rotuloTipoCirurgia(a.tipoCirurgia) + ")" : "";
            var txt = (desc + " " + tc).trim();
            return txt || "—";
        }
        return a.motivo || "—";
    }

    // Célula que aceita texto ou um nó do DOM.
    function criarCelulaConteudo(conteudo) {
        var td = document.createElement("td");
        if (conteudo && conteudo.nodeType) {
            td.appendChild(conteudo);
        } else {
            td.textContent = conteudo;
        }
        return td;
    }

    // Transições oferecidas pela UI conforme tipo e situação atual.
    function acoesDisponiveis(a) {
        var t = a.tipo;
        var s = a.situacao;
        if (t === "ROTINA" || t === "ESPECIALIZADA") {
            if (s === "AGENDADA") {
                return [["Confirmar", "CONFIRMADA"], ["Cancelar", "CANCELADA"], ["Não compareceu", "NAO_COMPARECEU"]];
            }
            if (s === "CONFIRMADA") {
                return [["Iniciar", "EM_ATENDIMENTO"], ["Cancelar", "CANCELADA"], ["Não compareceu", "NAO_COMPARECEU"]];
            }
            if (s === "EM_ATENDIMENTO") {
                return [["Concluir", "CONCLUIDA"], ["Cancelar", "CANCELADA"]];
            }
            return [];
        }
        if (t === "EMERGENCIA") {
            if (s === "AGUARDANDO_AVALIACAO") {
                return [["Iniciar", "EM_ATENDIMENTO"]];
            }
            if (s === "EM_ATENDIMENTO") {
                return [["Concluir", "CONCLUIDO"]];
            }
            return [];
        }
        if (t === "CIRURGICO") {
            if (s === "AGENDADO") {
                return [["Iniciar", "EM_ANDAMENTO"], ["Cancelar", "CANCELADO"]];
            }
            if (s === "EM_ANDAMENTO") {
                return [["Concluir", "CONCLUIDO"], ["Cancelar", "CANCELADO"]];
            }
            return [];
        }
        return [];
    }

    function montarQuery() {
        var params = [];
        var filtros = {
            tipo: el("filtroTipo").value,
            situacao: el("filtroSituacao").value,
            pacienteId: el("filtroPaciente").value,
            profissionalId: el("filtroProfissional").value
        };
        Object.keys(filtros).forEach(function (chave) {
            var valor = filtros[chave].trim();
            if (valor !== "") {
                params.push(encodeURIComponent(chave) + "=" + encodeURIComponent(valor));
            }
        });
        return params.length ? "?" + params.join("&") : "";
    }

    function criarCelula(texto) {
        var td = document.createElement("td");
        td.textContent = texto;
        return td;
    }

    async function alterarSituacao(a, novaSituacao, botoesLinha) {
        limparMensagem();

        var corpo = { situacao: novaSituacao };
        if (a.tipo === "EMERGENCIA" && novaSituacao === "EM_ATENDIMENTO") {
            var medico = el("medicoEmergencia").value.trim();
            if (medico === "") {
                mostrarMensagem("erro", "Selecione o médico");
                return;
            }
            corpo.profissionalId = Number(medico);
        }

        botoesLinha.forEach(function (b) { b.disabled = true; });
        try {
            await api("PATCH", "/consultas/" + a.id + "/situacao", corpo);
            mostrarMensagem("sucesso", "Atendimento " + a.id + ": situação alterada");
            await carregarLista();
        } catch (e) {
            mostrarMensagem("erro", e.message);
            botoesLinha.forEach(function (b) { b.disabled = false; });
        }
    }

    function montarLinha(a) {
        var tr = document.createElement("tr");
        if (a.tipo === "EMERGENCIA" && a.prioridade === "CRITICA" && a.situacao !== "CONCLUIDO") {
            tr.className = "urgente";
        }
        tr.appendChild(criarCelula(a.id));
        tr.appendChild(criarCelula(rotuloTipoAtendimento(a.tipo)));
        tr.appendChild(criarCelula(a.pacienteNome || "—"));
        tr.appendChild(criarCelula(a.profissionalNome || "—"));
        tr.appendChild(criarCelula(formatarDataHora(a.dataHora)));
        tr.appendChild(criarCelulaConteudo(criarEtiqueta(rotuloSituacao(a.situacao), classeSituacao(a.situacao))));
        tr.appendChild(criarCelulaConteudo(detalhe(a)));

        var tdAcoes = document.createElement("td");
        var acoes = acoesDisponiveis(a);
        var obs = observacaoDisponivel(a);
        if (acoes.length === 0 && !obs) {
            tdAcoes.textContent = "—";
        } else {
            var grupo = document.createElement("div");
            grupo.className = "acoes-linha";
            var botoesLinha = [];
            acoes.forEach(function (acao) {
                var botao = document.createElement("button");
                botao.type = "button";
                botao.textContent = acao[0];
                botoesLinha.push(botao);
                botao.addEventListener("click", function () {
                    alterarSituacao(a, acao[1], botoesLinha);
                });
                grupo.appendChild(botao);
            });
            if (obs) {
                var botaoObs = document.createElement("button");
                botaoObs.type = "button";
                botaoObs.textContent = "Observações";
                botaoObs.addEventListener("click", function () {
                    abrirDialogoObservacao(a, obs);
                });
                grupo.appendChild(botaoObs);
            }
            tdAcoes.appendChild(grupo);
        }
        tr.appendChild(tdAcoes);
        return tr;
    }

    // Resumo da fila por situação (omite partes com 0).
    function atualizarResumoFila(itens) {
        var resumo = el("resumoFila");
        if (modo !== "fila") {
            resumo.hidden = true;
            resumo.textContent = "";
            return;
        }

        var aguardando = 0;
        var emAtendimento = 0;
        var concluidas = 0;
        itens.forEach(function (a) {
            if (a.situacao === "AGUARDANDO_AVALIACAO") {
                aguardando++;
            } else if (a.situacao === "EM_ATENDIMENTO") {
                emAtendimento++;
            } else if (a.situacao === "CONCLUIDO") {
                concluidas++;
            }
        });

        var partes = [];
        if (aguardando > 0) {
            partes.push(aguardando + " aguardando avaliação");
        }
        if (emAtendimento > 0) {
            partes.push(emAtendimento + " em atendimento");
        }
        if (concluidas > 0) {
            partes.push(concluidas + " concluída(s)");
        }

        if (partes.length === 0) {
            resumo.hidden = true;
            resumo.textContent = "";
        } else {
            resumo.textContent = partes.join(", ");
            resumo.hidden = false;
        }
    }

    async function carregarLista() {
        var corpo = el("corpoAtendimentos");
        corpo.innerHTML = "";

        el("semAtendimentos").textContent = modo === "fila"
            ? "Nenhuma emergência na fila."
            : "Nenhum atendimento encontrado. Ajuste os filtros ou agende um novo.";

        var itens;
        if (modo === "fila") {
            var lista = await api("GET", "/consultas/emergencias");
            itens = (lista || []);
            if (!el("incluirConcluidas").checked) {
                itens = itens.filter(function (a) {
                    return a.situacao !== "CONCLUIDO";
                });
            }
            // Ordem vem do back (prioridade + chegada); não reordenar.
        } else {
            var listaTodos = await api("GET", "/consultas" + montarQuery());
            itens = (listaTodos || []).slice().sort(function (a, b) {
                return a.id - b.id;
            });
        }

        el("semAtendimentos").hidden = itens.length > 0;
        itens.forEach(function (a) {
            corpo.appendChild(montarLinha(a));
        });
        atualizarResumoFila(itens);
    }

    function abrirDialogoObservacao(a, obs) {
        atendimentoObservacao = a;
        momentoObservacao = obs.momento;

        el("tituloObservacao").textContent = obs.titulo;
        el("contextoObservacao").textContent =
            (a.pacienteNome || "—") + " — " + rotuloTipoAtendimento(a.tipo);
        el("mensagemDialogo").textContent = "";
        el("textoObservacao").value = obs.textoAtual || "";

        el("dialogoObservacao").showModal();
        el("textoObservacao").focus();
    }

    function fecharDialogoObservacao() {
        var dialogo = el("dialogoObservacao");
        if (dialogo.open) {
            dialogo.close();
        }
    }

    async function salvarObservacao() {
        if (!atendimentoObservacao) {
            return;
        }
        var botao = el("salvarObservacao");
        el("mensagemDialogo").textContent = "";

        var corpo = { texto: el("textoObservacao").value };
        if (momentoObservacao) {
            corpo.momento = momentoObservacao;
        }

        botao.disabled = true;
        try {
            var id = atendimentoObservacao.id;
            await api("PATCH", "/consultas/" + id + "/observacoes", corpo);
            fecharDialogoObservacao();
            mostrarMensagem("sucesso", "Observações registradas (atendimento " + id + ").");
            await carregarLista();
        } catch (e) {
            el("mensagemDialogo").textContent = e.message;
        } finally {
            botao.disabled = false;
        }
    }

    function popularSelect(select, lista, texto) {
        lista.forEach(function (item) {
            var opcao = document.createElement("option");
            opcao.value = String(item.id);
            opcao.textContent = texto(item);
            select.appendChild(opcao);
        });
    }

    async function iniciar() {
        try {
            var dados = await Promise.all([
                api("GET", "/pacientes"),
                api("GET", "/profissionais")
            ]);
            var pacientes = dados[0] || [];
            var profissionais = dados[1] || [];

            popularSelect(el("filtroPaciente"), pacientes, function (p) {
                return p.nome;
            });
            popularSelect(el("filtroProfissional"), profissionais, function (p) {
                return p.nome;
            });
            popularSelect(el("medicoEmergencia"), profissionais, function (p) {
                return p.nome + " (" + rotuloCategoria(p.categoria) + ")";
            });

            await carregarLista();
        } catch (e) {
            mostrarMensagem("erro", e.message);
        }
    }

    async function trocarModo(novoModo) {
        modo = novoModo;
        el("modoTodos").setAttribute("aria-pressed", modo === "todos" ? "true" : "false");
        el("modoFila").setAttribute("aria-pressed", modo === "fila" ? "true" : "false");
        limparMensagem();

        if (modo === "fila") {
            el("filtros").hidden = true;
            el("rotuloConcluidas").hidden = false;
        } else {
            el("filtros").hidden = false;
            el("rotuloConcluidas").hidden = true;
            el("resumoFila").hidden = true;
        }

        try {
            await carregarLista();
        } catch (e) {
            mostrarMensagem("erro", e.message);
        }
    }

    el("modoTodos").addEventListener("click", function () {
        trocarModo("todos");
    });

    el("modoFila").addEventListener("click", function () {
        trocarModo("fila");
    });

    el("incluirConcluidas").addEventListener("change", async function () {
        limparMensagem();
        try {
            await carregarLista();
        } catch (e) {
            mostrarMensagem("erro", e.message);
        }
    });

    el("salvarObservacao").addEventListener("click", salvarObservacao);
    el("fecharObservacao").addEventListener("click", fecharDialogoObservacao);

    el("filtrar").addEventListener("click", async function () {
        limparMensagem();
        try {
            await carregarLista();
        } catch (e) {
            mostrarMensagem("erro", e.message);
        }
    });

    el("limpar").addEventListener("click", async function () {
        el("filtroTipo").value = "";
        el("filtroSituacao").value = "";
        el("filtroPaciente").value = "";
        el("filtroProfissional").value = "";
        limparMensagem();
        try {
            await carregarLista();
        } catch (e) {
            mostrarMensagem("erro", e.message);
        }
    });

    iniciar();
})();
