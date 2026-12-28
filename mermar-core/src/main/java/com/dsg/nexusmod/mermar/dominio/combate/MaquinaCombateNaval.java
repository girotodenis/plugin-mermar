package com.dsg.nexusmod.mermar.dominio.combate;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Abordagem;
import com.dsg.nexusmod.mermar.dominio.ArmasEspeciais;
import com.dsg.nexusmod.mermar.dominio.Combate;
import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.LocalizacaoDano;
import com.dsg.nexusmod.mermar.dominio.TestePericia;

/**
 * Máquina de estados do combate naval. O estado fica em
 * {@link EstadoCombateNaval}; efeitos externos passam por
 * {@link AmbienteCombateNaval}; a abertura das decisões tipadas e as
 * consequências globais permanecem no anfitrião, comunicadas por
 * {@link PassoCombate}.
 */
public final class MaquinaCombateNaval {

	private static final String OPCAO_NAO_USAR = "NAO_USAR";

	private final EstadoCombateNaval estado;
	private final AmbienteCombateNaval ambiente;

	public MaquinaCombateNaval(EstadoCombateNaval estado, AmbienteCombateNaval ambiente) {
		this.estado = Objects.requireNonNull(estado, "estado é obrigatório");
		this.ambiente = Objects.requireNonNull(ambiente, "ambiente é obrigatório");
	}

	public void iniciar(Combate combate) {
		estado.definirCombateAtual(combate);
		estado.impactosPendentesCombate().clear();
		estado.limparRecargasPendentes();
		estado.impactosCombateAtual().clear();
		estado.locaisDestruidosNaRodada().clear();
		estado.puasUsadasNoCombate().clear();
		estado.ganchosUsadosNoCombate().clear();
		estado.limparGanchosDaRodada();
		estado.limparDecisaoAbordagem();
		estado.usosHabilidadesNoCombate().clear();
		estado.especialistasNavegacaoUsados().clear();
		estado.limparEspecialistasImpactoUsados();
		estado.reiniciarAcertosLocais();
		estado.habilidadesDecididasNaRodada().clear();
		estado.definirImpactosRodadaAgressor(0);
		estado.definirImpactosRodadaDefensor(0);
		estado.puasOportunidades().clear();
		estado.armasOportunidades().clear();
		estado.ganchosOportunidades().clear();
		estado.gloriaNavegacaoOportunidades().clear();
		estado.limparAjusteSucessosOportunidades();
		estado.limparProtecoesInicioCombate();
		estado.limparEscoltas();
		estado.limparNaviosMissao();
		estado.definirEtapaCombate(EtapaCombate.DECLARACAO);
		estado.definirAposFilaImpactos(null);
		estado.definirIndiceImpactoAtual(0);
		estado.definirPosCombateProcessado(false);
	}

	public Optional<PassoCombate> avancar() {
		while (true) {
			Combate combate = estado.combateAtual();
			if (combate == null) {
				return Optional.empty();
			}
			if (combate.encerrado()) {
				return Optional.of(new PassoCombate.FinalizarCombate());
			}
			if (estado.etapaCombate() == null) {
				estado.definirEtapaCombate(EtapaCombate.DECLARACAO);
			}
			switch (estado.etapaCombate()) {
				case DECLARACAO -> {
					if (alguemAfundouEmCombate()) {
						processarAfundamento();
						continue;
					}
					String declarante = combate.proximoDeclarante();
					if (declarante != null) {
						return Optional.of(new PassoCombate.PedidoDecisaoDeclaracao(declarante));
					}
					prepararOportunidadesPuas();
					estado.definirEtapaCombate(EtapaCombate.PUAS);
				}
				case PUAS -> {
					if (!estado.puasOportunidades().isEmpty()) {
						PuaOportunidade oportunidade = estado.puasOportunidades().remove(0);
						return Optional.of(new PassoCombate.PedidoDecisaoPuas(oportunidade.donoId(),
								oportunidade.alvoId()));
					}
					if (alguemAfundouEmCombate()) {
						estado.definirEtapaCombate(EtapaCombate.POS_IMPACTOS);
					} else if (ambosEscolheramFugir()) {
						encerrarCombate(Combate.Desfecho.FUGA_DUPLA, null, null,
								"Ambos escolheram fugir; combate encerrado sem disputa");
					} else {
						estado.definirEtapaCombate(EtapaCombate.NAVEGACAO);
					}
				}
				case NAVEGACAO -> {
					if (combate.testeAgressor() == null || combate.testeDefensor() == null) {
						rolarTestesNavegacao();
					}
					prepararOportunidadesGanchos();
					estado.gloriaNavegacaoOportunidades().clear();
					for (String participante : List.of(combate.agressorId(), combate.defensorId())) {
						if (ambiente.ehJogador(participante)
								&& (!ambiente.cartasGloriaRerrolarNavegacao(participante).isEmpty()
										|| ambiente.podeRerrolarNavegacaoEspecialista(participante))) {
							estado.gloriaNavegacaoOportunidades().add(participante);
						}
					}
					estado.definirEtapaCombate(EtapaCombate.GLORIA_NAVEGACAO);
				}
				case GLORIA_NAVEGACAO -> {
					Optional<PassoCombate> passo = processarGloriaNavegacaoNaval();
					if (passo.isPresent()) {
						return passo;
					}
					estado.definirEtapaCombate(EtapaCombate.GANCHOS);
				}
				case GANCHOS -> {
					Optional<PassoCombate> passo = processarProximoGancho();
					if (passo.isPresent()) {
						return passo;
					}
					prepararOportunidadesAjusteSucessosNavegacao();
					estado.definirEtapaCombate(EtapaCombate.AJUSTE_SUCESSOS_NAVEGACAO);
				}
				case AJUSTE_SUCESSOS_NAVEGACAO -> {
					Optional<PassoCombate> passo = processarAjusteSucessosNavegacao();
					if (passo.isPresent()) {
						return passo;
					}
					estado.definirEtapaCombate(EtapaCombate.RESOLUCAO);
				}
				case RESOLUCAO -> {
					prepararResolucaoRodadaNaval();
					estado.definirEtapaCombate(EtapaCombate.EVITAR_IMPACTO);
				}
				case EVITAR_IMPACTO -> {
					Optional<PassoCombate> passo = processarHabilidadeEvitarImpactoPirata();
					if (passo.isPresent()) {
						return passo;
					}
					rolarLocalizacoesPendentes();
					estado.definirEtapaCombate(EtapaCombate.ARMA_ESPECIAL);
				}
				case ARMA_ESPECIAL -> {
					Optional<PassoCombate> passo = processarProximaArmaEspecial();
					if (passo.isPresent()) {
						return passo;
					}
					estado.definirIndiceImpactoAtual(0);
					estado.definirAposFilaImpactos(EtapaCombate.POS_IMPACTOS);
					estado.definirEtapaCombate(EtapaCombate.IMPACTOS);
				}
				case IMPACTOS -> {
					Optional<PassoCombate> recarga = processarRecargaRapidaPendente();
					if (recarga.isPresent()) {
						return recarga;
					}
					Optional<PassoCombate> passo = processarFilaImpactos();
					if (passo.isPresent()) {
						return passo;
					}
					EtapaCombate proximaEtapa = estado.aposFilaImpactos() == null
							? EtapaCombate.POS_IMPACTOS
							: estado.aposFilaImpactos();
					estado.definirAposFilaImpactos(null);
					estado.definirEtapaCombate(proximaEtapa);
				}
				case POS_IMPACTOS -> processarPosImpactos();
				case ABORDAGEM -> {
					Optional<PassoCombate> passo = processarAbordagem();
					if (passo.isPresent()) {
						return passo;
					}
				}
				default -> throw new IllegalStateException(
						"Etapa de combate desconhecida: " + estado.etapaCombate());
			}
		}
	}

