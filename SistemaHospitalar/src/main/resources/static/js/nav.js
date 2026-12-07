// Menu lateral único, gerado por JS e incluído em todas as páginas.
// Para adicionar uma tela futura, acrescente uma linha em GRUPOS.
(function () {
    var GRUPOS = [
        {
            titulo: null,
            itens: [
                { rotulo: "Início", href: "/index.html" }
            ]
        },
        {
            titulo: "Cadastros",
            itens: [
                { rotulo: "Pacientes", href: "/pages/cadastro-paciente.html" },
                { rotulo: "Profissionais", href: "/pages/cadastro-profissional.html" },
                { rotulo: "Quartos", href: "/pages/cadastro-quarto.html" },
                { rotulo: "Salas cirúrgicas", href: "/pages/cadastro-sala.html" }
            ]
        },
        {
            titulo: "Atendimento",
            itens: [
                { rotulo: "Agendamento", href: "/pages/agendamento-consulta.html" },
                { rotulo: "Atendimentos", href: "/pages/atendimentos.html" },
                { rotulo: "Internações", href: "/pages/registro-internacao.html" }
            ]
        },
        {
            titulo: "Consulta",
            itens: [
                { rotulo: "Histórico médico", href: "/pages/historico-medico.html" },
                { rotulo: "Indicadores", href: "/pages/indicadores.html" }
            ]
        }
    ];

    var NAV_ID = "menu-lateral";

    function caminhoAtual() {
        var p = location.pathname;
        if (p === "/" || p === "") {
            return "/index.html";
        }
        return p;
    }

    function construir() {
        var atual = caminhoAtual();

        var nav = document.createElement("nav");
        nav.className = "lateral";
        nav.id = NAV_ID;
        nav.setAttribute("aria-label", "Principal");

        var titulo = document.createElement("a");
        titulo.className = "titulo-menu";
        titulo.href = "/index.html";
        titulo.textContent = "Sistema Hospitalar";
        nav.appendChild(titulo);

        GRUPOS.forEach(function (grupo) {
            if (grupo.titulo) {
                var t = document.createElement("p");
                t.className = "grupo-menu";
                t.textContent = grupo.titulo;
                nav.appendChild(t);
            }
            grupo.itens.forEach(function (item) {
                var a = document.createElement("a");
                a.className = "item-menu";
                a.href = item.href;
                a.textContent = item.rotulo;
                if (item.href === atual) {
                    a.classList.add("ativo");
                    a.setAttribute("aria-current", "page");
                }
                nav.appendChild(a);
            });
        });

        var botao = document.createElement("button");
        botao.className = "menu-botao";
        botao.type = "button";
        botao.setAttribute("aria-expanded", "false");
        botao.setAttribute("aria-controls", NAV_ID);
        botao.textContent = "Menu";
        botao.addEventListener("click", function () {
            var aberto = nav.classList.toggle("aberto");
            botao.setAttribute("aria-expanded", aberto ? "true" : "false");
        });

        document.addEventListener("keydown", function (e) {
            if (e.key === "Escape" && nav.classList.contains("aberto")) {
                nav.classList.remove("aberto");
                botao.setAttribute("aria-expanded", "false");
            }
        });

        document.body.insertBefore(nav, document.body.firstChild);
        document.body.insertBefore(botao, nav);
        document.body.classList.add("com-menu");
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", construir);
    } else {
        construir();
    }
})();
