package com.dsg.nexusmod.mermar.aplicacao.catalogo;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.Capitao;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.MapaCatalogo;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Pericias;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoFicha;
import com.dsg.nexusmod.mermar.dominio.catalogo.FonteCatalogo;
import com.dsg.nexusmod.mermar.recursos.FonteCatalogoXml;

class FonteCatalogoMemoriaTest {

	private static Catalogo.Dados dadosMinimos() {
		Capitao placeholder = new Capitao("CAP-01", "Placeholder", Nacao.DESCONHECIDA, "P01",
				Pericias.desconhecidas(), "Habilidade", true, null);
		Map<TipoCarta, Integer> quantidadesCartas = new EnumMap<>(TipoCarta.class);
		quantidadesCartas.put(TipoCarta.GLORIA, 0);
		Map<TipoFicha, Integer> quantidadesFichas = new EnumMap<>(TipoFicha.class);
		quantidadesFichas.put(TipoFicha.DEMANDA, 0);
		return new Catalogo.Dados(1, 0, List.of(placeholder), List.of(), List.of(), List.of(),
				quantidadesCartas, quantidadesFichas, Map.of(), Map.of(), Map.of(),
				new MapaCatalogo(List.of(), true, ""));
	}

	@Test
	void fonteEmMemoriaEntregaCatalogoEDadosDeEntradaSemXml() {
		Catalogo.Dados dados = dadosMinimos();
		FonteCatalogo fonte = FonteCatalogoMemoria.de(dados);

		List<String> avisos = new ArrayList<>();
		Catalogo catalogo = fonte.carregar(avisos::add);

		assertEquals(dados, catalogo.dados());
		assertTrue(avisos.isEmpty(), "fonte em memória não inventa avisos de carga");
		assertEquals(dados, fonte.carregar().dados());
	}

	@Test
	void emiteAvisosConfiguradosNaOrdemEToleraConsumidorNulo() {
		Catalogo base = Catalogo.de(dadosMinimos());
		List<String> configurados = List.of("aviso 1", "aviso 2");
		FonteCatalogo memoria = new FonteCatalogoMemoria(base, configurados);

		List<String> recebidos = new ArrayList<>();
		Catalogo catalogo = memoria.carregar(recebidos::add);

		assertEquals(configurados, recebidos);
		assertSame(base, catalogo, "o modelo imutável é reaproveitado entre cargas");
		assertDoesNotThrow(() -> memoria.carregar(null));
	}

	@Test
	void perfilProvisorioFuncionaPelaPortaEmMemoria() {
		List<String> avisos = new ArrayList<>();
		Catalogo provisorio = FonteCatalogoMemoria.de(dadosMinimos()).carregarProvisorio(avisos::add);

		assertEquals(new Pericias(2, 2, 2, 2), provisorio.capitaes().get(0).pericias());
		assertTrue(provisorio.capitaes().get(0).placeholder());
		assertTrue(avisos.stream().anyMatch(aviso -> aviso.contains("perfil provisório")));
		assertEquals(Pericias.desconhecidas(), dadosMinimos().capitaes().get(0).pericias());
	}

	@Test
	void fonteEmMemoriaReproduzDadosEAvisosDoAdapterXml() {
		ClassLoader classLoader = Catalogo.class.getClassLoader();
		FonteCatalogoXml xml = new FonteCatalogoXml(classLoader);
		List<String> avisosXml = new ArrayList<>();
		Catalogo carregado = xml.carregar(avisosXml::add);

		FonteCatalogo memoria = new FonteCatalogoMemoria(carregado, avisosXml);
		List<String> avisosMemoria = new ArrayList<>();
		Catalogo viaMemoria = memoria.carregar(avisosMemoria::add);
		assertEquals(carregado.dados(), viaMemoria.dados());
		assertEquals(avisosXml, avisosMemoria);

		List<String> avisosProvisorioXml = new ArrayList<>();
		Catalogo provisorioXml = new FonteCatalogoXml(classLoader)
				.carregarProvisorio(avisosProvisorioXml::add);
		FonteCatalogo memoriaProvisoria = new FonteCatalogoMemoria(carregado, avisosXml);
		List<String> avisosProvisorioMemoria = new ArrayList<>();
		Catalogo provisorioMemoria = memoriaProvisoria.carregarProvisorio(avisosProvisorioMemoria::add);
		assertEquals(provisorioXml.dados(), provisorioMemoria.dados());
		assertEquals(avisosProvisorioXml, avisosProvisorioMemoria,
				"perfil provisório adiciona o mesmo aviso final na fonte em memória");
	}
}
