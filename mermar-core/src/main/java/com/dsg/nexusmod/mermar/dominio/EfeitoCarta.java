package com.dsg.nexusmod.mermar.dominio;

import java.util.Objects;

/**
 * Identificação do efeito individual de uma carta. Só é considerado
 * confirmado quando o catálogo o marca explicitamente; qualquer efeito ausente
 * ou não confirmado permanece como placeholder bloqueado.
 */
public record EfeitoCarta(String codigo, boolean confirmado) {

	public static final String MISSAO_PADRAO = "MISSAO_PADRAO";
	public static final String RUMOR_PADRAO = "RUMOR_PADRAO";
	public static final String NAVEGAR_PERFEITAMENTE = "NAVEGAR_PERFEITAMENTE";
	public static final String APRENDIZ_ADEPTO = "APRENDIZ_ADEPTO";
	public static final String SOBREVIVENTE = "SOBREVIVENTE";
	public static final String ACUMULAR_EM_QUALQUER_PORTO = "ACUMULAR_EM_QUALQUER_PORTO";
	public static final String CONTRABANDO = "CONTRABANDO";
	public static final String MOTIM = "MOTIM";
	public static final String EXPLORACAO_HABIL = "EXPLORACAO_HABIL";
	public static final String FALSAS_ACUSACOES = "FALSAS_ACUSACOES";
	public static final String TRAMAR = "TRAMAR";
	public static final String O_AZARADO = "O_AZARADO";
	public static final String TRAIDO = "TRAIDO";
	public static final String NEBLINA = "NEBLINA";
	public static final String ESCOLTA = "ESCOLTA";
	public static final String REPAROS_EMERGENCIAIS = "REPAROS_EMERGENCIAIS";
	public static final String BRINDEM_RAPAZES = "BRINDEM_RAPAZES";
	public static final String PRESA_FACIL = "PRESA_FACIL";
	public static final String RERROLAR_COMBATE_DE_TRIPULACAO = "RERROLAR_COMBATE_DE_TRIPULACAO";
	public static final String PERDOAR = "PERDOAR";
	public static final String MALANDRAGEM = "MALANDRAGEM";
	public static final String RECARGA_RAPIDA = "RECARGA_RAPIDA";
	public static final String RERROLAR_CANHAO = "RERROLAR_CANHAO";
	public static final String RERROLAR_NAVEGACAO = "RERROLAR_NAVEGACAO";
	public static final String TIRO_FROUXO = "TIRO_FROUXO";
	public static final String EVITAR_ABORDAGEM = "EVITAR_ABORDAGEM";
	public static final String RAJADA_DE_VENTO = "RAJADA_DE_VENTO";
	public static final String NAVIO_COM_UMA_HISTORIA = "NAVIO_COM_UMA_HISTORIA";
	public static final String AMIZADE_CONVENIENTE = "AMIZADE_CONVENIENTE";
	public static final String VITIMA_DE_INFLUENCIA = "VITIMA_DE_INFLUENCIA";
	public static final String DIARIO_DO_CAPITAO = "DIARIO_DO_CAPITAO";
	public static final String SUBORNO_NO_MAR = "SUBORNO_NO_MAR";
	public static final String GRANDE_ESCAPADA = "GRANDE_ESCAPADA";
	public static final String ACABAR_COM_O_RUM = "ACABAR_COM_O_RUM";
	public static final String SALVE_O_QUE_PUDER = "SALVE_O_QUE_PUDER";
	public static final String NOVOS_TRUQUES = "NOVOS_TRUQUES";
	public static final String INTERROGAR = "INTERROGAR";
	public static final String ATIVIDADE_NAVAL = "ATIVIDADE_NAVAL";
	public static final String ELE_FOI_POR_ALI = "ELE_FOI_POR_ALI";
	public static final String COMISSARIO_DE_BORDO = "COMISSARIO_DE_BORDO";
	public static final String MEDICO_DO_NAVIO = "MEDICO_DO_NAVIO";
	public static final String MESTRE_EM_VELEJAR = "MESTRE_EM_VELEJAR";
	public static final String MESTRE_DAS_ARMAS = "MESTRE_DAS_ARMAS";
	public static final String MESTRE_CARPINTEIRO = "MESTRE_CARPINTEIRO";
	public static final String MESTRE_ATIRADOR = "MESTRE_ATIRADOR";
	public static final String OBSERVADOR = "OBSERVADOR";
	public static final String CAPITAO_ATIRADOR = "CAPITAO_ATIRADOR";
	public static final String GUERRA_E_PAZ = "GUERRA_E_PAZ";
	public static final String CLEMENCIA = "CLEMENCIA";
	public static final String ATAQUE_SAN_JUAN = "ATAQUE_SAN_JUAN";
	public static final String MUITO_QUIETO = "MUITO_QUIETO";
	public static final String FORTE_NO_CRIME = "FORTE_NO_CRIME";
	public static final String PRAGA = "PRAGA";
	public static final String TEMPESTADE = "TEMPESTADE";
	public static final String NPC_ENTRADA = "NPC_ENTRADA";
	public static final String DATA_PROIBIDA = "DATA_PROIBIDA";

