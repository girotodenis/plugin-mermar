package com.dsg.nexusmod.mermar.dominio.catalogo;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import com.dsg.nexusmod.mermar.dominio.Capitao;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Pericias;

/**
 * Porta de obtenção do catálogo do jogo. O domínio conhece apenas o modelo
 * imutável {@link Catalogo} e os avisos emitidos durante a carga; o acesso a
 * recursos, XML, ClassLoader e validação de arquivos fica na implementação de
 * infraestrutura. O contrato entrega o próprio {@link Catalogo} porque é o
 * objeto consumido por preparação, partida e apresentação, sem expor
 * {@link Catalogo.Dados}.
 */
@FunctionalInterface
public interface FonteCatalogo {

	/**
	 * Carrega o catálogo, entregando avisos de carga ao consumidor informado.
	 *
	 * @param avisos consumidor dos avisos de carga; a implementação pode receber
	 *               {@code null} e deve tolerá-lo
	 * @return catálogo imutável pronto para uso
	 */
	Catalogo carregar(Consumer<String> avisos);

	/**
	 * Carrega o catálogo descartando avisos de carga.
	 *
	 * @return catálogo imutável pronto para uso
	 */
	default Catalogo carregar() {
		return carregar(aviso -> {
		});
	}

	/**
	 * Perfil provisório explícito para testes/diagnóstico: mantém todos os
	 * itens marcados como placeholder e preenche perícias 2/2/2/2 apenas nos
	 * capitães placeholder ainda sem qualquer valor no catálogo. Valores
	 * oficiais continuam pendentes de conferência e não são afirmados por este
	 * perfil. O fluxo padrão de partida usa {@link #carregar()} e nunca aplica
	 * este perfil silenciosamente.
	 *
	 * @param avisos consumidor dos avisos de carga; {@code null} descarta avisos
	 * @return catálogo com o perfil provisório aplicado aos capitães placeholder
	 */
	default Catalogo carregarProvisorio(Consumer<String> avisos) {
		Consumer<String> log = avisos == null ? aviso -> {
		} : avisos;
		Catalogo base = carregar(log);
		List<Capitao> capitaes = new ArrayList<>(base.capitaes().size());
		for (Capitao capitao : base.capitaes()) {
			// Perícias provisórias só valem para placeholder sem qualquer perícia
			// conhecida; capitães reais e placeholders já preenchidos são preservados.
			if (capitao.placeholder() && capitao.pericias().equals(Pericias.desconhecidas())) {
				capitaes.add(new Capitao(capitao.id(), capitao.nome(), capitao.nacionalidade(),
						capitao.portoOrigem(), new Pericias(2, 2, 2, 2), capitao.habilidadeEspecial(), true,
						capitao.habilidade()));
			} else {
				capitaes.add(capitao);
			}
		}
		log.accept("Catálogo Mermar em perfil provisório de jogo: perícias 2/2/2/2 apenas em capitães placeholder sem perícias (valores não oficiais)");
		Catalogo.Dados dados = base.dados();
		return Catalogo.de(new Catalogo.Dados(dados.quantidadeOficialCapitaes(), dados.quantidadeOficialNavios(),
				capitaes, dados.navios(), dados.cartas(), dados.fichas(), dados.quantidadesOficiaisCartas(),
				dados.quantidadesOficiaisFichas(), dados.mercadoriaPorCarta(), dados.modificacaoPorCarta(),
				dados.mercadoriaPorFicha(), dados.mapa()));
	}

	/**
	 * Variante de {@link #carregarProvisorio(Consumer)} que descarta avisos.
	 *
	 * @return catálogo com o perfil provisório aplicado
	 */
	default Catalogo carregarProvisorio() {
		return carregarProvisorio(aviso -> {
		});
	}
}
