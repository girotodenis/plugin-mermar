package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.efeito.evento.AtaqueSanJuan;
import com.dsg.nexusmod.mermar.dominio.efeito.evento.Clemencia;
import com.dsg.nexusmod.mermar.dominio.efeito.evento.EfeitoEvento;
import com.dsg.nexusmod.mermar.dominio.efeito.evento.ForteNoCrime;
import com.dsg.nexusmod.mermar.dominio.efeito.evento.GuerraEPaz;
import com.dsg.nexusmod.mermar.dominio.efeito.evento.MuitoQuieto;
import com.dsg.nexusmod.mermar.dominio.efeito.evento.NpcEntrada;
import com.dsg.nexusmod.mermar.dominio.efeito.evento.Praga;
import com.dsg.nexusmod.mermar.dominio.efeito.evento.Tempestade;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.AcabarComORum;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.AcumularEmQualquerPorto;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.AmizadeConveniente;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.AprendizAdepto;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.AtividadeNaval;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.BrindemRapazes;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.Contrabando;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.DiarioDoCapitao;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.EfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.EleFoiPorAli;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.Escolta;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.EvitarAbordagem;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.ExploracaoHabil;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.FalsasAcusacoes;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.GrandeEscapada;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.Interrogar;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.Malandragem;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.Motim;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.NavegarPerfeitamente;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.NavioComUmaHistoria;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.Neblina;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.NovosTruques;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.OAzarado;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.Perdoar;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.PresaFacil;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.RajadaDeVento;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.RecargaRapida;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.ReparosEmergenciais;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.RerrolarCanhao;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.RerrolarCombateDeTripulacao;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.RerrolarNavegacao;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.SalveOQuePuder;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.Sobrevivente;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.SubornoNoMar;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.TiroFrouxo;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.Traido;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.Tramar;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.VitimaDeInfluencia;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.Cacado;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.CargaPreciosa;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.CartaCorsaria;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.ColonosEmPerigo;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.ContrabandoDeArmas;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.ContratadorDeNavio;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.DataProibida;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.EscoltaReal;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.FloraDeFauna;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.FraudeSuja;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.IntimidarEstaleiro;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.LillyLivre;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.MagiaNegra;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.MateAEscoriaPirata;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.MercadoresFrancesesDevemMorrer;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.OPaiDaDesculpa;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.OPerito;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.PostosComerciaisHolandeses;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.ReunirInformacao;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.ReunirPoder;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.SigaOCaminho;
import com.dsg.nexusmod.mermar.dominio.efeito.missao.TransporteDePrisioneiro;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.ADamaDeBranco;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.Abandonado;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.AlanMacCall;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.Casamento;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.CavernasCosteiras;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.CombateTesouro;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.CoresFalsas;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.DonaldoDozeBolsos;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.EfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.FilhaTagarela;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.GrandeSuprimento;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.LasTresTorres;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.MilharesDeProdutos;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.MuitasBruxas;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.NavioFantasma;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.NaviosBaratosEReparos;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.NobresEspanhois;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.OEstoquePirata;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.ONavioDeEscravos;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.OoCovarde;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.PerdidoNoMar;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.PostoComercialHolandes;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.RumorSemEfeito;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.UmEmpregadorDesesperado;
import com.dsg.nexusmod.mermar.dominio.efeito.rumor.VisitaAoMarques;

/**
 * Fonte única dos códigos de efeito implementados por família. O registro RUMOR
 * aponta para estratégias {@link EfeitoRumor}; o registro GLORIA aponta para
 * estratégias {@link EfeitoGloria}; o registro EVENTO aponta para estratégias
 * {@link EfeitoEvento}; o registro MISSAO aponta para estratégias
 * {@link EfeitoMissao}.
 *
 * <p>Os mapas são imutáveis e populados apenas na construção da instância
 * {@link #PADRAO} (enumerações singleton sem estado). O despacho pelo código do
 * efeito substitui switches manuais: código ausente significa efeito não
 * implementado/bloqueado. A camada de efeitos não importa {@code Partida} para
 * consultar o registro.</p>
 */
public final class RegistroEfeitos {

	/** Instância única usada pelo domínio para consultar estratégias por código. */
	public static final RegistroEfeitos PADRAO = new RegistroEfeitos();

