package com.dsg.nexusmod.mermar.dominio.efeito;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;

/**
 * Capacidade opcional exposta por estratégias de GLORIA que, após o jogador
 * causar impactos de canhão, permitem rolar dados de recarga: cada sucesso
 * gera um novo impacto com nova localização no oponente (ex.: Recarga rápida).
 *
 * <p>O orquestrador consulta o registro de GLORIA por esta interface quando há
 * impactos de canhão recém-causados (de tiro da rodada, Armas de longo alcance
 * ou Canhões giratórios antes do combate de tripulação), abre a decisão tipada,
 * rola os dados e enfileira os novos impactos pela máquina de combate. Os
 * impactos gerados pela recarga não encadeiam nova recarga. A capacidade é sem
 * estado; a execução, o consumo da carta e os registros permanecem no
 * orquestrador.</p>
 */
public interface EfeitoRecargaRapida {

	/** Opção tipada que confirma o uso da carta na janela de recarga rápida. */
	String OPCAO_GERAR_IMPACTOS = EfeitoReacaoImpacto.Tipo.GERAR_IMPACTOS.name();

	/**
	 * Limite máximo de dados rolados por uso da recarga.
	 *
	 * @return quantidade máxima de dados
	 */
	int limiteDados();

	/**
	 * Indica se a capacidade pode ser usada no contexto informado.
	 *
	 * @param contexto contexto de uso da carta de glória
	 * @return {@code true} quando a recarga é elegível nesse contexto
	 */
	boolean podeUsarEm(ContextoUso contexto);

	/**
	 * Quantidade de dados de recarga para os impactos de canhão recém-causados:
	 * 1 dado por impacto, limitado a {@link #limiteDados()}. Sem impactos
	 * recém-causados não há rolagem.
	 *
	 * @param impactosRecemCausados quantidade de impactos de canhão recém-causados
	 * @return quantidade de dados a rolar
	 */
	default int dadosRecarga(int impactosRecemCausados) {
		if (impactosRecemCausados <= 0) {
			return 0;
		}
		return Math.min(Math.max(0, limiteDados()), impactosRecemCausados);
	}
}
