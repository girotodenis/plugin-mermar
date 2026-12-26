package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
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
 * {@link EfeitoEvento}.
 */
public final class RegistroEfeitos {

	public static final RegistroEfeitos PADRAO = new RegistroEfeitos();

	public interface EstrategiaEfeito {
	}

	private final Registro<EfeitoRumor> rumor;
	private final Registro<EfeitoGloria> gloria;
	private final Registro<EfeitoEvento> evento;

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

	public Registro<EfeitoRumor> rumor() {
		return rumor;
	}

	public Registro<EfeitoGloria> gloria() {
		return gloria;
	}

	public Registro<EfeitoEvento> evento() {
		return evento;
	}

	public static final class Registro<E> {

		private final Map<String, E> estrategias;

		private Registro(Map<String, E> estrategias) {
			this.estrategias = Map.copyOf(estrategias);
		}

		public boolean contem(String codigo) {
			return codigo != null && estrategias.containsKey(codigo);
		}

		public Optional<E> obter(String codigo) {
			return codigo == null ? Optional.empty() : Optional.ofNullable(estrategias.get(codigo));
		}

		public <T> Optional<T> obter(String codigo, Class<T> tipo) {
			return obter(codigo).filter(tipo::isInstance).map(tipo::cast);
		}

		public Set<String> codigos() {
			return estrategias.keySet();
		}
	}
}
