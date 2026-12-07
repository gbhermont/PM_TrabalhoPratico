// Cadastro e listagem de salas cirúrgicas.
(function () {
    var campos = ["numero", "andar", "areaCirurgica"];

    function el(id) {
        return document.getElementById(id);
    }

    function numero(id) {
        var v = el(id).value.trim();
        return v === "" ? null : Number(v);
    }

    function texto(id) {
        var v = el(id).value.trim();
        return v === "" ? null : v;
    }

    function limparFormulario() {
        campos.forEach(function (id) {
            el(id).value = "";
        });
    }

    function criarCelula(valor) {
        var td = document.createElement("td");
        td.textContent = valor;
        return td;
    }

    async function carregarSalas() {
        var corpo = el("corpoSalas");
        corpo.innerHTML = "";
        var lista = await api("GET", "/salas");
        var itens = (lista || []).slice().sort(function (a, b) {
            return a.id - b.id;
        });

        el("semSalas").hidden = itens.length > 0;
        itens.forEach(function (s) {
            var tr = document.createElement("tr");
            tr.appendChild(criarCelula(s.numero));
            tr.appendChild(criarCelula(s.andar));
            tr.appendChild(criarCelula(rotuloEspecialidade(s.areaCirurgica)));
            corpo.appendChild(tr);
        });
    }

    el("salvar").addEventListener("click", async function () {
        var botao = this;
        limparMensagem();

        var corpo = {
            numero: numero("numero"),
            andar: numero("andar"),
            areaCirurgica: texto("areaCirurgica")
        };

        botao.disabled = true;
        try {
            var sala = await api("POST", "/salas", corpo);
            mostrarMensagem("sucesso", "Sala cadastrada (id " + sala.id + ")");
            limparFormulario();
            await carregarSalas();
        } catch (e) {
            mostrarMensagem("erro", e.message);
        } finally {
            botao.disabled = false;
        }
    });

    el("cancelar").addEventListener("click", function () {
        limparFormulario();
        limparMensagem();
    });

    (async function iniciar() {
        try {
            await carregarSalas();
        } catch (e) {
            mostrarMensagem("erro", e.message);
        }
    })();
})();
