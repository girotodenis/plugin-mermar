package com.dsg.nexusmod.mermar.dominio;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/** Fixtures determinísticas da fase 06, sem conteúdo oficial do jogo base. */
final class FixtureFase06 {

	private FixtureFase06() {
	}

	/** Embaralhamento neutro e primeiro jogador sempre no índice 0 (J1). */
	static final class AleatoriedadeNeutra implements Aleatoriedade {

		@Override
		public <T> void embaralhar(List<T> lista) {
			// ordem preservada para os testes
		}

		@Override
		public int proximoInt(int limite) {
			return 0;
		}
	}

	private static final String CAPITAES_TESTE = """
			<?xml version="1.0" encoding="UTF-8"?>
			<catalogo tipo="CAPITAO" quantidade-oficial="16" data-placeholder="false">
				<item id="CAP-TESTE-01" data-placeholder="false" fonte="fixture-teste-fase06">
					<nome>Capitão Teste 01</nome>
					<nacionalidade>ESPANHA</nacionalidade>
					<porto-origem>P01</porto-origem>
					<pericias navegacao="3" rastrear="2" lideranca="1" influencia="0" />
					<habilidade-especial>Habilidade de teste</habilidade-especial>
				</item>
				<item id="CAP-TESTE-02" data-placeholder="false" fonte="fixture-teste-fase06">
					<nome>Capitão Teste 02</nome>
					<nacionalidade>INGLATERRA</nacionalidade>
					<porto-origem>P02</porto-origem>
					<pericias navegacao="2" rastrear="1" lideranca="2" influencia="1" />
					<habilidade-especial>Habilidade de teste</habilidade-especial>
				</item>
			</catalogo>
			""";

	static Catalogo catalogoTeste() {
		ClassLoader base = FixtureFase06.class.getClassLoader();
		ClassLoader comCapitaesDeTeste = new ClassLoader(base) {
			@Override
			public InputStream getResourceAsStream(String name) {
				if ("mermar/catalogos/capitaes.xml".equals(name)) {
					return new ByteArrayInputStream(CAPITAES_TESTE.getBytes(StandardCharsets.UTF_8));
				}
				return super.getResourceAsStream(name);
			}
		};
		return CatalogoXml.carregar(comCapitaesDeTeste);
	}

	static Preparacao preparacaoRevelada() {
		Preparacao preparacao = new Preparacao(catalogoTeste(), List.of("J1", "J2"),
				new AleatoriedadeNeutra());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return preparacao;
	}

	static Partida partida(Dado dado) {
		return new Partida("M-06", List.of("J1", "J2"), preparacaoRevelada(), dado);
	}

	static Partida partida() {
		return partida(Dado.comSorteio(() -> FaceDado.SUCESSO_1));
	}
}
