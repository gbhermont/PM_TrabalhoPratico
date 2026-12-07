// Indicadores gerenciais. Barras são divs estilizadas por CSS (sem libs/CDN).
(function () {
    var MODALIDADES = ["ROTINA", "ESPECIALIZADA", "EMERGENCIA", "CIRURGICO"];

    function el(id) {
        return document.getElementById(id);
    }

    // Data local no formato YYYY-MM-DD, sem toISOString (evita fuso).
    function dataLocal(d) {
        var ano = d.getFullYear();
        var mes = String(d.getMonth() + 1).padStart(2, "0");
        var dia = String(d.getDate()).padStart(2, "0");
        return ano + "-" + mes + "-" + dia;
    }

    function mostrarErroBloco(id, mensagem) {
        var p = el(id);
        p.textContent = mensagem;
        p.hidden = false;
    }

    function limparErroBloco(id) {
        var p = el(id);
        p.textContent = "";
        p.hidden = true;
    }

    function porcentagem(valor, maximo) {
        if (!maximo || maximo <= 0) {
            return 0;
        }
        return Math.round((valor / maximo) * 100);
    }

    // <div class="barra-trilho" aria-hidden="true"><div class="barra-valor" style="width:X%"></div></div>
    function criarBarra(largura) {
        var trilho = document.createElement("div");
        trilho.className = "barra-trilho";
        trilho.setAttribute("aria-hidden", "true");
        var valor = document.createElement("div");
        valor.className = "barra-valor";
        valor.style.width = largura + "%";
        trilho.appendChild(valor);
        return trilho;
    }

    function criarLinha(rotulo, valor, maximo) {
        var linha = document.createElement("div");
        linha.className = "indicador-linha";

        var span = document.createElement("span");
        span.className = "indicador-rotulo";
        span.textContent = rotulo;
        span.title = rotulo;
        linha.appendChild(span);

        linha.appendChild(criarBarra(porcentagem(valor, maximo)));

        var num = document.createElement("span");
        num.className = "indicador-numero";
        num.textContent = valor;
        linha.appendChild(num);

        return linha;
    }

    // Bloco a) consultas realizadas no período.
    async function carregarConsultas() {
        limparErroBloco("erroConsultas");
        var inicio = el("inicio").value.trim();
        var fim = el("fim").value.trim();

        if (inicio === "" || fim === "") {
            mostrarErroBloco("erroConsultas", "Informe as datas de início e fim.");
            return;
        }
        if (fim < inicio) {
            mostrarErroBloco("erroConsultas", "A data final não pode ser anterior à inicial.");
            return;
        }

        var url = "/indicadores/consultas-realizadas?inicio="
            + encodeURIComponent(inicio) + "&fim=" + encodeURIComponent(fim);
        try {
            var resp = await api("GET", url);
            el("totalConsultas").textContent = (resp && resp.total != null) ? resp.total : 0;
        } catch (e) {
            el("totalConsultas").textContent = "—";
            mostrarErroBloco("erroConsultas", e.message);
        }
    }

    // Bloco b) atendimentos por modalidade (sempre as 4, na ordem fixa).
    async function carregarModalidade() {
        limparErroBloco("erroModalidade");
        var container = el("listaModalidade");
        try {
            var dados = await api("GET", "/indicadores/atendimentos-por-modalidade") || {};
            var valores = MODALIDADES.map(function (m) {
                return dados[m] || 0;
            });
            var maximo = Math.max.apply(null, valores.concat([0]));

            container.innerHTML = "";
            MODALIDADES.forEach(function (m, i) {
                container.appendChild(criarLinha(rotuloTipoAtendimento(m), valores[i], maximo));
            });
        } catch (e) {
            container.innerHTML = "";
            mostrarErroBloco("erroModalidade", e.message);
        }
    }

    // Bloco c) quartos.
    async function carregarQuartos() {
        limparErroBloco("erroQuartos");
        var barra = el("barraQuartos");
        try {
            var dados = await api("GET", "/indicadores/quartos") || {};
            var disponiveis = dados.disponiveis || 0;
            var ocupados = dados.ocupados || 0;
            var total = disponiveis + ocupados;

            el("quartosDisponiveis").textContent = disponiveis;
            el("quartosOcupados").textContent = ocupados;

            barra.innerHTML = "";
            if (total === 0) {
                var vazio = document.createElement("p");
                vazio.className = "auxiliar";
                vazio.textContent = "Nenhum quarto cadastrado.";
                barra.appendChild(vazio);
                return;
            }

            var pct = porcentagem(ocupados, total);
            barra.appendChild(criarBarra(pct));
            var legenda = document.createElement("p");
            legenda.className = "auxiliar";
            legenda.textContent = pct + "% ocupados";
            barra.appendChild(legenda);
        } catch (e) {
            el("quartosDisponiveis").textContent = "—";
            el("quartosOcupados").textContent = "—";
            barra.innerHTML = "";
            mostrarErroBloco("erroQuartos", e.message);
        }
    }

    // Bloco d) atendimentos por profissional (ordem decrescente).
    async function carregarProfissionais() {
        limparErroBloco("erroProfissionais");
        var container = el("listaProfissionais");
        try {
            var dados = await api("GET", "/indicadores/atendimentos-por-profissional") || {};
            var itens = Object.keys(dados).map(function (nome) {
                return { nome: nome, valor: dados[nome] };
            });
            itens.sort(function (a, b) {
                if (b.valor !== a.valor) {
                    return b.valor - a.valor;
                }
                return a.nome.localeCompare(b.nome);
            });

            container.innerHTML = "";
            if (itens.length === 0) {
                var vazio = document.createElement("p");
                vazio.className = "auxiliar";
                vazio.textContent = "Nenhum atendimento com profissional definido.";
                container.appendChild(vazio);
                return;
            }

            var maximo = itens[0].valor;
            itens.forEach(function (item) {
                container.appendChild(criarLinha(item.nome, item.valor, maximo));
            });
        } catch (e) {
            container.innerHTML = "";
            mostrarErroBloco("erroProfissionais", e.message);
        }
    }

    function atualizarTudo() {
        limparMensagem();
        return Promise.allSettled([
            carregarConsultas(),
            carregarModalidade(),
            carregarQuartos(),
            carregarProfissionais()
        ]);
    }

    el("consultar").addEventListener("click", carregarConsultas);
    el("atualizar").addEventListener("click", atualizarTudo);

    (function iniciar() {
        var hoje = new Date();
        var primeiroDia = new Date(hoje.getFullYear(), hoje.getMonth(), 1);
        el("inicio").value = dataLocal(primeiroDia);
        el("fim").value = dataLocal(hoje);
        atualizarTudo();
    })();
})();