	public static final String CACADO = "CACADO";
	public static final String FLORA_DE_FAUNA = "FLORA_DE_FAUNA";
	public static final String CARTA_HOLANDESA_DE_CORSO = "CARTA_HOLANDESA_DE_CORSO";
	public static final String O_PAI_DA_DESCULPA = "O_PAI_DA_DESCULPA";
	public static final String CONTRABANDO_DE_ARMAS = "CONTRABANDO_DE_ARMAS";
	public static final String MAGIA_NEGRA = "MAGIA_NEGRA";
	public static final String CARTA_FRANCESA_DE_CORSO = "CARTA_FRANCESA_DE_CORSO";
	public static final String MERCADORES_FRANCESES_DEVEM_MORRER = "MERCADORES_FRANCESES_DEVEM_MORRER";
	public static final String REUNIR_PODER = "REUNIR_PODER";
	public static final String CARTA_ESPANHOLA_DE_CORSO = "CARTA_ESPANHOLA_DE_CORSO";
	public static final String MATE_A_ESCORIA_PIRATA = "MATE_A_ESCORIA_PIRATA";
	public static final String REUNIR_INFORMACAO = "REUNIR_INFORMACAO";
	public static final String SIGA_O_CAMINHO = "SIGA_O_CAMINHO";
	public static final String CARTA_INGLESA_DE_CORSO = "CARTA_INGLESA_DE_CORSO";
	public static final String POSTOS_COMERCIAIS_HOLANDESES = "POSTOS_COMERCIAIS_HOLANDESES";
	public static final String FRAUDE_SUJA = "FRAUDE_SUJA";
	public static final String COLONOS_EM_PERIGO = "COLONOS_EM_PERIGO";
	public static final String CARGA_PRECIOSA = "CARGA_PRECIOSA";
	public static final String LILLY_LIVRE = "LILLY_LIVRE";
	public static final String CONTRATADOR_DE_NAVIO = "CONTRATADOR_DE_NAVIO";
	public static final String TRANSPORTE_DE_PRISIONEIRO = "TRANSPORTE_DE_PRISIONEIRO";
	public static final String ESCOLTA_REAL = "ESCOLTA_REAL";
	public static final String INTIMIDAR_ESTALEIRO = "INTIMIDAR_ESTALEIRO";
	public static final String O_PERITO = "O_PERITO";

	public static final String RUMOR_TESTE = "RUMOR_TESTE";
	public static final String O_COVARDE = "O_COVARDE";
	public static final String ILHA_DO_TESOURO = "ILHA_DO_TESOURO";
	public static final String MUITAS_BRUXAS = "MUITAS_BRUXAS";
	public static final String O_NAVIO_DE_ESCRAVOS = "O_NAVIO_DE_ESCRAVOS";
	public static final String POSTO_COMERCIAL_HOLANDES = "POSTO_COMERCIAL_HOLANDES";
	public static final String LAS_TRES_TORRES = "LAS_TRES_TORRES";
	public static final String CAVERNAS_COSTEIRAS = "CAVERNAS_COSTEIRAS";
	public static final String PERDIDO_NO_MAR = "PERDIDO_NO_MAR";
	public static final String NOBRES_ESPANHOIS = "NOBRES_ESPANHOIS";
	public static final String CORES_FALSAS = "CORES_FALSAS";
	public static final String CASAMENTO = "CASAMENTO";
	public static final String NAVIOS_BARATOS_E_REPAROS = "NAVIOS_BARATOS_E_REPAROS";
	public static final String ALAN_MACCALL = "ALAN_MACCALL";
	public static final String ABANDONADO = "ABANDONADO";
	public static final String VISITA_AO_MARQUES = "VISITA_AO_MARQUES";
	public static final String GRANDE_SUPRIMENTO = "GRANDE_SUPRIMENTO";
	public static final String MILHARES_DE_PRODUTOS = "MILHARES_DE_PRODUTOS";
	public static final String UM_EMPREGADOR_DESESPERADO = "UM_EMPREGADOR_DESESPERADO";
	public static final String TESOURO_INDIANO = "TESOURO_INDIANO";
	public static final String A_DAMA_DE_BRANCO = "A_DAMA_DE_BRANCO";
	public static final String O_ESTOQUE_PIRATA = "O_ESTOQUE_PIRATA";
	public static final String FILHA_TAGARELA = "FILHA_TAGARELA";
	public static final String DONALDO_DOZE_BOLSOS = "DONALDO_DOZE_BOLSOS";
	public static final String NAVIO_FANTASMA = "NAVIO_FANTASMA";

	public EfeitoCarta {
		codigo = codigo == null ? "" : codigo.trim();
		if (confirmado && codigo.isEmpty()) {
			throw new IllegalArgumentException("Efeito confirmado exige código");
		}
	}

	/** Efeito sem código e não confirmado (placeholder). */
	public static EfeitoCarta pendente() {
		return new EfeitoCarta("", false);
	}

	/** Efeito com código conhecido, mas ainda sem confirmação do catálogo. */
	public static EfeitoCarta naoConfirmado(String codigo) {
		return new EfeitoCarta(codigo, false);
	}

	/** Efeito explicitamente confirmado pelo catálogo; o código é obrigatório. */
	public static EfeitoCarta confirmado(String codigo) {
		return new EfeitoCarta(Objects.requireNonNull(codigo, "código é obrigatório"), true);
	}

	/** Indica se o efeito está pendente (sem código e não confirmado). */
	public boolean estaPendente() {
		return codigo.isEmpty() && !confirmado;
	}
}