	public void encerrarEtapa() {
		estado.definirEtapaCombate(null);
	}

	public boolean iniciarPosCombate() {
		if (estado.posCombateProcessado()) {
			return false;
		}
		estado.definirPosCombateProcessado(true);
		return true;
	}

	public void registrarUsoHabilidade(String jogadorId, HabilidadeCapitao habilidade) {
		String chave = jogadorId + ":" + habilidade.codigo();
		estado.usosHabilidadesNoCombate().merge(chave, 1, Integer::sum);
	}

	private boolean habilidadeDisponivel(String jogadorId, HabilidadeCapitao habilidade) {
		int usos = ambiente.usosHabilidadeCombate(jogadorId, habilidade);
		return estado.usosHabilidadesNoCombate()
				.getOrDefault(jogadorId + ":" + habilidade.codigo(), 0) < usos;
	}

	public void encerrarCombate(Combate.Desfecho desfecho, String vencedorId, String perdedorId, String motivo) {
		Combate combate = estado.combateAtual();
		if (combate == null || combate.encerrado()) {
			return;
		}
		combate.encerrar(desfecho, vencedorId, perdedorId, motivo);
		ambiente.registrarEventoCombate(combate.agressorId(), "COMBATE_FIM",
				motivo + (vencedorId == null ? "" : " (vencedor: " + vencedorId + ")"));
		estado.definirEtapaCombate(null);
	}

	private void encerrarCombateComFuga(String fugitivoId, String motivo) {
		Combate combate = estado.combateAtual();
		if (combate == null || combate.encerrado()) {
			return;
		}
		combate.encerrarComFuga(fugitivoId, motivo);
		ambiente.registrarEventoCombate(fugitivoId, "COMBATE_FIM", motivo);
		estado.definirEtapaCombate(null);
	}

	public void usarPuas(String donoId, String alvoId) {
		estado.puasUsadasNoCombate().add(donoId);
		ambiente.registrarEventoCombate(donoId, "COMBATE_PUAS",
				"Puas de " + donoId + " acionadas contra " + alvoId);
		estado.impactosPendentesCombate().clear();
		int acertoId = ambiente.ehJogador(donoId) ? estado.novoAcertoId() : 0;
		estado.impactosPendentesCombate().add(new ImpactoPendente(1, donoId, alvoId,
				LocalizacaoDano.rolar(ambiente.dado(), 1), true, acertoId));
		estado.definirIndiceImpactoAtual(0);
		estado.definirAposFilaImpactos(EtapaCombate.PUAS);
		estado.definirEtapaCombate(EtapaCombate.IMPACTOS);
	}

	/**
	 * Ajusta os sucessos do teste de Navegação de um participante na disputa
	 * corrente (ex.: Rajada de vento adiciona 1 sucesso próprio ou remove 1 do
	 * oponente) antes da resolução da rodada.
	 */
	public void ajustarSucessosNavegacao(String participanteId, int delta) {
		Combate combate = estado.combateAtual();
		if (combate == null) {
			throw new IllegalStateException("Nenhum combate naval ativo");
		}
		combate.ajustarSucessos(participanteId, delta);
	}

	public void reenfileirarGloriaNavegacao(String jogadorId) {
		estado.gloriaNavegacaoOportunidades().add(0, jogadorId);
	}

	/** Marca o uso do especialista de rerrolagem de Navegação nesta batalha. */
	public void marcarEspecialistaNavegacaoUsado(String jogadorId) {
		estado.especialistasNavegacaoUsados().add(jogadorId);
	}

	public void marcarGanchoUsado(String participante, String armaId) {
		estado.ganchosUsadosNoCombate().add(participante + ":" + armaId);
		estado.ganchosUsadosNaRodada().add(participante + ":" + armaId);
	}

	/**
	 * Marca que a abordagem em curso foi cancelada por reação do alvo (ex.:
	 * Evitar abordagem); o combate naval continua na rodada seguinte.
	 */
	public void cancelarAbordagem() {
		estado.marcarAbordagemCancelada();
	}

	public void consumirImpactoEvitado(boolean participanteAgressor) {
		if (participanteAgressor) {
			estado.definirImpactosRodadaDefensor(Math.max(0, estado.impactosRodadaDefensor() - 1));
		} else {
			estado.definirImpactosRodadaAgressor(Math.max(0, estado.impactosRodadaAgressor() - 1));
		}
	}

	public void redirecionarImpactosComArma(String donoId, String armaId, ArmasEspeciais.Tipo tipo) {
		for (ImpactoPendente imp : estado.impactosPendentesCombate()) {
			if (imp.origemId.equals(donoId) && imp.rolagem.escolhaDoAlvo() && !imp.redirecionadoPorArma) {
				imp.redirecionadoPorArma = true;
				imp.localArma = tipo.localRedirecionado();
				imp.armaEspecial = armaId;
			}
		}
	}

	public int cancelarImpactoPendente(String jogadorId) {
		List<ImpactoPendente> pendentes = estado.impactosPendentesCombate();
		for (int i = 0; i < pendentes.size(); i++) {
			ImpactoPendente impacto = pendentes.get(i);
			if (jogadorId.equals(impacto.alvoId)) {
				pendentes.remove(i);
				return 1;
			}
		}
		return 0;
	}

	public int cancelarImpactoPendenteForaTripulacao(String jogadorId) {
		List<ImpactoPendente> pendentes = estado.impactosPendentesCombate();
		for (int i = 0; i < pendentes.size(); i++) {
			ImpactoPendente impacto = pendentes.get(i);
			if (jogadorId.equals(impacto.alvoId) && impacto.localPretendido() != LocalImpacto.TRIPULACAO) {
				pendentes.remove(i);
				return 1;
			}
		}
		return 0;
	}

