// Histórico médico: dados do paciente, atendimentos, internações e informações relevantes.
(function () {
    var profissionaisPorId = {};

    var TIPOS = {
        ROTINA: "Consulta de rotina",
        ESPECIALIZADA: "Consulta especializada",
        EMERGENCIA: "Atendimento de emergência",
        CIRURGICO: "Procedimento cirúrgico"
    };

    var SITUACOES = {
        AGENDADA: "Agendada",
        AGENDADO: "Agendada",
        CONFIRMADA: "Confirmada",
        EM_ATENDIMENTO: "Em atendimento",
        EM_ANDAMENTO: "Em andamento",
        CONCLUIDA: "Concluída",
        CONCLUIDO: "Concluído",
        CANCELADA: "Cancelada",
        CANCELADO: "Cancelado",
        NAO_COMPARECEU: "Não compareceu",
        AGUARDANDO_AVALIACAO: "Aguardando avaliação"
    };

    function el(id) {
        return document.getElementById(id);
    }

    // CARDIOLOGIA -> Cardiologia; URGENTE -> Urgente.
    function capitalizarEnum(valor) {
        if (!valor) {
            return "";
        }
        return String(valor)
            .toLowerCase()
            .split("_")
            .map(function (parte) {
                return parte.charAt(0).toUpperCase() + parte.slice(1);
            })
            .join(" ");
    }

    function formatarData(iso) {
        if (!iso) {
            return "";
        }
        var p = String(iso).split("T")[0].split("-");
        if (p.length !== 3) {
            return iso;
        }
        return p[2] + "/" + p[1] + "/" + p[0];
    }

    function formatarDataHora(iso) {
        if (!iso) {
            return "—";
        }
        var partes = String(iso).split("T");
        var d = partes[0].split("-");
        if (d.length !== 3) {
            return iso;
        }
        var dataFmt = d[2] + "/" + d[1] + "/" + d[0];
        if (partes.length < 2) {
            return dataFmt;
        }
        var h = partes[1].split(":");
        return dataFmt + " " + h[0] + ":" + h[1];
    }

    function situacaoPt(nome) {
        return SITUACOES[nome] || nome;
    }

    function detalheAtendimento(a) {
        if (a.tipo === "ESPECIALIZADA") {
            return capitalizarEnum(a.especialidade) || "—";
        }
        if (a.tipo === "EMERGENCIA") {
            return capitalizarEnum(a.prioridade) || "—";
        }
        if (a.tipo === "CIRURGICO") {
            var desc = a.descricao || "";
            var tc = a.tipoCirurgia ? "(" + capitalizarEnum(a.tipoCirurgia) + ")" : "";
            return (desc + " " + tc).trim() || "—";
        }
        return a.motivo || "—";
    }

    function criarCelula(texto) {
        var td = document.createElement("td");
        td.textContent = texto;
        return td;
    }

    function renderizarPaciente(p) {
        el("dadoNome").textContent = p.nome || "—";
        el("dadoNascimento").textContent = formatarData(p.dataNascimento) || "—";
        el("dadoCpf").textContent = p.cpf || "—";
        el("dadoTelefone").textContent = p.telefone || "—";
        el("dadoEmail").textContent = p.email || "—";
        el("dadoEndereco").textContent = p.endereco || "—";
    }

    function renderizarAtendimentos(lista) {
        var corpo = el("corpoAtendimentos");
        corpo.innerHTML = "";
        var itens = (lista || []).slice().sort(function (a, b) {
            return String(a.dataHora).localeCompare(String(b.dataHora));
        });
        el("semAtendimentos").hidden = itens.length > 0;

        itens.forEach(function (a) {
            var tr = document.createElement("tr");
            tr.appendChild(criarCelula(formatarDataHora(a.dataHora)));
            tr.appendChild(criarCelula(TIPOS[a.tipo] || a.tipo));
            tr.appendChild(criarCelula(a.profissionalNome || "—"));
            tr.appendChild(criarCelula(situacaoPt(a.situacao)));
            tr.appendChild(criarCelula(detalheAtendimento(a)));
            corpo.appendChild(tr);
        });
    }

    function renderizarInternacoes(lista) {
        var corpo = el("corpoInternacoes");
        corpo.innerHTML = "";
        var itens = (lista || []).slice().sort(function (a, b) {
            return String(a.dataEntrada).localeCompare(String(b.dataEntrada));
        });
        el("semInternacoes").hidden = itens.length > 0;

        itens.forEach(function (i) {
            var tr = document.createElement("tr");
            tr.appendChild(criarCelula(formatarData(i.dataEntrada) || "—"));
            tr.appendChild(criarCelula(i.dataEfetivaAlta ? formatarData(i.dataEfetivaAlta) : "Em andamento"));
            tr.appendChild(criarCelula(i.quartoNumero));
            tr.appendChild(criarCelula(i.observacoes || "—"));
            var responsavel = profissionaisPorId[i.profissionalId];
            tr.appendChild(criarCelula(responsavel || "—"));
            corpo.appendChild(tr);
        });
    }

    function criarRegistro(dataIso, titulo, texto) {
        var article = document.createElement("article");
        article.className = "registro";

        var time = document.createElement("time");
        time.setAttribute("datetime", dataIso || "");
        time.textContent = formatarData(dataIso) || "—";
        article.appendChild(time);

        var h3 = document.createElement("h3");
        h3.textContent = titulo;
        article.appendChild(h3);

        var p = document.createElement("p");
        p.textContent = texto;
        article.appendChild(p);

        return article;
    }

    // TODO: exibir observacoesMedicas quando a API expuser.
    function renderizarRelevantes(atendimentos, internacoes) {
        var container = el("listaRelevantes");
        container.innerHTML = "";

        var registros = [];

        (atendimentos || []).forEach(function (a) {
            if (a.tipo === "CIRURGICO") {
                var data = String(a.dataHora || "").split("T")[0];
                if (a.observacoesPreOperatorias) {
                    registros.push({
                        data: data,
                        titulo: "Pré-operatório - " + (a.descricao || ""),
                        texto: a.observacoesPreOperatorias
                    });
                }
                if (a.observacoesPosOperatorias) {
                    registros.push({
                        data: data,
                        titulo: "Pós-operatório - " + (a.descricao || ""),
                        texto: a.observacoesPosOperatorias
                    });
                }
            }
        });

        (internacoes || []).forEach(function (i) {
            if (i.observacoes) {
                registros.push({
                    data: String(i.dataEntrada || ""),
                    titulo: "Internação - quarto " + i.quartoNumero,
                    texto: i.observacoes
                });
            }
        });

        registros.sort(function (a, b) {
            return String(a.data).localeCompare(String(b.data));
        });

        el("semRelevantes").hidden = registros.length > 0;

        registros.forEach(function (r) {
            container.appendChild(criarRegistro(r.data, r.titulo, r.texto));
        });
    }

    function mostrarSecoes() {
        var secoes = document.querySelectorAll(".dados-paciente, .secao");
        secoes.forEach(function (s) {
            s.hidden = false;
        });
    }

    async function consultar() {
        limparMensagem();
        var id = el("paciente").value.trim();
        if (id === "") {
            mostrarMensagem("erro", "Selecione o paciente");
            return;
        }

        try {
            var resultados = await Promise.all([
                api("GET", "/pacientes/" + encodeURIComponent(id)),
                api("GET", "/consultas?pacienteId=" + encodeURIComponent(id)),
                api("GET", "/internacoes?pacienteId=" + encodeURIComponent(id))
            ]);
            renderizarPaciente(resultados[0] || {});
            renderizarAtendimentos(resultados[1]);
            renderizarInternacoes(resultados[2]);
            renderizarRelevantes(resultados[1], resultados[2]);
            mostrarSecoes();
        } catch (e) {
            mostrarMensagem("erro", e.message);
        }
    }

    async function iniciar() {
        try {
            var dados = await Promise.all([
                api("GET", "/pacientes"),
                api("GET", "/profissionais")
            ]);
            (dados[0] || []).forEach(function (p) {
                var opcao = document.createElement("option");
                opcao.value = String(p.id);
                opcao.textContent = p.nome;
                el("paciente").appendChild(opcao);
            });
            (dados[1] || []).forEach(function (p) {
                profissionaisPorId[p.id] = p.nome;
            });
        } catch (e) {
            mostrarMensagem("erro", e.message);
        }
    }

    el("consultar").addEventListener("click", consultar);

    iniciar();
})();
