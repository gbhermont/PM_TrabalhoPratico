// Base JS compartilhada do front. Script clássico (sem módulos/libs/framework).

/**
 * Faz uma requisição à API na mesma origem.
 * @param {string} metodo  verbo HTTP (ex.: "POST")
 * @param {string} url     caminho relativo (ex.: "/pacientes")
 * @param {object} [corpo] objeto que será serializado como JSON
 * @returns {Promise<object|null>} JSON da resposta, ou null em 204
 */
async function api(metodo, url, corpo) {
    const opcoes = { method: metodo, headers: {} };
    if (corpo !== undefined && corpo !== null) {
        opcoes.headers["Content-Type"] = "application/json";
        opcoes.body = JSON.stringify(corpo);
    }

    let resposta;
    try {
        resposta = await fetch(url, opcoes);
    } catch (e) {
        throw new Error("Falha de conexão com o servidor.");
    }

    if (resposta.ok) {
        if (resposta.status === 204) {
            return null;
        }
        try {
            return await resposta.json();
        } catch (e) {
            return null;
        }
    }

    let erro = null;
    try {
        erro = await resposta.json();
    } catch (e) {
        erro = null;
    }

    if (erro && erro.mensagem) {
        const detalhes = Array.isArray(erro.detalhes) ? erro.detalhes : [];
        const sufixo = detalhes.length ? " (" + detalhes.join("; ") + ")" : "";
        throw new Error(erro.mensagem + sufixo);
    }

    throw new Error("Erro " + resposta.status);
}

/**
 * Escreve uma mensagem no elemento <div id="mensagem"> da página.
 * @param {string} tipo  "sucesso" ou "erro"
 * @param {string} texto conteúdo (sempre via textContent)
 */
function mostrarMensagem(tipo, texto) {
    const el = document.getElementById("mensagem");
    if (!el) {
        return;
    }
    el.classList.remove("sucesso", "erro");
    if (tipo) {
        el.classList.add(tipo);
    }
    el.textContent = texto;
}

/** Limpa a mensagem exibida. */
function limparMensagem() {
    const el = document.getElementById("mensagem");
    if (!el) {
        return;
    }
    el.classList.remove("sucesso", "erro");
    el.textContent = "";
}