	private void prepararOportunidadesPuas() {
		Combate combate = estado.combateAtual();
		estado.puasOportunidades().clear();
		for (String participante : List.of(combate.agressorId(), combate.defensorId())) {
			if (!ambiente.ehJogador(participante) || estado.puasUsadasNoCombate().contains(participante)) {
				continue;
			}
			if (!ambiente.possuiPuas(participante)) {
				continue;
			}
			String oponente = combate.oponenteDe(participante);
			if (combate.acaoDe(oponente) == Combate.Acao.FUGIR) {
				estado.puasOportunidades().add(new PuaOportunidade(participante, oponente));
			}
		}
	}

	private boolean ambosEscolheramFugir() {
		Combate combate = estado.combateAtual();
		return combate.acaoDe(combate.agressorId()) == Combate.Acao.FUGIR
				&& combate.acaoDe(combate.defensorId()) == Combate.Acao.FUGIR;
	}

	private void rolarTestesNavegacao() {
		Combate combate = estado.combateAtual();
		String agressor = combate.agressorId();
		String defensor = combate.defensorId();
		Combate.CombatenteNaval estadoAgressor = ambiente.estadoNaval(agressor);
		Combate.CombatenteNaval estadoDefensor = ambiente.estadoNaval(defensor);
		String idA = ambiente.proximoTesteId();
		String idD = ambiente.proximoTesteId();
		TestePericia testeA = Combate.executarTesteNavegacao(idA, estadoAgressor, estadoDefensor,
				ambiente.dado(), Combate.CONTEXTO_NAVEGACAO);
		TestePericia testeD = Combate.executarTesteNavegacao(idD, estadoDefensor, estadoAgressor,
				ambiente.dado(), Combate.CONTEXTO_NAVEGACAO);
		ambiente.registrarTestePericia(testeA);
		ambiente.registrarTestePericia(testeD);
		combate.registrarTestes(testeA, testeD);
		ambiente.registrarEventoCombate(agressor, "COMBATE_NAVEGACAO",
				"Navegação: " + agressor + " " + testeA.sucessos() + " sucesso(s) / soma "
						+ testeA.somaNumerica() + "; " + defensor + " " + testeD.sucessos()
						+ " sucesso(s) / soma " + testeD.somaNumerica());
	}

	private void prepararOportunidadesGanchos() {
		Combate combate = estado.combateAtual();
		estado.ganchosOportunidades().clear();
		for (String participante : List.of(combate.agressorId(), combate.defensorId())) {
			if (!ambiente.ehJogador(participante)) {
				continue;
			}
			if (combate.acaoDe(participante) != Combate.Acao.ABORDAR) {
				continue;
			}
			for (String armaId : ambiente.armasDe(participante)) {
				String chave = participante + ":" + armaId;
				if (estado.ganchosUsadosNoCombate().contains(chave)) {
					continue;
				}
				Optional<ArmasEspeciais.Tipo> tipo = ambiente.tipoArmaEspecial(armaId);
				if (tipo.isPresent() && tipo.get() == ArmasEspeciais.Tipo.GANCHOS) {
					estado.ganchosOportunidades().add(participante);
					break;
				}
			}
		}
	}

	private Optional<PassoCombate> processarGloriaNavegacaoNaval() {
		Combate combate = estado.combateAtual();
		while (!estado.gloriaNavegacaoOportunidades().isEmpty()) {
			String jogadorId = estado.gloriaNavegacaoOportunidades().remove(0);
			List<String> opcoes = new ArrayList<>();
			opcoes.add(OPCAO_NAO_USAR);
			for (String carta : ambiente.cartasGloriaRerrolarNavegacao(jogadorId)) {
				boolean exigeAtirar = ambiente.cartaGloriaExigeAtirar(jogadorId, carta);
				boolean jogadorEhAgressor = combate.agressorId().equals(jogadorId);
				String alvoProprio = jogadorEhAgressor ? "AGRESSOR" : "DEFENSOR";
				String alvoOponente = jogadorEhAgressor ? "DEFENSOR" : "AGRESSOR";
				String oponenteId = combate.oponenteDe(jogadorId);
				boolean podeRepetirOponente = ambiente.cartaGloriaPodeRepetirTesteDoOponente(
						jogadorId, carta, oponenteId);
				if (exigeAtirar) {
					if (combate.acaoDe(jogadorId) == Combate.Acao.ATIRAR) {
						if (quantidadeDadosTeste(combate, alvoProprio) > 0) {
							opcoes.add(carta + "@" + alvoProprio);
						}
						if (quantidadeDadosTeste(combate, alvoOponente) > 0 && podeRepetirOponente) {
							opcoes.add(carta + "@" + alvoOponente);
						}
					} else if (combate.acaoDe(oponenteId) == Combate.Acao.ATIRAR
							&& quantidadeDadosTeste(combate, alvoOponente) > 0
							&& podeRepetirOponente) {
						opcoes.add(carta + "@" + alvoOponente);
					}
				} else {
					if (quantidadeDadosTeste(combate, "AGRESSOR") > 0
							&& (jogadorEhAgressor || podeRepetirOponente)) {
						opcoes.add(carta + "@AGRESSOR");
					}
					if (quantidadeDadosTeste(combate, "DEFENSOR") > 0
							&& (!jogadorEhAgressor || podeRepetirOponente)) {
						opcoes.add(carta + "@DEFENSOR");
					}
				}
			}
			if (ambiente.podeRerrolarNavegacaoEspecialista(jogadorId)) {
				String opcao = com.dsg.nexusmod.mermar.dominio.efeito.especialista
						.EfeitoCombateEspecialista.OPCAO_RERROLAR_NAVEGACAO;
				if (combate.testeAgressor().quantidadeDados() > 0) {
					opcoes.add(opcao + "@AGRESSOR");
				}
				if (combate.testeDefensor().quantidadeDados() > 0) {
					opcoes.add(opcao + "@DEFENSOR");
				}
			}
			if (opcoes.size() == 1) {
				continue;
			}
			return Optional.of(new PassoCombate.PedidoDecisaoGloriaNavegacao(jogadorId, opcoes));
		}
		return Optional.empty();
	}

	private static int quantidadeDadosTeste(Combate combate, String alvo) {
		TestePericia teste = "AGRESSOR".equals(alvo) ? combate.testeAgressor() : combate.testeDefensor();
		return teste == null ? 0 : teste.quantidadeDados();
	}

	/**
	 * Prepara a fila de jogadores que podem ajustar sucessos da disputa de
	 * Navegação nesta rodada: apenas quando alguém declarou fuga e o jogador
	 * possui carta em mão com a capacidade correspondente.
	 */
	private void prepararOportunidadesAjusteSucessosNavegacao() {
		Combate combate = estado.combateAtual();
		estado.limparAjusteSucessosOportunidades();
		if (combate.acaoDe(combate.agressorId()) != Combate.Acao.FUGIR
				&& combate.acaoDe(combate.defensorId()) != Combate.Acao.FUGIR) {
			return;
		}
		for (String participante : List.of(combate.agressorId(), combate.defensorId())) {
			if (!ambiente.ehJogador(participante)) {
				continue;
			}
			if (!ambiente.cartasGloriaAjustarSucessosNavegacao(participante).isEmpty()) {
				estado.ajusteSucessosOportunidades().add(participante);
			}
		}
	}

