package com.dsg.nexusmod.mermar.dominio.combate;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.Combate;
import com.dsg.nexusmod.mermar.dominio.Partida.ImpactoCombate;

/**
 * Holder mutável do estado de execução do combate naval extraído de
 * {@code Partida}. Não é agregado transacional: é de uso interno de
 * {@code Partida}, sempre sob o lock do agregado, e manipulado pelas
 * transições de {@link MaquinaCombateNaval}.
 */
public final class EstadoCombateNaval {

	private Combate combateAtual;
	private EtapaCombate etapaCombate;
	private EtapaCombate aposFilaImpactos;
	private int indiceImpactoAtual;
	private final List<ImpactoPendente> impactosPendentesCombate = new ArrayList<>();
	private final List<ImpactoCombate> impactosCombateAtual = new ArrayList<>();
	private final Set<String> locaisDestruidosNaRodada = new LinkedHashSet<>();
	private final Set<String> puasUsadasNoCombate = new LinkedHashSet<>();
	private final Set<String> ganchosUsadosNoCombate = new LinkedHashSet<>();
	private final Set<String> ganchosUsadosNaRodada = new LinkedHashSet<>();
	private final Map<String, Integer> usosHabilidadesNoCombate = new LinkedHashMap<>();
	private final Set<String> especialistasNavegacaoUsados = new LinkedHashSet<>();
	private final Set<String> especialistasImpactoUsados = new LinkedHashSet<>();
	private final Set<Integer> acertosComRepeticaoLocalUsada = new LinkedHashSet<>();
	private int proximoAcertoId = 1;
	private final Set<String> habilidadesDecididasNaRodada = new LinkedHashSet<>();
	private int impactosRodadaAgressor;
	private int impactosRodadaDefensor;
	private final List<PuaOportunidade> puasOportunidades = new ArrayList<>();
	private final List<ArmaOportunidadeCombate> armasOportunidades = new ArrayList<>();
	private final List<String> ganchosOportunidades = new ArrayList<>();
	private final List<String> gloriaNavegacaoOportunidades = new ArrayList<>();
	private final List<String> ajusteSucessosOportunidades = new ArrayList<>();
	private final Map<String, ProtecaoInicioCombate> protecoesInicioCombate = new LinkedHashMap<>();
	private final Set<String> inicioCombateDecididos = new LinkedHashSet<>();
	private final Map<String, String> escoltas = new LinkedHashMap<>();
	private final Set<String> escoltasDecididas = new LinkedHashSet<>();
	private final Map<String, String> naviosMissao = new LinkedHashMap<>();
	private final Set<String> naviosMissaoDecididos = new LinkedHashSet<>();
	private final List<RecargaPendente> recargasPendentes = new ArrayList<>();
	private boolean posCombateProcessado;
	private boolean abordagemDecidida;
	private boolean abordagemCancelada;
	private boolean canhoesGiratoriosAbordagemAplicados;

	/** Proteção de início de combate concedida a um jogador (carta, ação e bloqueio). */
	public record ProtecaoInicioCombate(String jogadorId, String nomeCarta, String acao,
			boolean bloqueiaArmasLongoAlcance) {
	}

	public Map<String, ProtecaoInicioCombate> protecoesInicioCombate() {
		return java.util.Collections.unmodifiableMap(new LinkedHashMap<>(protecoesInicioCombate));
	}

	public java.util.Optional<ProtecaoInicioCombate> protecaoInicioCombateDe(String jogadorId) {
		return java.util.Optional.ofNullable(protecoesInicioCombate.get(jogadorId));
	}

	public void registrarProtecaoInicioCombate(String jogadorId, String nomeCarta, String acao,
			boolean bloqueiaArmasLongoAlcance) {
		protecoesInicioCombate.put(jogadorId,
				new ProtecaoInicioCombate(jogadorId, nomeCarta, acao, bloqueiaArmasLongoAlcance));
	}

	public boolean inicioCombateDecidido(String jogadorId) {
		return inicioCombateDecididos.contains(jogadorId);
	}

	public void marcarInicioCombateDecidido(String jogadorId) {
		inicioCombateDecididos.add(jogadorId);
	}

	public void limparProtecoesInicioCombate() {
		protecoesInicioCombate.clear();
		inicioCombateDecididos.clear();
	}

	/** Navios navais de escolta registrados no combate (jogador → npcId). */
	public Map<String, String> escoltas() {
		return java.util.Collections.unmodifiableMap(new LinkedHashMap<>(escoltas));
	}