	/**
	 * Marcador comum de estratégias registradas por família (permite identificar
	 * no registro os tipos que representam efeitos de cartas).
	 */
	public interface EstrategiaEfeito {
	}

	private final Registro<EfeitoRumor> rumor;
	private final Registro<EfeitoGloria> gloria;
	private final Registro<EfeitoEvento> evento;
	private final Registro<EfeitoMissao> missao;

	private RegistroEfeitos() {
		this.rumor = new Registro<>(Map.ofEntries(
				entradaRumor(EfeitoCarta.RUMOR_PADRAO, RumorSemEfeito.INSTANCIA),
				entradaRumor(EfeitoCarta.RUMOR_TESTE, RumorSemEfeito.INSTANCIA),
				entradaRumor(EfeitoCarta.O_COVARDE, OoCovarde.INSTANCIA),
				entradaRumor(EfeitoCarta.ILHA_DO_TESOURO, CombateTesouro.ILHA_DO_TESOURO),
				entradaRumor(EfeitoCarta.MUITAS_BRUXAS, MuitasBruxas.INSTANCIA),
				entradaRumor(EfeitoCarta.O_NAVIO_DE_ESCRAVOS, ONavioDeEscravos.INSTANCIA),
				entradaRumor(EfeitoCarta.POSTO_COMERCIAL_HOLANDES, PostoComercialHolandes.INSTANCIA),
				entradaRumor(EfeitoCarta.LAS_TRES_TORRES, LasTresTorres.INSTANCIA),
				entradaRumor(EfeitoCarta.CAVERNAS_COSTEIRAS, CavernasCosteiras.INSTANCIA),
				entradaRumor(EfeitoCarta.PERDIDO_NO_MAR, PerdidoNoMar.INSTANCIA),
				entradaRumor(EfeitoCarta.NOBRES_ESPANHOIS, NobresEspanhois.INSTANCIA),
				entradaRumor(EfeitoCarta.CORES_FALSAS, CoresFalsas.INSTANCIA),
				entradaRumor(EfeitoCarta.CASAMENTO, Casamento.INSTANCIA),
				entradaRumor(EfeitoCarta.NAVIOS_BARATOS_E_REPAROS, NaviosBaratosEReparos.INSTANCIA),
				entradaRumor(EfeitoCarta.ALAN_MACCALL, AlanMacCall.INSTANCIA),
				entradaRumor(EfeitoCarta.ABANDONADO, Abandonado.INSTANCIA),
				entradaRumor(EfeitoCarta.VISITA_AO_MARQUES, VisitaAoMarques.INSTANCIA),
				entradaRumor(EfeitoCarta.GRANDE_SUPRIMENTO, GrandeSuprimento.INSTANCIA),
				entradaRumor(EfeitoCarta.MILHARES_DE_PRODUTOS, MilharesDeProdutos.INSTANCIA),
				entradaRumor(EfeitoCarta.UM_EMPREGADOR_DESESPERADO, UmEmpregadorDesesperado.INSTANCIA),
				entradaRumor(EfeitoCarta.TESOURO_INDIANO, CombateTesouro.TESOURO_INDIANO),
				entradaRumor(EfeitoCarta.A_DAMA_DE_BRANCO, ADamaDeBranco.INSTANCIA),
				entradaRumor(EfeitoCarta.O_ESTOQUE_PIRATA, OEstoquePirata.INSTANCIA),
				entradaRumor(EfeitoCarta.FILHA_TAGARELA, FilhaTagarela.INSTANCIA),
				entradaRumor(EfeitoCarta.DONALDO_DOZE_BOLSOS, DonaldoDozeBolsos.INSTANCIA),
				entradaRumor(EfeitoCarta.NAVIO_FANTASMA, NavioFantasma.INSTANCIA)));
		this.gloria = new Registro<>(Map.ofEntries(
				entradaGloria(EfeitoCarta.APRENDIZ_ADEPTO, AprendizAdepto.INSTANCIA),
				entradaGloria(EfeitoCarta.SOBREVIVENTE, Sobrevivente.INSTANCIA),
				entradaGloria(EfeitoCarta.ACUMULAR_EM_QUALQUER_PORTO, AcumularEmQualquerPorto.INSTANCIA),
				entradaGloria(EfeitoCarta.CONTRABANDO, Contrabando.INSTANCIA),
				entradaGloria(EfeitoCarta.MOTIM, Motim.INSTANCIA),
				entradaGloria(EfeitoCarta.EXPLORACAO_HABIL, ExploracaoHabil.INSTANCIA),
				entradaGloria(EfeitoCarta.FALSAS_ACUSACOES, FalsasAcusacoes.INSTANCIA),
				entradaGloria(EfeitoCarta.TRAMAR, Tramar.INSTANCIA),
				entradaGloria(EfeitoCarta.O_AZARADO, OAzarado.INSTANCIA),
				entradaGloria(EfeitoCarta.TRAIDO, Traido.INSTANCIA),
				entradaGloria(EfeitoCarta.NEBLINA, Neblina.INSTANCIA),
				entradaGloria(EfeitoCarta.ESCOLTA, Escolta.INSTANCIA),
				entradaGloria(EfeitoCarta.REPAROS_EMERGENCIAIS, ReparosEmergenciais.INSTANCIA),
				entradaGloria(EfeitoCarta.BRINDEM_RAPAZES, BrindemRapazes.INSTANCIA),
				entradaGloria(EfeitoCarta.PRESA_FACIL, PresaFacil.INSTANCIA),
				entradaGloria(EfeitoCarta.RERROLAR_COMBATE_DE_TRIPULACAO,
						RerrolarCombateDeTripulacao.INSTANCIA),
				entradaGloria(EfeitoCarta.PERDOAR, Perdoar.INSTANCIA),
				entradaGloria(EfeitoCarta.MALANDRAGEM, Malandragem.INSTANCIA),
				entradaGloria(EfeitoCarta.NAVEGAR_PERFEITAMENTE, NavegarPerfeitamente.INSTANCIA),
				entradaGloria(EfeitoCarta.RERROLAR_CANHAO, RerrolarCanhao.INSTANCIA),
				entradaGloria(EfeitoCarta.RECARGA_RAPIDA, RecargaRapida.INSTANCIA),
				entradaGloria(EfeitoCarta.RERROLAR_NAVEGACAO, RerrolarNavegacao.INSTANCIA),
				entradaGloria(EfeitoCarta.TIRO_FROUXO, TiroFrouxo.INSTANCIA),
				entradaGloria(EfeitoCarta.EVITAR_ABORDAGEM, EvitarAbordagem.INSTANCIA),
				entradaGloria(EfeitoCarta.RAJADA_DE_VENTO, RajadaDeVento.INSTANCIA),
				entradaGloria(EfeitoCarta.NAVIO_COM_UMA_HISTORIA, NavioComUmaHistoria.INSTANCIA),
				entradaGloria(EfeitoCarta.AMIZADE_CONVENIENTE, AmizadeConveniente.INSTANCIA),
				entradaGloria(EfeitoCarta.VITIMA_DE_INFLUENCIA, VitimaDeInfluencia.INSTANCIA),
				entradaGloria(EfeitoCarta.DIARIO_DO_CAPITAO, DiarioDoCapitao.INSTANCIA),
				entradaGloria(EfeitoCarta.SUBORNO_NO_MAR, SubornoNoMar.INSTANCIA),
				entradaGloria(EfeitoCarta.GRANDE_ESCAPADA, GrandeEscapada.INSTANCIA),
				entradaGloria(EfeitoCarta.ACABAR_COM_O_RUM, AcabarComORum.INSTANCIA),
				entradaGloria(EfeitoCarta.SALVE_O_QUE_PUDER, SalveOQuePuder.INSTANCIA),
				entradaGloria(EfeitoCarta.NOVOS_TRUQUES, NovosTruques.INSTANCIA),
				entradaGloria(EfeitoCarta.INTERROGAR, Interrogar.INSTANCIA),
				entradaGloria(EfeitoCarta.ATIVIDADE_NAVAL, AtividadeNaval.INSTANCIA),
				entradaGloria(EfeitoCarta.ELE_FOI_POR_ALI, EleFoiPorAli.INSTANCIA)));
		this.evento = new Registro<>(Map.ofEntries(
				entradaEvento(EfeitoCarta.GUERRA_E_PAZ, GuerraEPaz.INSTANCIA),
				entradaEvento(EfeitoCarta.CLEMENCIA, Clemencia.INSTANCIA),
				entradaEvento(EfeitoCarta.ATAQUE_SAN_JUAN, AtaqueSanJuan.INSTANCIA),
				entradaEvento(EfeitoCarta.MUITO_QUIETO, MuitoQuieto.INSTANCIA),
				entradaEvento(EfeitoCarta.FORTE_NO_CRIME, ForteNoCrime.INSTANCIA),
				entradaEvento(EfeitoCarta.PRAGA, Praga.INSTANCIA),
				entradaEvento(EfeitoCarta.TEMPESTADE, Tempestade.INSTANCIA),
				entradaEvento(EfeitoCarta.NPC_ENTRADA, NpcEntrada.INSTANCIA)));
		this.missao = new Registro<>(Map.ofEntries(
				entradaMissao(EfeitoCarta.CACADO, Cacado.INSTANCIA),
				entradaMissao(EfeitoCarta.FLORA_DE_FAUNA, FloraDeFauna.INSTANCIA),
				entradaMissao(EfeitoCarta.CARTA_HOLANDESA_DE_CORSO, CartaCorsaria.HOLANDA),
				entradaMissao(EfeitoCarta.O_PAI_DA_DESCULPA, OPaiDaDesculpa.INSTANCIA),
				entradaMissao(EfeitoCarta.CONTRABANDO_DE_ARMAS, ContrabandoDeArmas.INSTANCIA),
				entradaMissao(EfeitoCarta.MAGIA_NEGRA, MagiaNegra.INSTANCIA),
				entradaMissao(EfeitoCarta.CARTA_FRANCESA_DE_CORSO, CartaCorsaria.FRANCA),
				entradaMissao(EfeitoCarta.DATA_PROIBIDA, DataProibida.INSTANCIA),
				entradaMissao(EfeitoCarta.MERCADORES_FRANCESES_DEVEM_MORRER,
						MercadoresFrancesesDevemMorrer.INSTANCIA),
				entradaMissao(EfeitoCarta.REUNIR_PODER, ReunirPoder.INSTANCIA),
				entradaMissao(EfeitoCarta.CARTA_ESPANHOLA_DE_CORSO, CartaCorsaria.ESPANHA),
				entradaMissao(EfeitoCarta.MATE_A_ESCORIA_PIRATA, MateAEscoriaPirata.INSTANCIA),
				entradaMissao(EfeitoCarta.REUNIR_INFORMACAO, ReunirInformacao.INSTANCIA),
				entradaMissao(EfeitoCarta.SIGA_O_CAMINHO, SigaOCaminho.INSTANCIA),
				entradaMissao(EfeitoCarta.CARTA_INGLESA_DE_CORSO, CartaCorsaria.INGLATERRA),
				entradaMissao(EfeitoCarta.POSTOS_COMERCIAIS_HOLANDESES, PostosComerciaisHolandeses.INSTANCIA),
				entradaMissao(EfeitoCarta.FRAUDE_SUJA, FraudeSuja.INSTANCIA),
				entradaMissao(EfeitoCarta.COLONOS_EM_PERIGO, ColonosEmPerigo.INSTANCIA),
				entradaMissao(EfeitoCarta.CARGA_PRECIOSA, CargaPreciosa.INSTANCIA),
				entradaMissao(EfeitoCarta.LILLY_LIVRE, LillyLivre.INSTANCIA),
				entradaMissao(EfeitoCarta.CONTRATADOR_DE_NAVIO, ContratadorDeNavio.INSTANCIA),
				entradaMissao(EfeitoCarta.TRANSPORTE_DE_PRISIONEIRO, TransporteDePrisioneiro.INSTANCIA),
				entradaMissao(EfeitoCarta.ESCOLTA_REAL, EscoltaReal.INSTANCIA),
				entradaMissao(EfeitoCarta.INTIMIDAR_ESTALEIRO, IntimidarEstaleiro.INSTANCIA),
				entradaMissao(EfeitoCarta.O_PERITO, OPerito.INSTANCIA)));
	}