	private Optional<PassoCombate> processarAjusteSucessosNavegacao() {
		Combate combate = estado.combateAtual();
		while (!estado.ajusteSucessosOportunidades().isEmpty()) {
			String jogadorId = estado.ajusteSucessosOportunidades().remove(0);
			List<String> cartas = ambiente.cartasGloriaAjustarSucessosNavegacao(jogadorId);
			if (cartas.isEmpty()) {
				continue;
			}
			return Optional.of(new PassoCombate.PedidoDecisaoAjusteSucessosNavegacao(jogadorId,
					combate.oponenteDe(jogadorId), cartas));
		}
		return Optional.empty();
	}

	private Optional<PassoCombate> processarProximoGancho() {
		Combate combate = estado.combateAtual();
		while (!estado.ganchosOportunidades().isEmpty()) {
			String participante = estado.ganchosOportunidades().remove(0);
			String armaId = null;
			for (String idArma : ambiente.armasDe(participante)) {
				if (estado.ganchosUsadosNoCombate().contains(participante + ":" + idArma)) {
					continue;
				}
				Optional<ArmasEspeciais.Tipo> tipo = ambiente.tipoArmaEspecial(idArma);
				if (tipo.isPresent() && tipo.get() == ArmasEspeciais.Tipo.GANCHOS) {
					armaId = idArma;
					break;
				}
			}
			if (armaId == null) {
				continue;
			}
			TestePericia original = participante.equals(combate.agressorId())
					? combate.testeAgressor()
					: combate.testeDefensor();
			if (original == null) {
				continue;
			}
			List<Integer> dadosSelecionaveis = new ArrayList<>();
			for (int i = 0; i < original.quantidadeDados(); i++) {
				dadosSelecionaveis.add(i);
			}
			return Optional.of(new PassoCombate.PedidoDecisaoGanchos(participante, armaId, original,
					dadosSelecionaveis));
		}
		return Optional.empty();
	}

	private void prepararResolucaoRodadaNaval() {
		Combate combate = estado.combateAtual();
		String agressor = combate.agressorId();
		String defensor = combate.defensorId();
		Combate.CombatenteNaval estadoAgressor = ambiente.estadoNaval(agressor);
		Combate.CombatenteNaval estadoDefensor = ambiente.estadoNaval(defensor);
		Combate.ResultadoRodadaNaval resultado = combate.resolverRodadaComTestes(null, null,
				estadoAgressor, estadoDefensor);
		StringBuilder detalhe = new StringBuilder("Rodada naval ").append(resultado.rodada()).append(": ")
				.append(agressor).append("=").append(resultado.acaoAgressor()).append(", ")
				.append(defensor).append("=").append(resultado.acaoDefensor());
		if (resultado.disputa().houveVencedor()) {
			detalhe.append("; vencedor ").append(resultado.disputa().vencedorId());
		} else {
			detalhe.append("; ninguém venceu a disputa");
		}
		detalhe.append("; impactos devidos: ").append(agressor).append("=")
				.append(resultado.impactosAgressor()).append(", ").append(defensor).append("=")
				.append(resultado.impactosDefensor());
		ambiente.registrarEventoCombate(agressor, "COMBATE_RODADA", detalhe.toString());
		estado.impactosPendentesCombate().clear();
		estado.impactosCombateAtual().clear();
		estado.locaisDestruidosNaRodada().clear();
		estado.habilidadesDecididasNaRodada().clear();
		estado.armasOportunidades().clear();
		estado.definirImpactosRodadaAgressor(resultado.impactosAgressor());
		estado.definirImpactosRodadaDefensor(resultado.impactosDefensor());
	}

	private Optional<PassoCombate> processarHabilidadeEvitarImpactoPirata() {
		Combate combate = estado.combateAtual();
		for (String participante : List.of(combate.agressorId(), combate.defensorId())) {
			if (!ambiente.ehJogador(participante)) {
				continue;
			}
			String oponente = combate.oponenteDe(participante);
			Optional<HabilidadeCapitao> habilidadeOpt = ambiente
					.habilidadeEvitarImpactoCanhaoPirata(participante, oponente);
			if (habilidadeOpt.isEmpty()) {
				continue;
			}
			HabilidadeCapitao habilidade = habilidadeOpt.get();
			if (!habilidadeDisponivel(participante, habilidade)) {
				continue;
			}
			boolean participanteAgressor = participante.equals(combate.agressorId());
			int impactosRecebidos = participanteAgressor ? estado.impactosRodadaDefensor()
					: estado.impactosRodadaAgressor();
			if (impactosRecebidos <= 0) {
				continue;
			}
			String chave = participante + ":" + habilidade.codigo();
			if (!estado.habilidadesDecididasNaRodada().add(chave)) {
				continue;
			}
			return Optional.of(new PassoCombate.PedidoDecisaoEvitarImpacto(participante, participanteAgressor,
					oponente, habilidade));
		}
		return Optional.empty();
	}

	private void rolarLocalizacoesPendentes() {
		Combate combate = estado.combateAtual();
		String agressor = combate.agressorId();
		String defensor = combate.defensorId();
		int ordem = 1;
		int acertoAgressor = estado.impactosRodadaAgressor() > 0 && ambiente.ehJogador(agressor)
				? estado.novoAcertoId() : 0;
		int acertoDefensor = estado.impactosRodadaDefensor() > 0 && ambiente.ehJogador(defensor)
				? estado.novoAcertoId() : 0;
		for (int i = 0; i < estado.impactosRodadaAgressor(); i++) {
			estado.impactosPendentesCombate().add(new ImpactoPendente(ordem++, agressor, defensor,
					LocalizacaoDano.rolar(ambiente.dado(), ordem - 1), false, acertoAgressor));
		}
		for (int i = 0; i < estado.impactosRodadaDefensor(); i++) {
			estado.impactosPendentesCombate().add(new ImpactoPendente(ordem++, defensor, agressor,
					LocalizacaoDano.rolar(ambiente.dado(), ordem - 1), false, acertoDefensor));
		}
		estado.impactosPendentesCombate()
				.sort((a, b) -> Boolean.compare(a.rolagem.escolhaDoAlvo(), b.rolagem.escolhaDoAlvo()));
		prepararOportunidadesArmasEspeciais();
		registrarRecargasDaRodada(agressor, defensor, estado.impactosRodadaAgressor(),
				estado.impactosRodadaDefensor());
		estado.definirImpactosRodadaAgressor(0);
		estado.definirImpactosRodadaDefensor(0);
	}

	private void registrarRecargasDaRodada(String agressor, String defensor, int impactosAgressor,
			int impactosDefensor) {
		if (impactosAgressor > 0 && ambiente.ehJogador(agressor)) {
			estado.recargasPendentes().add(new RecargaPendente(agressor, defensor, impactosAgressor));
		}
		if (impactosDefensor > 0 && ambiente.ehJogador(defensor)) {
			estado.recargasPendentes().add(new RecargaPendente(defensor, agressor, impactosDefensor));
		}
	}