	/** NPC naval que luta no lugar do jogador, se houver. */
	public java.util.Optional<String> escoltaDe(String jogadorId) {
		return java.util.Optional.ofNullable(jogadorId == null ? null : escoltas.get(jogadorId));
	}

	/** Registra o navio naval que substitui o jogador no combate. */
	public void registrarEscolta(String jogadorId, String npcId) {
		escoltas.put(jogadorId, npcId);
	}

	/** Limpa os navios de escolta e as decisões de escolta tomadas no combate. */
	public void limparEscoltas() {
		escoltas.clear();
		escoltasDecididas.clear();
	}

	public boolean escoltaDecidida(String jogadorId) {
		return escoltasDecididas.contains(jogadorId);
	}

	public void marcarEscoltaDecidida(String jogadorId) {
		escoltasDecididas.add(jogadorId);
	}

	/** Navios alternativos de missão registrados no combate (jogador → npcId). */
	public Map<String, String> naviosMissao() {
		return java.util.Collections.unmodifiableMap(new LinkedHashMap<>(naviosMissao));
	}

	/** NPC de missão que luta no lugar do jogador, se houver (ex.: Alerta Pirata). */
	public java.util.Optional<String> navioMissaoDe(String jogadorId) {
		return java.util.Optional.ofNullable(jogadorId == null ? null : naviosMissao.get(jogadorId));
	}

	/** Registra o NPC de missão que substitui o jogador no combate. */
	public void registrarNavioMissao(String jogadorId, String npcId) {
		naviosMissao.put(jogadorId, npcId);
	}

	/** Remove o NPC de missão derrotado que substituía o jogador. */
	public void removerNavioMissao(String jogadorId) {
		if (jogadorId != null) {
			naviosMissao.remove(jogadorId);
		}
	}

	/** Limpa os navios alternativos de missão e as decisões de missão tomadas no combate. */
	public void limparNaviosMissao() {
		naviosMissao.clear();
		naviosMissaoDecididos.clear();
	}

	public boolean navioMissaoDecidido(String jogadorId) {
		return naviosMissaoDecididos.contains(jogadorId);
	}

	public void marcarNavioMissaoDecidido(String jogadorId) {
		naviosMissaoDecididos.add(jogadorId);
	}

	public Combate combateAtual() {
		return combateAtual;
	}

	public void definirCombateAtual(Combate combateAtual) {
		this.combateAtual = combateAtual;
	}

	public EtapaCombate etapaCombate() {
		return etapaCombate;
	}

	public void definirEtapaCombate(EtapaCombate etapaCombate) {
		this.etapaCombate = etapaCombate;
	}

	public EtapaCombate aposFilaImpactos() {
		return aposFilaImpactos;
	}

	public void definirAposFilaImpactos(EtapaCombate aposFilaImpactos) {
		this.aposFilaImpactos = aposFilaImpactos;
	}

	public int indiceImpactoAtual() {
		return indiceImpactoAtual;
	}

	public void definirIndiceImpactoAtual(int indiceImpactoAtual) {
		this.indiceImpactoAtual = indiceImpactoAtual;
	}

	public void incrementarIndiceImpactoAtual() {
		indiceImpactoAtual++;
	}

	public List<ImpactoPendente> impactosPendentesCombate() {
		return impactosPendentesCombate;
	}

	public List<ImpactoCombate> impactosCombateAtual() {
		return impactosCombateAtual;
	}

	public Set<String> locaisDestruidosNaRodada() {
		return locaisDestruidosNaRodada;
	}

	public Set<String> puasUsadasNoCombate() {
		return puasUsadasNoCombate;
	}

	public Set<String> ganchosUsadosNoCombate() {
		return ganchosUsadosNoCombate;
	}

	/** Ganchos usados pelos participantes na rodada naval corrente. */
	public Set<String> ganchosUsadosNaRodada() {
		return ganchosUsadosNaRodada;
	}

	/**
	 * Indica se o participante usou Ganchos na rodada corrente (a mesma que
	 * resultou na tentativa de abordagem).
	 *
	 * @param participanteId participante do combate
	 * @return {@code true} quando há uso de Ganchos registrado para ele na rodada
	 */
	public boolean abordadorUsouGanchosNaRodada(String participanteId) {
		String prefixo = participanteId + ":";
		return ganchosUsadosNaRodada.stream().anyMatch(chave -> chave.startsWith(prefixo));
	}

