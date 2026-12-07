// Histórico médico: dados do paciente, atendimentos, internações e informações relevantes.
(function () {
    var profissionaisPorId = {};

    function el(id) {
        return document.getElementById(id);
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

    // Retorna texto (string) ou um nó (etiqueta de prioridade na emergência).
    function detalheAtendimento(a) {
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
            return (desc + " " + tc).trim() || "—";
        }
        return a.motivo || "—";
    }

    function criarCelula(texto) {
        var td = document.createElement("td");
        td.textContent = texto;
        return td;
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
            tr.appendChild(criarCelula(rotuloTipoAtendimento(a.tipo)));
            tr.appendChild(criarCelula(a.profissionalNome || "—"));
            tr.appendChild(criarCelulaConteudo(criarEtiqueta(rotuloSituacao(a.situacao), classeSituacao(a.situacao))));
            tr.appendChild(criarCelulaConteudo(detalheAtendimento(a)));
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

    function renderizarRelevantes(atendimentos, internacoes) {
        var container = el("listaRelevantes");
        container.innerHTML = "";

        var registros = [];

        (atendimentos || []).forEach(function (a) {
            var data = String(a.dataHora || "").split("T")[0];
            if (a.observacoesMedicas) {
                var titulo = "Observações da consulta - " + rotuloTipoAtendimento(a.tipo);
                if (a.profissionalNome) {
                    titulo += " - " + a.profissionalNome;
                }
                registros.push({
                    data: data,
                    titulo: titulo,
                    texto: a.observacoesMedicas
                });
            }
            if (a.tipo === "CIRURGICO") {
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