	private void prepararOportunidadesArmasEspeciais() {
		Combate combate = estado.combateAtual();
		for (String participante : List.of(combate.agressorId(), combate.defensorId())) {
			if (!ambiente.ehJogador(participante)) {
				continue;
			}
			boolean possuiSucesso = estado.impactosPendentesCombate().stream()
					.anyMatch(imp -> imp.origemId.equals(participante) && imp.rolagem.escolhaDoAlvo());
			if (!possuiSucesso) {
				continue;
			}
			for (String armaId : ambiente.armasDe(participante)) {
				Optional<ArmasEspeciais.Tipo> tipo = ambiente.tipoArmaEspecial(armaId);
				if (tipo.isEmpty()) {
					continue;
				}
				LocalImpacto redirecionado = tipo.get().localRedirecionado();
				if (redirecionado == null) {
					continue;
				}
				estado.armasOportunidades().add(new ArmaOportunidadeCombate(participante,
						combate.oponenteDe(participante), armaId, tipo.get()));
			}
		}
	}

	private Optional<PassoCombate> processarProximaArmaEspecial() {
		while (!estado.armasOportunidades().isEmpty()) {
			ArmaOportunidadeCombate oportunidade = estado.armasOportunidades().remove(0);
			if (!ambiente.armasDe(oportunidade.donoId()).contains(oportunidade.armaId())) {
				continue;
			}
			boolean possuiSucesso = estado.impactosPendentesCombate().stream()
					.anyMatch(imp -> imp.origemId.equals(oportunidade.donoId())
							&& imp.rolagem.escolhaDoAlvo() && !imp.redirecionadoPorArma);
			if (!possuiSucesso) {
				continue;
			}
			return Optional.of(new PassoCombate.PedidoDecisaoArmaEspecial(oportunidade.donoId(),
					oportunidade.armaId(), oportunidade.tipo()));
		}
		return Optional.empty();
	}

	private void processarPosImpactos() {
		Combate combate = estado.combateAtual();
		Combate.ResultadoRodadaNaval resultado = combate.ultimaRodada();
		if (resultado != null && resultado.fugaBloqueada()) {
			String vencedorFuga = resultado.disputa() == null ? null : resultado.disputa().vencedorId();
			ambiente.registrarEventoCombate(vencedorFuga == null ? combate.agressorId() : vencedorFuga,
					"COMBATE_FUGA_BLOQUEADA",
					"Fuga de " + vencedorFuga + " bloqueada: o oponente obteve sucesso");
		}
		if (alguemAfundouEmCombate()) {
			processarAfundamento();
			return;
		}
		if (resultado == null) {
			iniciarProximaRodadaCombate();
			return;
		}
		if (resultado.fugaDupla()) {
			encerrarCombate(Combate.Desfecho.FUGA_DUPLA, null, null,
					"Ambos escolheram fugir; combate encerrado sem disputa");
			return;
		}
		String vencedor = resultado.disputa() == null ? null : resultado.disputa().vencedorId();
		if (resultado.fugaBemSucedida() && vencedor != null) {
			encerrarCombateComFuga(vencedor, "Fuga bem-sucedida de " + vencedor);
			return;
		}
		if (resultado.fugaBloqueada()) {
			iniciarProximaRodadaCombate();
			return;
		}
		if (resultado.abordagem() && vencedor != null) {
			String alvo = combate.oponenteDe(vencedor);
			if (Abordagem.batalhaNavalContinua(ambiente.localDestruido(vencedor, LocalImpacto.CASCO),
					ambiente.tripulacaoAtualParticipante(vencedor))) {
				ambiente.registrarEventoCombate(vencedor, "COMBATE_ABORDAGEM_CANCELADA",
						"Abordagem de " + vencedor + " cancelada: tripulação reduzida a zero; batalha naval continua");
				iniciarProximaRodadaCombate();
				return;
			}
			if (!Abordagem.podeIniciarCombateTripulacao(ambiente.localDestruido(vencedor, LocalImpacto.CASCO),
					ambiente.tripulacaoAtualParticipante(vencedor))) {
				iniciarProximaRodadaCombate();
				return;
			}
			estado.definirEtapaCombate(EtapaCombate.ABORDAGEM);
			return;
		}
		iniciarProximaRodadaCombate();
	}

	/**
	 * Passo de abordagem ao fim da rodada naval: consulta o anfitrião para
	 * oferecer a reação de cancelamento (ex.: Evitar abordagem) antes de iniciar
	 * o combate de tripulação. Sem reação (ou após recusa), inicia o combate de
	 * tripulação; com cancelamento, retoma o combate naval na próxima rodada.
	 */
	private Optional<PassoCombate> processarAbordagem() {
		Combate combate = estado.combateAtual();
		Combate.ResultadoRodadaNaval resultado = combate.ultimaRodada();
		String vencedor = resultado == null || resultado.disputa() == null ? null
				: resultado.disputa().vencedorId();
		if (resultado == null || !resultado.abordagem() || vencedor == null) {
			iniciarProximaRodadaCombate();
			return Optional.empty();
		}
		String alvo = combate.oponenteDe(vencedor);
		if (!estado.abordagemDecidida()) {
			estado.marcarAbordagemDecidida();
			boolean ganchos = estado.abordadorUsouGanchosNaRodada(vencedor);
			if (ganchos) {
				ambiente.registrarEventoCombate(vencedor, "COMBATE_ABORDAGEM_GANCHOS",
						"Abordagem de " + vencedor + " em " + alvo
								+ ": o abordador usou Ganchos, o que impede Evitar abordagem");
			}
			return Optional.of(new PassoCombate.PedidoDecisaoEvitarAbordagem(vencedor, alvo, ganchos));
		}
		if (estado.abordagemCancelada()) {
			iniciarProximaRodadaCombate();
			return Optional.empty();
		}
		if (!estado.canhoesGiratoriosAbordagemAplicados()) {
			estado.marcarCanhoesGiratoriosAbordagemAplicados();
			List<RecargaPendente> recargas = ambiente.aplicarCanhoesGiratoriosAbordagem(vencedor, alvo);
			if (!recargas.isEmpty()) {
				estado.recargasPendentes().addAll(recargas);
				estado.definirIndiceImpactoAtual(0);
				estado.definirAposFilaImpactos(EtapaCombate.ABORDAGEM);
				estado.definirEtapaCombate(EtapaCombate.IMPACTOS);
				return Optional.empty();
			}
		}
		if (alguemAfundouEmCombate()) {
			processarAfundamento();
			return Optional.empty();
		}
		ambiente.iniciarCombateTripulacaoPorAbordagem(vencedor, alvo);
		if (ambiente.tripulacaoCombatePendente()) {
			return Optional.of(new PassoCombate.AguardandoDecisaoExterna());
		}
		return Optional.empty();
	}

