// Listagem, filtro e mudança de situação de atendimentos.
(function () {
    var CATEGORIAS = {
        CLINICO_GERAL: "Médico clínico geral",
        ESPECIALISTA: "Médico especialista",
        CIRURGIAO: "Cirurgião"
    };

    var TIPOS = {
        ROTINA: "Consulta de rotina",
        ESPECIALIZADA: "Consulta especializada",
        EMERGENCIA: "Atendimento de emergência",
        CIRURGICO: "Procedimento cirúrgico"
    };

    // Rótulos em português para cada nome de enum de situação.
    var SITUACOES = {
        AGENDADA: "Agendada",
        CONFIRMADA: "Confirmada",
        EM_ATENDIMENTO: "Em atendimento",
        CONCLUIDA: "Concluída",
        CANCELADA: "Cancelada",
        NAO_COMPARECEU: "Não compareceu",
        AGUARDANDO_AVALIACAO: "Aguardando avaliação",
        CONCLUIDO: "Concluído",
        AGENDADO: "Agendado",
        EM_ANDAMENTO: "Em andamento",
        CANCELADO: "Cancelado"
    };

    function el(id) {
        return document.getElementById(id);
    }

    function rotuloSituacao(nome) {
        return SITUACOES[nome] || nome;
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

    function detalhe(a) {
        if (a.tipo === "ESPECIALIZADA") {
            return a.especialidade || "—";
        }
        if (a.tipo === "EMERGENCIA") {
            return a.prioridade || "—";
        }
        if (a.tipo === "CIRURGICO") {
            var desc = a.descricao || "";
            var tc = a.tipoCirurgia || "";
            var txt = (desc + " " + (tc ? "(" + tc + ")" : "")).trim();
            return txt || "—";
        }
        return a.motivo || "—";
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
        tr.appendChild(criarCelula(a.id));
        tr.appendChild(criarCelula(TIPOS[a.tipo] || a.tipo));
        tr.appendChild(criarCelula(a.pacienteNome || "—"));
        tr.appendChild(criarCelula(a.profissionalNome || "—"));
        tr.appendChild(criarCelula(formatarDataHora(a.dataHora)));
        tr.appendChild(criarCelula(rotuloSituacao(a.situacao)));
        tr.appendChild(criarCelula(detalhe(a)));

        var tdAcoes = document.createElement("td");
        var acoes = acoesDisponiveis(a);
        var botoesLinha = [];
        acoes.forEach(function (acao) {
            var botao = document.createElement("button");
            botao.type = "button";
            botao.textContent = acao[0];
            botoesLinha.push(botao);
            botao.addEventListener("click", function () {
                alterarSituacao(a, acao[1], botoesLinha);
            });
            tdAcoes.appendChild(botao);
        });
        if (acoes.length === 0) {
            tdAcoes.textContent = "—";
        }
        tr.appendChild(tdAcoes);
        return tr;
    }

    async function carregarLista() {
        var corpo = el("corpoAtendimentos");
        corpo.innerHTML = "";
        var lista = await api("GET", "/consultas" + montarQuery());
        var itens = (lista || []).slice().sort(function (a, b) {
            return a.id - b.id;
        });

        el("semAtendimentos").hidden = itens.length > 0;
        itens.forEach(function (a) {
            corpo.appendChild(montarLinha(a));
        });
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
                var cat = CATEGORIAS[p.categoria] || p.categoria;
                return p.nome + " (" + cat + ")";
            });

            await carregarLista();
        } catch (e) {
            mostrarMensagem("erro", e.message);
        }
    }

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
