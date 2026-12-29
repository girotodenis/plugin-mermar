package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Estratégia de efeito da família MISSAO.
 *
 * <p>Cada implementação representa o comportamento específico de um código de
 * missão (ex.: Carta Corsária, Postos Comerciais Holandeses) e responde por
 * ganchos opcionais do ciclo de vida da missão: validação e recompensa de
 * reivindicação, progresso em porto, conclusão no porto ou fora dele, prazo e
 * interações com o ataque mercante e o combate de tripulação. Todas as
 * implementações são sem estado e acessam o jogo apenas por
 * {@link ContextoEfeitoMissao}.</p>
 *
 * <p>Os métodos são {@code default} com comportamento neutro (não alteram nada,
 * retornam {@code Optional.empty()}/{@code false}/valores padrão), de modo que
 * uma missão sem peculiaridades não precise sobrescrever nenhum gancho. Para
 * rejeitar uma ação, a estratégia lança a exceção devolvida por
 * {@link ContextoEfeitoMissao#rejeitar(String, long, String, String)}.</p>
 */
public interface EfeitoMissao extends RegistroEfeitos.EstrategiaEfeito {

	/**
	 * Resultado de um passo de progresso de missão em um porto (ex.: estabelecer
	 * um posto).
	 *
	 * @param teste teste de perícia executado para o progresso
	 * @param ouroRecebido ouro concedido neste passo
	 * @param postosEstabelecidos quantidade de postos já estabelecidos
	 * @param postosNecessarios quantidade de postos exigida para concluir
	 */
	record ResultadoProgresso(TestePericia teste, int ouroRecebido, int postosEstabelecidos,
			int postosNecessarios) {
	}

	/**
	 * Recompensa personalizada devolvida na conclusão da missão.
	 *
	 * @param ouro valor da recompensa em ouro
	 * @param nacao nação beneficiada, ou {@code null} quando a recompensa base já
	 * cobre a conclusão
	 */
	record RecompensaConclusao(int ouro, Nacao nacao) {
	}

	/**
	 * Teste de perícia que compõe a sequência de testes de conclusão da missão.
	 *
	 * @param pericia perícia a testar
	 * @param chaveJson chave usada para gravar o resultado do teste no JSON da
	 * conclusão
	 */
	record TesteSequenciaConclusao(Pericia pericia, String chaveJson) {
	}

	/**
	 * Ajuste de preço/ganho na venda de carga relacionada à missão.
	 *
	 * @param substituiPreco {@code true} quando o valor substitui o preço da
	 * venda; {@code false} quando é um bônus somado
	 * @param valor valor em ouro do ajuste
	 */
	record AjusteVenda(boolean substituiPreco, int valor) {
	}

	/**
	 * Oferta tipada de decisão após venda elegível que pode concluir a missão
	 * (ex.: Contratador de navio): o jogador escolhe concluir agora ou seguir
	 * vendendo.
	 *
	 * @param descricao texto exibível da decisão
	 * @param opcoes opções exibíveis em ordem
	 * @param opcaoConcluir opção que conclui a missão
	 */
	record OfertaConclusaoVenda(String descricao, List<String> opcoes, String opcaoConcluir) {

		public OfertaConclusaoVenda {
			descricao = Objects.requireNonNullElse(descricao, "").trim();
			opcoes = opcoes == null ? List.of() : List.copyOf(opcoes);
			opcaoConcluir = Objects.requireNonNullElse(opcaoConcluir, "").trim();
		}
	}

	/**
	 * Resultado do bônus obtido pela derrota de um mercador francês.
	 *
	 * @param bonus ouro concedido pelo evento
	 * @param eventos quantidade de eventos contabilizados até o momento
	 * @param concluir indica se a missão deve ser concluída
	 */
	record ResultadoBonusEvento(int bonus, int eventos, boolean concluir) {
	}

	/**
	 * Benefício de compra de modificação concedido por uma missão ativa.
	 *
	 * @param custo custo da modificação com o benefício aplicado
	 * @param rotulo código/identificador do benefício exibido ao jogador
	 */
	record BeneficioCompraModificacao(int custo, String rotulo) {
	}

	/**
	 * Verifica se a missão ativa do jogador concede benefício na compra de
	 * modificações (ex.: custo reduzido).
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador que está comprando a modificação
	 * @return benefício aplicável, ou vazio se a missão não interfere na compra
	 */
	default Optional<BeneficioCompraModificacao> beneficioCompraModificacao(ContextoEfeitoMissao contexto,
			String jogadorId) {
		return Optional.empty();
	}

	/**
	 * Valida a conclusão da missão antes de aplicar recompensas; a implementação
	 * padrão não faz nada.
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador concluindo a missão
	 * @param missao missão em conclusão
	 */
	default void validarConclusao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
	}

	/**
	 * Aplica o efeito de conclusão da missão; a implementação padrão considera a
	 * conclusão aplicada e sem bloqueio de placeholder.
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador concluindo a missão
	 * @param missao missão em conclusão
	 * @return resultado da aplicação
	 */
	default ResultadoEfeito concluir(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
		return new ResultadoEfeito(true, false, "");
	}

	/**
	 * Gancho chamado após a missão ser reivindicada com sucesso pelo jogador
	 * (ex.: Caçado agenda o NPC pirata dedicado para o início do próximo turno).
	 *
	 * @param contexto  contexto de efeitos da partida
	 * @param jogadorId jogador que reivindicou a missão
	 * @param missao    missão reivindicada
	 */
	default void aoReivindicar(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
	}

	/**
	 * Gancho chamado no início de cada turno do jogador dono da missão ativa
	 * (ex.: Caçado coloca o NPC pirata dedicado na zona marítima atual).
	 *
	 * @param contexto  contexto de efeitos da partida
	 * @param jogadorId jogador dono da missão
	 * @param missao    missão ativa
	 */
	default void aoIniciarTurno(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
	}

	/**
	 * Gancho chamado quando a missão deixa de estar ativa (conclusão, falha,
	 * descarte ou morte do capitão), para limpar o estado temporário do efeito.
	 *
	 * @param contexto  contexto de efeitos da partida
	 * @param jogadorId jogador dono da missão
	 * @param missao    missão encerrada
	 * @param concluida {@code true} quando encerrada por conclusão; {@code false}
	 *                  em falha, descarte ou morte do capitão
	 */
	default void aoEncerrarMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			boolean concluida) {
	}

	/**
	 * Acrescenta campos específicos da missão ao resultado da reivindicação
	 * (ex.: texto do efeito ativo exibido no relatório).
	 *
	 * @param contexto  contexto de efeitos da partida
	 * @param jogadorId jogador que reivindicou
	 * @param missao    missão reivindicada
	 * @param builder   builder do objeto JSON do resultado
	 */
	default void camposReivindicacaoMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			ObjetoJson.Builder builder) {
	}

	/**
	 * Valida uma reivindicação (aceite) de missão, podendo rejeitá-la lançando a
	 * exceção de {@link ContextoEfeitoMissao#rejeitar(String, long, String, String)}.
	 * A implementação padrão não faz nada.
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador reivindicando a missão
	 * @param sequencia número de sequência do comando para validação otimista
	 * @param missaoId identificador da missão reivindicada
	 * @param missao missão reivindicada
	 */
	default void validarReivindicacao(ContextoEfeitoMissao contexto, String jogadorId, long sequencia,
			String missaoId, Missao missao) {
	}

	/**
	 * Cobra o seguro de reivindicação da missão, se houver.
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador reivindicando a missão
	 * @param missao missão reivindicada
	 * @return valor em ouro debitado (0 quando não há seguro)
	 */
	default int pagarSeguroReivindicacao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
		return 0;
	}

	/**
	 * Indica o motivo pelo qual a carga informada não pode ser vendida enquanto
	 * a missão estiver ativa (ex.: joias de Carga preciosa). Devolve texto vazio
	 * quando a venda é permitida.
	 *
	 * @param contexto  contexto de efeitos da partida
	 * @param jogadorId jogador tentando vender
	 * @param missao    missão ativa do jogador
	 * @param cargaId   id da carga selecionada para venda
	 * @return mensagem de bloqueio, ou texto vazio quando a venda é permitida
	 */
	default String motivoCargaNaoVendavel(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			String cargaId) {
		return "";
	}

	/**
	 * Gancho chamado quando uma carga sai do porão do jogador por perda ou
	 * descarte enquanto a missão está ativa (ex.: joias perdidas como carga
	 * comum fracassam a missão).
	 *
	 * @param contexto  contexto de efeitos da partida
	 * @param jogadorId jogador dono da carga perdida
	 * @param missao    missão ativa do jogador
	 * @param cargaId   id da carga perdida
	 */
	default void aoPerderCarga(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			String cargaId) {
	}

	/**
	 * Executa o passo de progresso da missão em um porto.
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador executando o progresso
	 * @param sequencia número de sequência do comando para validação otimista
	 * @param missao missão em andamento
	 * @param portoId porto onde o progresso ocorre
	 * @return resultado do progresso, ou vazio se a missão não tem progresso neste
	 * porto
	 */
	default Optional<ResultadoProgresso> progresso(ContextoEfeitoMissao contexto, String jogadorId,
			long sequencia, Missao missao, String portoId) {
		return Optional.empty();
	}

	/**
	 * Decide se um teste de rastreio de pirata conclui a missão.
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador que rastreou
	 * @param missao missão em andamento
	 * @param sucesso indica se o teste de rastreio teve sucesso
	 * @param alvoJogador indica se o alvo rastreado é um jogador
	 * @param alvoId identificador do alvo rastreado
	 * @return {@code true} se o resultado do rastreio conclui a missão
	 */
	default boolean concluiRastreioPirata(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			boolean sucesso, boolean alvoJogador, String alvoId) {
		return false;
	}

	/**
	 * Desfecho do efeito adicional executado quando um rastreio bem-sucedido
	 * contra jogador pirata conclui a missão.
	 *
	 * @param detalhe texto do desfecho para o resultado do rastreio
	 * @param jogadorEncontradoId jogador pirata que enfrenta o NPC, ou vazio
	 *                            quando não há confronto
	 * @param npcId NPC movido para a zona do pirata, ou vazio quando não há
	 *              confronto
	 */
	record DesfechoRastreioPirata(String detalhe, String jogadorEncontradoId, String npcId) {

		/** Indica que um NPC foi movido para a zona do pirata para o confronto. */
		public boolean confronto() {
			return npcId != null && !npcId.isBlank() && jogadorEncontradoId != null
					&& !jogadorEncontradoId.isBlank();
		}
	}

	/**
	 * Gancho chamado quando um rastreio bem-sucedido contra jogador pirata
	 * conclui a missão, para aplicar o efeito adicional descrito na carta (ex.:
	 * Siga o caminho move o primeiro navio naval espanhol ativo para a zona do
	 * pirata e o coloca no confronto pelo encontro NPC). A implementação padrão
	 * não faz nada.
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador que rastreou e concluiu a missão
	 * @param missao missão concluída
	 * @param alvoPirataId jogador pirata encontrado
	 * @param builder builder do resultado do rastreio para campos adicionais
	 * @return desfecho do efeito adicional, ou vazio quando a missão não tem
	 *         efeito adicional
	 */
	default Optional<DesfechoRastreioPirata> aoConcluirRastreioPirata(ContextoEfeitoMissao contexto,
			String jogadorId, Missao missao, String alvoPirataId, ObjetoJson.Builder builder) {
		return Optional.empty();
	}

	/**
	 * Permite concluir a missão por rastreio mesmo sem estar na zona de conclusão
	 * definida.
	 *
	 * @return {@code true} quando o rastreio dispensa a zona de conclusão
	 */
	default boolean permiteRastreioSemZonaConclusao() {
		return false;
	}

	/**
	 * Indica se a recompensa da ação de ataque mercante deve ser suspensa enquanto
	 * esta missão está ativa.
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador com a missão ativa
	 * @param missao missão em andamento
	 * @return {@code true} para suspender a recompensa automática do ataque
	 */
	default boolean suspendeRecompensaAcaoAtaqueMercante(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao) {
		return false;
	}

	/**
	 * Indica se a glória da saqueação no ataque mercante deve ser suspensa
	 * enquanto esta missão está ativa.
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador com a missão ativa
	 * @param missao missão em andamento
	 * @return {@code true} para suspender a glória do saque no ataque
	 */
	default boolean suspendeGloriaSaqueAtaqueMercante(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao) {
		return false;
	}

	/**
	 * Calcula o bônus de ouro aplicável quando o jogador ataca um mercador de
	 * determinada nacionalidade durante a missão.
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador atacando
	 * @param missao missão em andamento
	 * @param nacionalidade nacionalidade do mercador atacado
	 * @return bônus em ouro (0 quando não se aplica)
	 */
	default int bonusAtaqueMercante(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			Nacao nacionalidade) {
		return 0;
	}

	/**
	 * Indica se o ataque a um mercador da nacionalidade informada conta como
	 * evento de progresso da missão.
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador atacando
	 * @param missao missão em andamento
	 * @param nacionalidade nacionalidade do mercador atacado
	 * @return {@code true} se o ataque conta evento para a missão
	 */
	default boolean contaEventoAtaqueMercante(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			Nacao nacionalidade) {
		return false;
	}

	/**
	 * Ajusta o preço ou o ganho na venda de uma carga ligada à missão.
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador vendendo
	 * @param missao missão em andamento
	 * @param portoId porto da venda
	 * @param mercadoria tipo de mercadoria vendida
	 * @param cargaId identificador da carga vendida
	 * @return ajuste de venda, ou vazio se a missão não interfere
	 */
	default Optional<AjusteVenda> ajusteVenda(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			String portoId, String mercadoria, String cargaId) {
		return Optional.empty();
	}

	/**
	 * Devolve a oferta de decisão a apresentar após uma venda aditiva elegível
	 * em vez de concluir a missão automaticamente (ex.: Contratador de navio,
	 * que oferece concluir a cada venda elegível). Vazio mantém a conclusão
	 * automática na venda.
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador que vendeu
	 * @param missao missão em andamento
	 * @param portoId porto da venda
	 * @param bonusVenda bônus aditivo total concedido na venda
	 * @return oferta de decisão, ou vazio para conclusão automática
	 */
	default Optional<OfertaConclusaoVenda> ofertaConclusaoVenda(ContextoEfeitoMissao contexto,
			String jogadorId, Missao missao, String portoId, int bonusVenda) {
		return Optional.empty();
	}

	/**
	 * Adversário fixo do combate de tripulação iniciado diretamente na conclusão
	 * da missão em um porto.
	 *
	 * @param id identificador do adversário (não deve coincidir com jogador ou NPC)
	 * @param nome nome exibível do adversário
	 * @param tripulacao tripulação inicial do adversário
	 * @param lideranca Liderança do adversário
	 */
	record AdversarioCombateTripulacao(String id, String nome, int tripulacao, int lideranca) {
	}

	/** Opção que interrompe o combate de tripulação da missão (resgata e conclui). */
	String OPCAO_INTERROMPER_COMBATE_TRIPULACAO = "INTERROMPER";

	/** Opção que segue para a próxima rodada do combate de tripulação da missão. */
	String OPCAO_CONTINUAR_COMBATE_TRIPULACAO = "CONTINUAR";

	/**
	 * Escolha tipada de almirante/adversário do combate de tripulação da missão
	 * entre NPCs navais ativos (ex.: Lilly livre).
	 *
	 * @param descricao texto exibível da decisão
	 * @param adversarios adversários disponíveis em ordem de exibição
	 * @param textoIndisponivel motivo legível quando não há adversário ativo
	 */
	record EscolhaAdversarioCombateTripulacao(String descricao,
			List<AdversarioCombateTripulacao> adversarios, String textoIndisponivel) {

		public EscolhaAdversarioCombateTripulacao {
			descricao = descricao == null ? "" : descricao.trim();
			adversarios = adversarios == null ? List.of() : List.copyOf(adversarios);
			textoIndisponivel = textoIndisponivel == null ? "" : textoIndisponivel.trim();
		}
	}

	/**
	 * Monta a opção serializável de um adversário escolhido do combate de
	 * tripulação.
	 *
	 * @param adversario adversário disponível
	 * @return opção exibível e validável
	 */
	static String opcaoAdversarioCombateTripulacao(AdversarioCombateTripulacao adversario) {
		return adversario == null ? "" : adversario.id();
	}

	/**
	 * Adversário do combate de tripulação iniciado direto na conclusão em porto.
	 * Retorna vazio quando a missão não conclui por combate de tripulação
	 * direto no porto informado.
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador concluindo
	 * @param missao missão em conclusão
	 * @param portoId porto da ação de conclusão
	 * @return adversário fixo, ou vazio
	 */
	default Optional<AdversarioCombateTripulacao> adversarioCombateTripulacao(ContextoEfeitoMissao contexto,
			String jogadorId, Missao missao, String portoId) {
		return Optional.empty();
	}

	/**
	 * Adversário do combate de tripulação iniciado já na reivindicação da missão
	 * em porto (combate e conclusão na própria reivindicação). Quando presente, a
	 * reivindicação bem-sucedida inicia o combate direto contra o adversário
	 * fixo; ao sobreviver (vitória ou empate) a missão é concluída com a
	 * recompensa do catálogo, mantendo o jogador no porto com as demais
	 * atividades disponíveis no turno; a derrota segue o fluxo de morte do
	 * capitão. A implementação padrão retorna vazio (sem combate na
	 * reivindicação).
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador reivindicando
	 * @param missao missão reivindicada
	 * @param portoId porto da reivindicação
	 * @return adversário fixo, ou vazio
	 */
	default Optional<AdversarioCombateTripulacao> adversarioCombateTripulacaoNaReivindicacao(
			ContextoEfeitoMissao contexto, String jogadorId, Missao missao, String portoId) {
		return Optional.empty();
	}

	/**
	 * Escolha do adversário (almirante de NPC naval ativo) do combate de
	 * tripulação iniciado na conclusão da missão em porto (ex.: Lilly livre). A
	 * implementação padrão retorna vazio (sem escolha; combate fixo ou sem
	 * combate).
	 *
	 * @param contexto  contexto de efeitos da partida
	 * @param jogadorId jogador concluindo
	 * @param missao    missão em conclusão
	 * @param portoId   porto da ação de conclusão
	 * @return escolha de adversários, ou vazio
	 */
	default Optional<EscolhaAdversarioCombateTripulacao> escolhaAdversarioCombateTripulacao(
			ContextoEfeitoMissao contexto, String jogadorId, Missao missao, String portoId) {
		return Optional.empty();
	}

	/**
	 * Decide se, após sobreviver a uma rodada do combate de tripulação da missão,
	 * o jogador pode interromper (fugir) para concluir. Retorna a descrição da
	 * oferta (com adversário, rodadas e efeito de cada opção) ou vazio quando não
	 * há oferta nesta rodada.
	 *
	 * @param contexto            contexto de efeitos da partida
	 * @param jogadorId           jogador dono da missão
	 * @param missao              missão ativa
	 * @param adversario          adversário do combate
	 * @param rodadas             rodadas sobrevividas até o momento
	 * @param tripulacaoJogador   tripulação atual do jogador
	 * @param tripulacaoAdversario tripulação atual do adversário
	 * @return descrição da oferta, ou vazio
	 */
	default Optional<String> ofertaInterrupcaoCombateTripulacao(ContextoEfeitoMissao contexto,
			String jogadorId, Missao missao, AdversarioCombateTripulacao adversario, int rodadas,
			int tripulacaoJogador, int tripulacaoAdversario) {
		return Optional.empty();
	}

	/**
	 * Gancho chamado quando o jogador interrompe o combate de tripulação da
	 * missão sem vencedor após sobreviver a rodadas (ex.: Lilly livre resgata a
	 * pessoa e conclui com a recompensa do catálogo).
	 *
	 * @param contexto   contexto de efeitos da partida
	 * @param jogadorId  jogador que interrompeu
	 * @param missao     missão em conclusão
	 * @param adversario adversário do combate
	 * @param rodadas    rodadas sobrevividas
	 */
	default void aoInterromperCombateTripulacao(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao, AdversarioCombateTripulacao adversario, int rodadas) {
	}

	/**
	 * Gancho chamado quando o jogador vence um combate de tripulação enquanto
	 * cumpre a missão (ex.: perda de recompensa de nação).
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador vencedor
	 * @param missao missão em andamento
	 */
	default void aoVencerCombateTripulacao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
	}

	/**
	 * Gancho de vitória com o adversário, as rodadas sobrevividas e a decisão do
	 * jogador registrados (ex.: Lilly livre). A implementação padrão delega ao
	 * gancho simples.
	 *
	 * @param contexto   contexto de efeitos da partida
	 * @param jogadorId  jogador vencedor
	 * @param missao     missão em andamento
	 * @param adversario adversário do combate
	 * @param rodadas    rodadas sobrevividas
	 * @param decisao    decisão tomada nas ofertas de interrupção (ou combate até o fim)
	 */
	default void aoVencerCombateTripulacao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			AdversarioCombateTripulacao adversario, int rodadas, String decisao) {
		aoVencerCombateTripulacao(contexto, jogadorId, missao);
	}

	/**
	 * Gancho chamado quando um combate de tripulação avulso termina empatado
	 * (sem vencedor) enquanto o jogador cumpre a missão.
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador dono da missão
	 * @param missao missão em andamento
	 * @return {@code true} quando, no empate, o jogador sobrevive e a missão deve
	 *         ser concluída com a recompensa do catálogo (ex.: Colonos em perigo);
	 *         {@code false} para manter a missão ativa (comportamento padrão)
	 */
	default boolean aoEmpatarCombateTripulacao(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao) {
		return false;
	}

	/**
	 * Gancho chamado quando o jogador perde um combate de tripulação avulso
	 * enquanto cumpre a missão (antes do descarte das posses pela morte).
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador derrotado
	 * @param missao missão em andamento
	 */
	default void aoPerderCombateTripulacao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
	}

	/**
	 * Gancho de derrota com o adversário, as rodadas sobrevividas e a decisão do
	 * jogador registrados. A implementação padrão delega ao gancho simples.
	 *
	 * @param contexto   contexto de efeitos da partida
	 * @param jogadorId  jogador derrotado
	 * @param missao     missão em andamento
	 * @param adversario adversário do combate
	 * @param rodadas    rodadas sobrevividas
	 * @param decisao    decisão tomada nas ofertas de interrupção (ou combate até o fim)
	 */
	default void aoPerderCombateTripulacao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			AdversarioCombateTripulacao adversario, int rodadas, String decisao) {
		aoPerderCombateTripulacao(contexto, jogadorId, missao);
	}

	/**
	 * Aplica bônus/progresso pela derrota de um mercador francês.
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador que derrotou o mercador
	 * @param missao missão em andamento
	 * @param motivo descrição do evento para registro
	 * @return resultado do bônus, ou vazio se não se aplica
	 */
	default Optional<ResultadoBonusEvento> bonusPorDerrotaMercadorFrances(ContextoEfeitoMissao contexto,
			String jogadorId, Missao missao, String motivo) {
		return Optional.empty();
	}

	/**
	 * Valida regras próprias de conclusão no porto indicado; retorna {@code true}
	 * quando a missão assume a validação e dispensa a validação padrão.
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador concluindo
	 * @param sequencia número de sequência do comando para validação otimista
	 * @param missaoId identificador da missão
	 * @param missao missão em conclusão
	 * @param portoId porto de conclusão
	 * @return {@code true} se a estratégia tratou a validação do porto
	 */
	default boolean validarPortoConclusaoProprio(ContextoEfeitoMissao contexto, String jogadorId,
			long sequencia, String missaoId, Missao missao, String portoId) {
		return false;
	}

	/**
	 * Valida a conclusão da missão no porto informado, podendo rejeitá-la; a
	 * implementação padrão não faz nada.
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador concluindo
	 * @param sequencia número de sequência do comando para validação otimista
	 * @param missaoId identificador da missão
	 * @param missao missão em conclusão
	 * @param portoId porto de conclusão
	 */
	default void validarConclusaoPorto(ContextoEfeitoMissao contexto, String jogadorId, long sequencia,
			String missaoId, Missao missao, String portoId) {
	}

	/**
	 * Permite concluir a missão fora de porto, a partir de um teste de perícia.
	 *
	 * @return {@code true} quando a conclusão fora do porto é permitida
	 */
	default boolean concluirForaDoPorto() {
		return false;
	}

	/**
	 * Aplica o efeito de recompensa após o teste bem-sucedido de conclusão fora do
	 * porto.
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador concluindo
	 * @param missao missão em conclusão
	 * @return nação a registrar na conclusão, ou {@code null} se não houver
	 */
	default Nacao aposTesteConclusaoForaDoPorto(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao) {
		return null;
	}

	/**
	 * Aplica o efeito de recompensa após o teste de conclusão fora do porto,
	 * recebendo o resultado do teste. A implementação padrão delega para
	 * {@link #aposTesteConclusaoForaDoPorto(ContextoEfeitoMissao, String, Missao)},
	 * preservando o comportamento de quem aplica a recompensa independentemente do
	 * resultado.
	 *
	 * @param contexto  contexto de efeitos da partida
	 * @param jogadorId jogador concluindo
	 * @param missao    missão em conclusão
	 * @param sucesso   resultado do teste de conclusão
	 * @return nação a registrar na conclusão, ou {@code null} se não houver
	 */
	default Nacao aposTesteConclusaoForaDoPorto(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao, boolean sucesso) {
		return aposTesteConclusaoForaDoPorto(contexto, jogadorId, missao);
	}

	/**
	 * Indica se o navio deve ser movido para o mar na conclusão fora do porto
	 * (padrão {@code true}). Estratégias podem permanecer no porto em um dos
	 * resultados (ex.: Contrabando de armas só volta ao mar na falha).
	 *
	 * @param contexto  contexto de efeitos da partida
	 * @param jogadorId jogador concluindo
	 * @param missao    missão em conclusão
	 * @param sucesso   resultado do teste de conclusão
	 * @return {@code true} quando o navio termina no mar da zona
	 */
	default boolean moveParaMarNaConclusaoForaDoPorto(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao, boolean sucesso) {
		return true;
	}

	/**
	 * Executa a ação final da conclusão fora do porto (ex.: ativar benefício de
	 * missão).
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador concluindo
	 * @param missao missão em conclusão
	 * @return código/benefício ativado, ou string vazia
	 */
	default String aoConcluirConclusaoForaDoPorto(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao) {
		return "";
	}

	/**
	 * Sequência de testes de perícia executada para concluir a missão. A
	 * implementação padrão retorna lista vazia.
	 *
	 * @return testes de conclusão, na ordem de execução
	 */
	default List<TesteSequenciaConclusao> testesSequenciaConclusao() {
		return List.of();
	}

	/**
	 * Indica se a sequência de testes de conclusão para na primeira falha: quando
	 * um teste falha, os testes seguintes não são rolados e a missão fracassa
	 * imediatamente. A implementação padrão executa todos os testes e só então
	 * avalia o resultado.
	 *
	 * @return {@code true} quando a sequência interrompe na primeira falha
	 */
	default boolean interrompeSequenciaNaFalha() {
		return false;
	}

	/**
	 * Calcula a recompensa da conclusão da missão no porto informado.
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador concluindo
	 * @param missao missão em conclusão
	 * @param portoId porto de conclusão
	 * @param ouroBase ouro base configurado na missão
	 * @return recompensa a aplicar
	 */
	default RecompensaConclusao recompensaConclusao(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao, String portoId, int ouroBase) {
		return new RecompensaConclusao(ouroBase, null);
	}

	/**
	 * Indica se a recompensa de conclusão em cargas e rumor deve sortear o que
	 * couber nos limites atuais e descartar o excedente com aviso, sem rejeitar
	 * a conclusão (ex.: Magia negra, D-58). A implementação padrão mantém a
	 * validação estrita de limites e baralho.
	 *
	 * @return {@code true} quando o excedente é descartado com aviso
	 */
	default boolean descartaExcedenteRecompensa() {
		return false;
	}

	/**
	 * Acrescenta campos específicos da missão ao JSON da conclusão.
	 *
	 * @param builder builder do objeto JSON de conclusão
	 * @param missao missão em conclusão
	 */
	default void camposConclusaoMissao(ObjetoJson.Builder builder, Missao missao) {
	}

	/**
	 * Acrescenta campos específicos da missão ao JSON da conclusão fora do porto,
	 * distinguindo sucesso e falha. A implementação padrão delega para
	 * {@link #camposConclusaoMissao(ObjetoJson.Builder, Missao)}.
	 *
	 * @param contexto  contexto de efeitos da partida
	 * @param jogadorId jogador concluindo
	 * @param missao    missão em conclusão
	 * @param sucesso   resultado do teste de conclusão
	 * @param builder   builder do objeto JSON de conclusão
	 */
	default void camposConclusaoMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			boolean sucesso, ObjetoJson.Builder builder) {
		camposConclusaoMissao(builder, missao);
	}

	/**
	 * Indica se a missão expõe detalhes privados adicionais na visão do jogador.
	 *
	 * @return {@code true} quando há detalhes calculados por
	 * {@link #detalhesPrivadosMissao}
	 */
	default boolean possuiDetalhesPrivadosMissao() {
		return false;
	}

	/**
	 * Preenche os detalhes privados da missão na visão do jogador.
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId dono da missão
	 * @param missao missão consultada
	 * @param builder builder do objeto JSON de detalhes
	 */
	default void detalhesPrivadosMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			ObjetoJson.Builder builder) {
	}

	/**
	 * Nação associada a uma carta de corso, quando a estratégia representa uma
	 * delas.
	 *
	 * @return nação corsária, ou {@code null} quando não é carta de corso
	 */
	default Nacao nacaoCorsaria() {
		return null;
	}

	/**
	 * Indica se um NPC naval da nação informada ignora o jogador enquanto a
	 * missão está ativa (ex.: carta de corso: navios da nação corsária não o
	 * rastreiam nem geram encontro/combate com o dono da missão).
	 *
	 * @param contexto  contexto de efeitos da partida
	 * @param jogadorId jogador dono da missão
	 * @param missao    missão ativa
	 * @param nacaoNpc  nação do NPC naval
	 * @return {@code true} quando o NPC ignora o jogador
	 */
	default boolean npcNavalIgnoraJogador(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			Nacao nacaoNpc) {
		return false;
	}

	/**
	 * Texto exibido quando um NPC naval da nação informada ignora o jogador
	 * (deve citar o nome da carta, nunca o código do efeito).
	 *
	 * @param contexto  contexto de efeitos da partida
	 * @param jogadorId jogador dono da missão
	 * @param missao    missão ativa
	 * @param nacaoNpc  nação do NPC naval
	 * @return texto do evento/mensagem, ou string vazia quando não se aplica
	 */
	default String textoNpcNavalIgnoraJogador(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			Nacao nacaoNpc) {
		return "";
	}

	/**
	 * Indica se NPCs navais da nação informada tratam o jogador como pirata
	 * (alvo elegível mesmo sem recompensa) enquanto a missão está ativa.
	 *
	 * @param contexto  contexto de efeitos da partida
	 * @param jogadorId jogador dono da missão
	 * @param missao    missão ativa
	 * @param nacaoNpc  nação do NPC naval
	 * @return {@code true} quando o NPC deve tratar o jogador como pirata
	 */
	default boolean npcNavalTrataJogadorComoPirata(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao, Nacao nacaoNpc) {
		return false;
	}

	/**
	 * Gancho chamado quando o jogador entra em uma zona marítima durante a
	 * missão (ex.: Magia negra: teste de Liderança ao entrar em cada zona).
	 *
	 * @param contexto  contexto de efeitos da partida
	 * @param jogadorId jogador dono da missão
	 * @param missao    missão ativa
	 * @param zonaId    zona marítima de destino
	 */
	default void aoEntrarEmZonaMaritima(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			String zonaId) {
	}

	/**
	 * Gancho chamado quando o jogador termina uma ação de porto durante a
	 * missão (ex.: O pai da desculpa após a ação de porto em P12).
	 *
	 * @param contexto  contexto de efeitos da partida
	 * @param jogadorId jogador dono da missão
	 * @param missao    missão ativa
	 * @param portoId   porto em que a ação foi realizada
	 * @param atividade atividade de porto concluída
	 */
	default void aoTerminarAcaoPorto(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			String portoId, String atividade) {
	}

	/**
	 * Oferta tipada de decisão ao sair de um porto durante a missão: ao aceitar,
	 * o agregado concede o especialista da missão ({@code cartaEspecialista}),
	 * acrescenta a recompensa de nação informada e encerra a missão como
	 * concluída; recusar mantém o fluxo normal da missão.
	 *
	 * @param descricao          texto exibível da decisão
	 * @param opcoes             opções exibíveis em ordem
	 * @param opcaoAceitar       opção que liberta o prisioneiro e aplica o efeito
	 * @param cartaEspecialista  carta sintética do especialista concedido
	 * @param nomeEspecialista   nome legível do especialista concedido
	 * @param nacaoRecompensa    nação que recebe +1 recompensa ao aceitar, ou
	 *                           {@code null} quando não há recompensa
	 */
	record OfertaSaidaPorto(String descricao, List<String> opcoes, String opcaoAceitar,
			Carta cartaEspecialista, String nomeEspecialista, Nacao nacaoRecompensa) {

		public OfertaSaidaPorto {
			descricao = Objects.requireNonNullElse(descricao, "").trim();
			opcoes = opcoes == null ? List.of() : List.copyOf(opcoes);
			opcaoAceitar = Objects.requireNonNullElse(opcaoAceitar, "").trim();
			Objects.requireNonNull(cartaEspecialista, "carta do especialista é obrigatória");
			nomeEspecialista = Objects.requireNonNullElse(nomeEspecialista, "").trim();
		}
	}

	/**
	 * Gancho chamado quando o jogador sai de um porto durante a missão
	 * (ex.: Transporte de prisioneiro: libertar o prisioneiro ao sair).
	 * Devolve a oferta de decisão a ser aberta pelo agregado, ou vazio quando
	 * não há decisão a oferecer.
	 *
	 * @param contexto  contexto de efeitos da partida
	 * @param jogadorId jogador dono da missão
	 * @param missao    missão ativa
	 * @param portoId   porto do qual o jogador saiu
	 * @return oferta de decisão ao sair do porto, ou vazio
	 */
	default Optional<OfertaSaidaPorto> aoSairDoPorto(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao, String portoId) {
		return Optional.empty();
	}

	/**
	 * Prioridade de encontro pirata concedida pela missão (ex.: Caçado atrai um
	 * novo NPC pirata para a zona). Valores maiores têm prioridade; {@code 0}
	 * significa sem prioridade.
	 *
	 * @param contexto  contexto de efeitos da partida
	 * @param jogadorId jogador dono da missão
	 * @param missao    missão ativa
	 * @return prioridade de caça pirata
	 */
	default int prioridadeEncontroPirata(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
		return 0;
	}

	/**
	 * Ajusta a capacidade de carga do navio durante a missão (ex.: Contrabando
	 * de armas ocupa toda a capacidade; Carga preciosa reduz a capacidade).
	 *
	 * @param contexto       contexto de efeitos da partida
	 * @param jogadorId      jogador dono da missão
	 * @param missao         missão ativa
	 * @param capacidadeBase capacidade de carga base do navio
	 * @return capacidade de carga ajustada pela missão
	 */
	default int capacidadeCargaMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			int capacidadeBase) {
		return capacidadeBase;
	}

	/**
	 * Gancho chamado quando o prazo da missão expira.
	 *
	 * @param contexto contexto de efeitos da partida
	 * @param jogadorId jogador dono da missão
	 * @param missao missão expirada
	 */
	default void aoExpirarPrazo(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
	}

	/**
	 * Indica se a missão permite acionar o rumor "Um empregador desesperado" ao
	 * concluir. A implementação padrão permite.
	 *
	 * @return {@code true} quando o gatilho do rumor é permitido
	 */
	default boolean permiteAcionarEmpregadorDesesperado() {
		return true;
	}
}