	private void processarAfundamento() {
		Combate combate = estado.combateAtual();
		String agressor = combate.agressorId();
		String defensor = combate.defensorId();
		boolean agressorAfundou = ambiente.localDestruido(agressor, LocalImpacto.CASCO);
		boolean defensorAfundou = ambiente.localDestruido(defensor, LocalImpacto.CASCO);
		if (agressorAfundou && defensorAfundou) {
			encerrarCombate(Combate.Desfecho.EMPATE, null, null,
					"Ambos os navios afundaram na mesma rodada");
		} else if (agressorAfundou) {
			encerrarCombate(Combate.Desfecho.VITORIA_NAVAL, defensor, agressor,
					"Navio do agressor afundou");
		} else {
			encerrarCombate(Combate.Desfecho.VITORIA_NAVAL, agressor, defensor,
					"Navio do defensor afundou");
		}
	}

	/**
	 * Enfileira impactos resolvidos antes da declaração da primeira rodada
	 * (ex.: Armas de longo alcance), rolando a localização de cada impacto. A
	 * máquina processa a fila e retoma a declaração normal da rodada.
	 *
	 * @param origemId  participante que causa os impactos
	 * @param alvoId    participante atingido
	 * @param quantidade quantidade de impactos (ignorada quando zero ou negativa)
	 */
	public void enfileirarImpactosAntecipados(String origemId, String alvoId, int quantidade) {
		if (quantidade <= 0) {
			return;
		}
		int ordem = estado.impactosPendentesCombate().size() + 1;
		int acertoId = ambiente.ehJogador(origemId) ? estado.novoAcertoId() : 0;
		for (int i = 0; i < quantidade; i++) {
			estado.impactosPendentesCombate().add(new ImpactoPendente(ordem, origemId, alvoId,
					LocalizacaoDano.rolar(ambiente.dado(), ordem), false, acertoId));
			ordem++;
		}
		estado.impactosPendentesCombate()
				.sort((a, b) -> Boolean.compare(a.rolagem.escolhaDoAlvo(), b.rolagem.escolhaDoAlvo()));
		if (ambiente.ehJogador(origemId)) {
			estado.recargasPendentes().add(new RecargaPendente(origemId, alvoId, quantidade));
		}
		estado.definirIndiceImpactoAtual(0);
		estado.definirAposFilaImpactos(EtapaCombate.DECLARACAO);
		estado.definirEtapaCombate(EtapaCombate.IMPACTOS);
	}

	/**
	 * Processa o próximo pedido de recarga rápida pendente. A pendência só é
	 * removida quando o anfitrião consome ({@link #consumirRecargaPendente()})
	 * ou conclui ({@link #concluirRecargaPendente(RecargaPendente, int)}).
	 */
	private Optional<PassoCombate> processarRecargaRapidaPendente() {
		if (estado.recargasPendentes().isEmpty()) {
			return Optional.empty();
		}
		return Optional.of(new PassoCombate.PedidoDecisaoRecargaRapida(estado.recargasPendentes().get(0)));
	}

	/** Retorna o pedido de recarga pendente atual, se houver. */
	public Optional<RecargaPendente> recargaPendenteAtual() {
		return estado.recargasPendentes().isEmpty() ? Optional.empty()
				: Optional.of(estado.recargasPendentes().get(0));
	}

	/** Consome a recarga pendente sem gerar impactos (recusa ou ausência de carta). */
	public void consumirRecargaPendente() {
		if (!estado.recargasPendentes().isEmpty()) {
			estado.recargasPendentes().remove(0);
		}
	}

	/**
	 * Conclui a recarga pendente atual: valida a pendência, enfileira um novo
	 * impacto por sucesso (com nova localização rolada) e não registra nova
	 * recarga para esses impactos (sem encadeamento).
	 *
	 * @return rolagens de localização dos impactos gerados, na ordem de criação
	 */
	public List<LocalizacaoDano.RolagemLocal> concluirRecargaPendente(RecargaPendente recarga, int sucessos) {
		if (estado.recargasPendentes().isEmpty()
				|| !estado.recargasPendentes().get(0).equals(recarga)) {
			throw new IllegalStateException("Recarga pendente divergente: " + recarga);
		}
		estado.recargasPendentes().remove(0);
		if (sucessos <= 0) {
			return List.of();
		}
		List<LocalizacaoDano.RolagemLocal> rolagens = new ArrayList<>();
		int ordem = estado.impactosPendentesCombate().stream().mapToInt(imp -> imp.ordem).max().orElse(0) + 1;
		for (int i = 0; i < sucessos; i++) {
			LocalizacaoDano.RolagemLocal rolagem = LocalizacaoDano.rolar(ambiente.dado(), ordem);
			rolagens.add(rolagem);
			ImpactoPendente imp = new ImpactoPendente(ordem, recarga.origemId(), recarga.alvoId(), rolagem);
			estado.impactosPendentesCombate().add(imp);
			ordem++;
		}
		estado.impactosPendentesCombate()
				.sort((a, b) -> Boolean.compare(a.rolagem.escolhaDoAlvo(), b.rolagem.escolhaDoAlvo()));
		estado.definirIndiceImpactoAtual(0);
		return List.copyOf(rolagens);
	}

	private void iniciarProximaRodadaCombate() {
		Combate combate = estado.combateAtual();
		combate.proximaRodada();
		estado.puasOportunidades().clear();
		estado.armasOportunidades().clear();
		estado.ganchosOportunidades().clear();
		estado.limparAjusteSucessosOportunidades();
		estado.limparGanchosDaRodada();
		estado.limparDecisaoAbordagem();
		estado.limparRecargasPendentes();
		estado.limparRepeticoesLocais();
		estado.impactosPendentesCombate().clear();
		estado.locaisDestruidosNaRodada().clear();
		estado.definirIndiceImpactoAtual(0);
		estado.definirAposFilaImpactos(null);
		estado.definirEtapaCombate(EtapaCombate.DECLARACAO);
		ambiente.registrarEventoCombate(combate.agressorId(), "COMBATE_NOVA_RODADA",
				"Combate naval entra na rodada " + combate.rodada());
	}

	private boolean alguemAfundouEmCombate() {
		Combate combate = estado.combateAtual();
		return ambiente.localDestruido(combate.agressorId(), LocalImpacto.CASCO)
				|| ambiente.localDestruido(combate.defensorId(), LocalImpacto.CASCO);
	}