	private static Map.Entry<String, EfeitoEvento> entradaEvento(String codigo, EfeitoEvento estrategia) {
		return Map.entry(codigo, estrategia);
	}

	private static Map.Entry<String, EfeitoGloria> entradaGloria(String codigo, EfeitoGloria estrategia) {
		return Map.entry(codigo, estrategia);
	}

	private static Map.Entry<String, EfeitoRumor> entradaRumor(String codigo, EfeitoRumor estrategia) {
		return Map.entry(codigo, estrategia);
	}

	private static Map.Entry<String, EfeitoMissao> entradaMissao(String codigo, EfeitoMissao estrategia) {
		return Map.entry(codigo, estrategia);
	}

	/**
	 * Registro de estratégias de RUMOR por código de efeito.
	 *
	 * @return registro imutável de estratégias {@link EfeitoRumor}
	 */
	public Registro<EfeitoRumor> rumor() {
		return rumor;
	}

	/**
	 * Registro de estratégias de GLORIA por código de efeito.
	 *
	 * @return registro imutável de estratégias {@link EfeitoGloria}
	 */
	public Registro<EfeitoGloria> gloria() {
		return gloria;
	}

	/**
	 * Registro de estratégias de EVENTO por código de efeito.
	 *
	 * @return registro imutável de estratégias {@link EfeitoEvento}
	 */
	public Registro<EfeitoEvento> evento() {
		return evento;
	}

