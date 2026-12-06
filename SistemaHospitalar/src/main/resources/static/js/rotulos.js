// Rótulos em português para os nomes de enum da API. Script clássico (sem módulos).
// Cada função retorna "—" para null/vazio e o próprio valor recebido quando não há
// mapeamento (nunca lança erro).
(function () {
    function traduzir(mapa, valor) {
        if (valor === null || valor === undefined || valor === "") {
            return "—";
        }
        return mapa[valor] || valor;
    }

    var TIPOS_ATENDIMENTO = {
        ROTINA: "Consulta de rotina",
        ESPECIALIZADA: "Consulta especializada",
        EMERGENCIA: "Atendimento de emergência",
        CIRURGICO: "Procedimento cirúrgico"
    };

    var SITUACOES = {
        AGENDADA: "Agendada",
        AGENDADO: "Agendado",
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

    var PRIORIDADES = {
        BAIXA: "Baixa",
        MODERADA: "Moderada",
        ALTA: "Alta",
        CRITICA: "Crítica"
    };

    var TIPOS_CIRURGIA = {
        ELETIVA: "Eletiva",
        URGENTE: "Urgente",
        EMERGENCIAL: "Emergencial"
    };

    var ESPECIALIDADES = {
        CLINICA_GERAL: "Clínica geral",
        CARDIOLOGIA: "Cardiologia",
        NEUROLOGIA: "Neurologia",
        ORTOPEDIA: "Ortopedia",
        PEDIATRIA: "Pediatria",
        DERMATOLOGIA: "Dermatologia",
        GINECOLOGIA: "Ginecologia",
        OFTALMOLOGIA: "Oftalmologia",
        UROLOGIA: "Urologia",
        CIRURGIA_GERAL: "Cirurgia geral"
    };

    var CATEGORIAS = {
        CLINICO_GERAL: "Médico clínico geral",
        ESPECIALISTA: "Médico especialista",
        CIRURGIAO: "Cirurgião"
    };

    window.rotuloTipoAtendimento = function (v) {
        return traduzir(TIPOS_ATENDIMENTO, v);
    };
    window.rotuloSituacao = function (v) {
        return traduzir(SITUACOES, v);
    };
    window.rotuloPrioridade = function (v) {
        return traduzir(PRIORIDADES, v);
    };
    window.rotuloTipoCirurgia = function (v) {
        return traduzir(TIPOS_CIRURGIA, v);
    };
    window.rotuloEspecialidade = function (v) {
        return traduzir(ESPECIALIDADES, v);
    };
    window.rotuloCategoria = function (v) {
        return traduzir(CATEGORIAS, v);
    };

    // Classe CSS de etiqueta por situação (nome de enum). "" quando não mapeado.
    var CLASSES_SITUACAO = {
        AGENDADA: "etq-agendada",
        AGENDADO: "etq-agendada",
        AGUARDANDO_AVALIACAO: "etq-agendada",
        CONFIRMADA: "etq-confirmada",
        EM_ATENDIMENTO: "etq-andamento",
        EM_ANDAMENTO: "etq-andamento",
        CONCLUIDA: "etq-concluida",
        CONCLUIDO: "etq-concluida",
        CANCELADA: "etq-cancelada",
        CANCELADO: "etq-cancelada",
        NAO_COMPARECEU: "etq-alerta"
    };

    var CLASSES_PRIORIDADE = {
        CRITICA: "etq-critica",
        ALTA: "etq-alerta",
        MODERADA: "etq-confirmada",
        BAIXA: "etq-agendada"
    };

    window.classeSituacao = function (v) {
        return CLASSES_SITUACAO[v] || "";
    };
    window.classePrioridade = function (v) {
        return CLASSES_PRIORIDADE[v] || "";
    };

    // <span class="etq {classe}"> com texto via textContent.
    window.criarEtiqueta = function (texto, classe) {
        var span = document.createElement("span");
        span.className = classe ? "etq " + classe : "etq";
        span.textContent = texto;
        return span;
    };
})();