	private Optional<PassoCombate> processarFilaImpactos() {
		while (estado.indiceImpactoAtual() < estado.impactosPendentesCombate().size()) {
			ImpactoPendente imp = estado.impactosPendentesCombate().get(estado.indiceImpactoAtual());
			Optional<PassoCombate> passo = abrirJanelaRepeticaoLocalImpactoEspecialista(imp);
			if (passo.isPresent()) {
				return passo;
			}
			if (imp.precisaEscolha()) {
				return Optional.of(new PassoCombate.PedidoDecisaoLocalImpacto(estado.indiceImpactoAtual(), imp));
			}
			passo = abrirJanelaMudarLocalImpacto(imp);
			if (passo.isPresent()) {
				return passo;
			}
			passo = abrirJanelaCascoReforcado(imp);
			if (passo.isPresent()) {
				return passo;
			}
			passo = abrirJanelaMitigacaoImpactoEspecialista(imp);
			if (passo.isPresent()) {
				return passo;
			}
			passo = abrirJanelaReacaoImpacto(imp);
			if (passo.isPresent()) {
				return passo;
			}
			aplicarImpacto(imp);
			estado.incrementarIndiceImpactoAtual();
		}
		return Optional.empty();
	}

	/**
	 * Oferece a reação ao impacto de canhão (ex.: Tiro frouxo) ao alvo jogador
	 * antes de aplicar o dano. O anfitrião filtra as cartas em mão elegíveis;
	 * quando não há reação possível, retoma a fila sem abrir decisão. Impactos de
	 * Puas não são dano de canhão: só abrem pedido quando alguma capacidade do
	 * alvo aceita reagir a Puas.
	 */
	private Optional<PassoCombate> abrirJanelaReacaoImpacto(ImpactoPendente imp) {
		if (imp.reacaoDecidida || imp.canceladoPorReacao || imp.canceladoPorEspecialista
				|| imp.refletidoAoAtacante || imp.absorvidoPorCasco || !ambiente.ehJogador(imp.alvoId)) {
			return Optional.empty();
		}
		LocalImpacto local = imp.localPretendido();
		if (local == null) {
			return Optional.empty();
		}
		if (imp.origemPuas && !ambiente.existeReacaoImpactoPuas(imp.alvoId, local)) {
			return Optional.empty();
		}
		imp.reacaoDecidida = true;
		return Optional.of(new PassoCombate.PedidoDecisaoReacaoImpacto(
				estado.indiceImpactoAtual(), imp, local));
	}

	/** Indica se o impacto pendente no índice informado foi gerado por Puas. */
	public boolean impactoEhDePuas(int indiceImpacto) {
		return estado.impactosPendentesCombate().get(indiceImpacto).origemPuas;
	}

	/**
	 * Oferece ao atacante com especialista de localização (ex.: Capitão atirador)
	 * repetir 1 dado de localização do acerto antes de aplicar o impacto. O uso
	 * é por acerto (disparo que causa impacto(s)): depois de usado, os demais
	 * impactos do mesmo disparo não recebem nova oferta. Impactos gerados pela
	 * Recarga rápida e por Canhões giratórios não possuem acerto elegível.
	 */
	private Optional<PassoCombate> abrirJanelaRepeticaoLocalImpactoEspecialista(ImpactoPendente imp) {
		if (imp.repeticaoLocalDecidida || imp.acertoId <= 0 || imp.redirecionadoPorArma
				|| !ambiente.ehJogador(imp.origemId)) {
			return Optional.empty();
		}
		if (estado.repeticaoLocalUsada(imp.acertoId)
				|| !ambiente.podeRepetirLocalImpactoEspecialista(imp.origemId, imp.origemPuas)) {
			return Optional.empty();
		}
		imp.repeticaoLocalDecidida = true;
		return Optional.of(new PassoCombate.PedidoDecisaoRepeticaoLocalImpactoEspecialista(
				estado.indiceImpactoAtual(), imp));
	}

	/** Indica se o impacto no índice informado ainda pode ter a localização repetida. */
	public boolean podeRepetirLocalizacaoImpacto(int indiceImpacto) {
		if (indiceImpacto < 0 || indiceImpacto >= estado.impactosPendentesCombate().size()) {
			return false;
		}
		ImpactoPendente imp = estado.impactosPendentesCombate().get(indiceImpacto);
		return imp.acertoId > 0 && imp.rolagemSubstituida == null
				&& !estado.repeticaoLocalUsada(imp.acertoId);
	}

	/**
	 * Repete o dado de localização do impacto no índice informado, substituindo a
	 * localização sorteada e consumindo a repetição do acerto.
	 *
	 * @param indiceImpacto índice do impacto na fila
	 * @return a nova rolagem de localização
	 */
	public LocalizacaoDano.RolagemLocal repetirLocalizacaoImpacto(int indiceImpacto) {
		if (!podeRepetirLocalizacaoImpacto(indiceImpacto)) {
			throw new IllegalStateException(
					"Repetição de localização indisponível para o impacto " + indiceImpacto);
		}
		ImpactoPendente imp = estado.impactosPendentesCombate().get(indiceImpacto);
		LocalizacaoDano.RolagemLocal nova = LocalizacaoDano.rolar(ambiente.dado(), imp.rolagem.ordem());
		imp.rolagemSubstituida = nova;
		imp.localEscolhido = null;
		imp.repeticaoLocalDecidida = true;
		estado.marcarRepeticaoLocalUsada(imp.acertoId);
		return nova;
	}

	/**
	 * Oferece o cancelamento do impacto ao especialista do alvo quando o local é
	 * aceito pela capacidade (ex.: Mestre atirador em {@code CANHOES}) e o uso
	 * ainda está disponível na batalha. Não reabre para o mesmo impacto nem após
	 * o impacto já ter sido absorvido ou cancelado.
	 */
	private Optional<PassoCombate> abrirJanelaMitigacaoImpactoEspecialista(ImpactoPendente imp) {
		if (imp.especialistaDecidido || imp.canceladoPorEspecialista || imp.canceladoPorReacao
				|| imp.refletidoAoAtacante || imp.absorvidoPorCasco || !ambiente.ehJogador(imp.alvoId)) {
			return Optional.empty();
		}
		LocalImpacto local = imp.localPretendido();
		if (local == null || !ambiente.podeMitigarImpactoEspecialista(imp.alvoId, local)) {
			return Optional.empty();
		}
		imp.especialistaDecidido = true;
		return Optional.of(new PassoCombate.PedidoDecisaoMitigacaoImpactoEspecialista(
				estado.indiceImpactoAtual(), imp, local));
	}

	/**
	 * Marca o impacto como cancelado pelo especialista do alvo e registra o uso
	 * único da batalha para o jogador.
	 */
	public ImpactoPendente cancelarImpactoPorEspecialista(int indiceImpacto, String rotuloEspecialista) {
		ImpactoPendente imp = estado.impactosPendentesCombate().get(indiceImpacto);
		imp.especialistaDecidido = true;
		imp.canceladoPorEspecialista = true;
		imp.especialistaRotulo = rotuloEspecialista;
		estado.especialistasImpactoUsados().add(imp.alvoId);
		return imp;
	}