	/**
	 * Registro de estratégias de MISSAO por código de efeito.
	 *
	 * @return registro imutável de estratégias {@link EfeitoMissao}
	 */
	public Registro<EfeitoMissao> missao() {
		return missao;
	}

	/**
	 * Indica se um código de efeito está implementado para o tipo de carta
	 * informado. Tipos sem família de efeitos (CARGA, MODIFICACAO,
	 * ARMA_ESPECIAL) e tipo nulo retornam {@code false}.
	 *
	 * @param tipo família da carta
	 * @param codigo código do efeito
	 * @return {@code true} se houver estratégia registrada para o par
	 */
	public boolean contem(TipoCarta tipo, String codigo) {
		if (tipo == null) {
			return false;
		}
		return switch (tipo) {
			case RUMOR -> rumor.contem(codigo);
			case GLORIA -> gloria.contem(codigo);
			case EVENTO -> evento.contem(codigo);
			case MISSAO -> missao.contem(codigo);
			case CARGA, MODIFICACAO, ARMA_ESPECIAL -> false;
		};
	}

	/**
	 * Mapa imutável de estratégias de uma família, indexado pelo código de efeito.
	 *
	 * @param <E> contrato de estratégia da família
	 */
	public static final class Registro<E> {

		private final Map<String, E> estrategias;

