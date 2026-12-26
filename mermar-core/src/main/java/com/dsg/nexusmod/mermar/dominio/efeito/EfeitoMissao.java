package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public interface EfeitoMissao extends RegistroEfeitos.EstrategiaEfeito {

	record ResultadoProgresso(TestePericia teste, int ouroRecebido, int postosEstabelecidos,
			int postosNecessarios) {
	}

	record RecompensaConclusao(int ouro, Nacao nacao) {
	}

	record TesteSequenciaConclusao(Pericia pericia, String chaveJson) {
	}

	record AjusteVenda(boolean substituiPreco, int valor) {
	}

	record ResultadoBonusEvento(int bonus, int eventos, boolean concluir) {
	}

	record BeneficioCompraModificacao(int custo, String rotulo) {
	}

	default Optional<BeneficioCompraModificacao> beneficioCompraModificacao(ContextoEfeitoMissao contexto,
			String jogadorId) {
		return Optional.empty();
	}

	default void validarConclusao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
	}

	default ResultadoEfeito concluir(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
		return new ResultadoEfeito(true, false, "");
	}

	default void validarReivindicacao(ContextoEfeitoMissao contexto, String jogadorId, long sequencia,
			String missaoId, Missao missao) {
	}

	default int pagarSeguroReivindicacao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
		return 0;
	}

	default Optional<ResultadoProgresso> progresso(ContextoEfeitoMissao contexto, String jogadorId,
			long sequencia, Missao missao, String portoId) {
		return Optional.empty();
	}

	default boolean concluiRastreioPirata(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			boolean sucesso, boolean alvoJogador, String alvoId) {
		return false;
	}

	default boolean permiteRastreioSemZonaConclusao() {
		return false;
	}

	default boolean suspendeRecompensaAcaoAtaqueMercante(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao) {
		return false;
	}

	default boolean suspendeGloriaSaqueAtaqueMercante(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao) {
		return false;
	}

	default int bonusAtaqueMercante(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			Nacao nacionalidade) {
		return 0;
	}

	default boolean contaEventoAtaqueMercante(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			Nacao nacionalidade) {
		return false;
	}

	default Optional<AjusteVenda> ajusteVenda(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			String portoId, String mercadoria, String cargaId) {
		return Optional.empty();
	}

	default void aoVencerCombateTripulacao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
	}

	default Optional<ResultadoBonusEvento> bonusPorDerrotaMercadorFrances(ContextoEfeitoMissao contexto,
			String jogadorId, Missao missao, String motivo) {
		return Optional.empty();
	}

	default boolean validarPortoConclusaoProprio(ContextoEfeitoMissao contexto, String jogadorId,
			long sequencia, String missaoId, Missao missao, String portoId) {
		return false;
	}

	default void validarConclusaoPorto(ContextoEfeitoMissao contexto, String jogadorId, long sequencia,
			String missaoId, Missao missao, String portoId) {
	}

	default boolean concluirForaDoPorto() {
		return false;
	}

	default Nacao aposTesteConclusaoForaDoPorto(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao) {
		return null;
	}

	default String aoConcluirConclusaoForaDoPorto(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao) {
		return "";
	}

	default List<TesteSequenciaConclusao> testesSequenciaConclusao() {
		return List.of();
	}

	default RecompensaConclusao recompensaConclusao(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao, String portoId, int ouroBase) {
		return new RecompensaConclusao(ouroBase, null);
	}

	default void camposConclusaoMissao(ObjetoJson.Builder builder, Missao missao) {
	}

	default boolean possuiDetalhesPrivadosMissao() {
		return false;
	}

	default void detalhesPrivadosMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			ObjetoJson.Builder builder) {
	}

	default Nacao nacaoCorsaria() {
		return null;
	}

	default void aoExpirarPrazo(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
	}

	default boolean permiteAcionarEmpregadorDesesperado() {
		return true;
	}
}