	/**
	 * Marca o impacto como cancelado pela reação do alvo e, quando o tipo de
	 * reação reflete o disparo, redireciona o dano ao atacante (mesmo local).
	 * A decisão de reação já foi tomada ({@code reacaoDecidida}).
	 */
	public ImpactoPendente reagirImpacto(int indiceImpacto, boolean refletirAoAtacante) {
		ImpactoPendente imp = estado.impactosPendentesCombate().get(indiceImpacto);
		imp.reacaoDecidida = true;
		imp.canceladoPorReacao = true;
		imp.refletidoAoAtacante = refletirAoAtacante;
		return imp;
	}

	public void escolherLocalImpacto(int indiceImpacto, LocalImpacto local) {
		estado.impactosPendentesCombate().get(indiceImpacto).localEscolhido = local;
	}

	public ImpactoPendente absorverImpactoPorCasco(int indiceImpacto) {
		ImpactoPendente imp = estado.impactosPendentesCombate().get(indiceImpacto);
		imp.absorvidoPorCasco = true;
		return imp;
	}

	public ImpactoPendente alterarLocalPorHabilidade(int indiceImpacto, LocalImpacto novo) {
		ImpactoPendente imp = estado.impactosPendentesCombate().get(indiceImpacto);
		imp.localAlteradoPorHabilidade = true;
		imp.localHabilidade = novo;
		return imp;
	}

	/**
	 * Casco reforçado: após a localização do impacto ser determinada, o alvo
	 * pode absorvê-lo uma vez; a modificação fica inativa até a reativação no
	 * porto por 3 ouros. Sem os parâmetros de regra no catálogo, não é ofertado.
	 */
	private Optional<PassoCombate> abrirJanelaCascoReforcado(ImpactoPendente imp) {
		if (imp.cascoDecidido || !ambiente.cascoReforcadoAtivo(imp.alvoId)) {
			return Optional.empty();
		}
		LocalImpacto local = imp.localPretendido();
		if (local == null) {
			return Optional.empty();
		}
		imp.cascoDecidido = true;
		return Optional.of(new PassoCombate.PedidoDecisaoCascoReforcado(estado.indiceImpactoAtual(), imp, local));
	}

	/**
	 * Habilidade CAP-06: uma vez por batalha, o capitão pode mudar o local de um
	 * impacto recebido (não se aplica a ataques mercantes, fora do combate).
	 */
	private Optional<PassoCombate> abrirJanelaMudarLocalImpacto(ImpactoPendente imp) {
		if (imp.habilidadeDecidida || imp.rolagemEfetiva().escolhaDoAlvo() || imp.redirecionadoPorArma) {
			return Optional.empty();
		}
		if (!ambiente.ehJogador(imp.alvoId)) {
			return Optional.empty();
		}
		Optional<HabilidadeCapitao> habilidadeOpt = ambiente.habilidadeMudarLocalImpacto(imp.alvoId);
		if (habilidadeOpt.isEmpty() || !habilidadeDisponivel(imp.alvoId, habilidadeOpt.get())) {
			return Optional.empty();
		}
		LocalImpacto atual = imp.localPretendido();
		if (atual == null) {
			return Optional.empty();
		}
		HabilidadeCapitao habilidade = habilidadeOpt.get();
		imp.habilidadeDecidida = true;
		List<String> opcoes = new ArrayList<>();
		opcoes.add(OPCAO_NAO_USAR);
		for (LocalImpacto local : LocalizacaoDano.locaisDeEscolha()) {
			if (local != atual) {
				opcoes.add(local.name());
			}
		}
		return Optional.of(new PassoCombate.PedidoDecisaoHabilidadeMudarLocal(estado.indiceImpactoAtual(), imp,
				habilidade, atual, opcoes));
	}

	private void aplicarImpacto(ImpactoPendente imp) {
		LocalImpacto local = imp.localPretendido();
		if (local == null) {
			return;
		}
		boolean refletido = imp.refletidoAoAtacante;
		if (imp.canceladoPorEspecialista && !refletido) {
			ambiente.registrarImpactoResolvido(imp, null, false, true, false);
			String porEspecialista = imp.especialistaRotulo == null || imp.especialistaRotulo.isBlank()
					? "especialista" : imp.especialistaRotulo;
			ambiente.registrarEventoCombate(imp.alvoId, "COMBATE_IMPACTO",
					"Impacto de " + imp.origemId + " em " + imp.alvoId + " em " + local.name()
							+ " cancelado por " + porEspecialista);
			return;
		}
		if (imp.canceladoPorReacao && !refletido) {
			ambiente.registrarImpactoResolvido(imp, null, false, true, false);
			ambiente.registrarEventoCombate(imp.alvoId, "COMBATE_IMPACTO",
					"Impacto de " + imp.origemId + " em " + imp.alvoId + " cancelado por reação");
			return;
		}
		String portador = refletido ? imp.origemId : imp.alvoId;
		String ator = refletido ? imp.alvoId : imp.origemId;
		boolean destruidoAntes = ambiente.localDestruido(portador, local);
		LocalImpacto destino = local;
		boolean redirecionadoCasco = false;
		boolean anulado = false;
		if (local != LocalImpacto.CASCO && destruidoAntes) {
			boolean impedirTransferencia = !refletido && imp.redirecionadoPorArma
					&& estado.locaisDestruidosNaRodada().contains(chaveLocal(portador, local));
			LocalImpacto efetivo = LocalizacaoDano.destinoEfetivo(local, true, impedirTransferencia);
			if (efetivo == null) {
				anulado = true;
			} else {
				destino = efetivo;
				redirecionadoCasco = efetivo != local;
			}
		}
		boolean absorvido = !refletido && imp.absorvidoPorCasco;
		int cargasDescartadas = 0;
		if (!anulado && !absorvido) {
			cargasDescartadas = ambiente.aplicarDano(portador, destino);
			if (ambiente.localDestruido(portador, destino)) {
				estado.locaisDestruidosNaRodada().add(chaveLocal(portador, destino));
			}
		}
		ambiente.registrarImpactoResolvido(imp, anulado ? null : destino, redirecionadoCasco, anulado, absorvido);
		StringBuilder detalhe = new StringBuilder("Impacto de ").append(imp.origemId).append(" em ")
				.append(imp.alvoId).append(refletido ? " refletido ao atacante: " : ": ");
		if (anulado) {
			detalhe.append("anulado por exceção de arma especial em ").append(local.name());
		} else if (absorvido) {
			detalhe.append(destino.name()).append(" (absorvido pelo casco reforçado)");
		} else {
			detalhe.append(destino.name());
			if (redirecionadoCasco) {
				detalhe.append(" (redirecionado ao casco)");
			}
			if (cargasDescartadas > 0) {
				detalhe.append("; cargas descartadas: ").append(cargasDescartadas);
			}
		}
		ambiente.registrarEventoCombate(ator, "COMBATE_IMPACTO", detalhe.toString());
	}

	private static String chaveLocal(String participanteId, LocalImpacto local) {
		return participanteId + ":" + local.name();
	}
}