		private Registro(Map<String, E> estrategias) {
			this.estrategias = Map.copyOf(estrategias);
		}

		/**
		 * Indica se existe estratégia registrada para o código.
		 *
		 * @param codigo código de efeito, pode ser nulo
		 * @return {@code true} quando o código está registrado
		 */
		public boolean contem(String codigo) {
			return codigo != null && estrategias.containsKey(codigo);
		}

		/**
		 * Obtém a estratégia registrada para o código.
		 *
		 * @param codigo código de efeito, pode ser nulo
		 * @return estratégia correspondente, ou vazio quando o código é nulo ou
		 * desconhecido
		 */
		public Optional<E> obter(String codigo) {
			return codigo == null ? Optional.empty() : Optional.ofNullable(estrategias.get(codigo));
		}

		/**
		 * Obtém a estratégia registrada para o código apenas se ela implementar o
		 * tipo informado (consulta de capacidades opcionais, como
		 * {@link EfeitoCombate} e {@link EfeitoAtaqueMercante}).
		 *
		 * @param codigo código de efeito
		 * @param tipo tipo/capacidade esperada
		 * @param <T> capacidade consultada
		 * @return estratégia convertida para a capacidade, ou vazio se ausente ou
		 * de tipo diferente
		 */
		public <T> Optional<T> obter(String codigo, Class<T> tipo) {
			return obter(codigo).filter(tipo::isInstance).map(tipo::cast);
		}

		/**
		 * Códigos de efeito registrados nesta família.
		 *
		 * @return visão imutável dos códigos registrados
		 */
		public Set<String> codigos() {
			return estrategias.keySet();
		}
	}
}