	public void limparGanchosDaRodada() {
		ganchosUsadosNaRodada.clear();
	}

	public boolean abordagemDecidida() {
		return abordagemDecidida;
	}

	public void marcarAbordagemDecidida() {
		abordagemDecidida = true;
	}

	public boolean abordagemCancelada() {
		return abordagemCancelada;
	}

	public void marcarAbordagemCancelada() {
		abordagemCancelada = true;
	}

	public void limparDecisaoAbordagem() {
		abordagemDecidida = false;
		abordagemCancelada = false;
		canhoesGiratoriosAbordagemAplicados = false;
	}

	public boolean canhoesGiratoriosAbordagemAplicados() {
		return canhoesGiratoriosAbordagemAplicados;
	}

	public void marcarCanhoesGiratoriosAbordagemAplicados() {
		canhoesGiratoriosAbordagemAplicados = true;
	}

	/** Impactos de canhão recém-causados aguardando a oferta de recarga rápida. */
	public List<RecargaPendente> recargasPendentes() {
		return recargasPendentes;
	}

	public void limparRecargasPendentes() {
		recargasPendentes.clear();
	}

	public Map<String, Integer> usosHabilidadesNoCombate() {
		return usosHabilidadesNoCombate;
	}

	public Set<String> habilidadesDecididasNaRodada() {
		return habilidadesDecididasNaRodada;
	}

	/** Jogadores que já usaram o especialista de rerrolagem de Navegação nesta batalha. */
	public Set<String> especialistasNavegacaoUsados() {
		return especialistasNavegacaoUsados;
	}

	/** Jogadores que já usaram o especialista de cancelamento de impacto nesta batalha. */
	public Set<String> especialistasImpactoUsados() {
		return especialistasImpactoUsados;
	}

	public void limparEspecialistasImpactoUsados() {
		especialistasImpactoUsados.clear();
	}

	/** Gera o identificador de um novo acerto/disparo elegível à repetição de localização. */
	public int novoAcertoId() {
		return proximoAcertoId++;
	}

	/** Indica se a repetição de localização do acerto já foi usada. */
	public boolean repeticaoLocalUsada(int acertoId) {
		return acertoId > 0 && acertosComRepeticaoLocalUsada.contains(acertoId);
	}

	/** Marca o uso da repetição de localização para o acerto informado. */
	public void marcarRepeticaoLocalUsada(int acertoId) {
		if (acertoId > 0) {
			acertosComRepeticaoLocalUsada.add(acertoId);
		}
	}

	/** Limpa os usos de repetição de localização (a cada rodada/combate). */
	public void limparRepeticoesLocais() {
		acertosComRepeticaoLocalUsada.clear();
	}

	/** Reinicia os identificadores e usos de repetição de localização no início do combate. */
	public void reiniciarAcertosLocais() {
		acertosComRepeticaoLocalUsada.clear();
		proximoAcertoId = 1;
	}

	public int impactosRodadaAgressor() {
		return impactosRodadaAgressor;
	}

	public void definirImpactosRodadaAgressor(int impactosRodadaAgressor) {
		this.impactosRodadaAgressor = impactosRodadaAgressor;
	}

	public int impactosRodadaDefensor() {
		return impactosRodadaDefensor;
	}

	public void definirImpactosRodadaDefensor(int impactosRodadaDefensor) {
		this.impactosRodadaDefensor = impactosRodadaDefensor;
	}

	public List<PuaOportunidade> puasOportunidades() {
		return puasOportunidades;
	}

	public List<ArmaOportunidadeCombate> armasOportunidades() {
		return armasOportunidades;
	}

	public List<String> ganchosOportunidades() {
		return ganchosOportunidades;
	}

	public List<String> gloriaNavegacaoOportunidades() {
		return gloriaNavegacaoOportunidades;
	}

	/** Jogadores que ainda podem ajustar sucessos após a disputa de Navegação. */
	public List<String> ajusteSucessosOportunidades() {
		return ajusteSucessosOportunidades;
	}

	public void limparAjusteSucessosOportunidades() {
		ajusteSucessosOportunidades.clear();
	}

	public boolean posCombateProcessado() {
		return posCombateProcessado;
	}

	public void definirPosCombateProcessado(boolean posCombateProcessado) {
		this.posCombateProcessado = posCombateProcessado;
	}
}
