package com.dsg.nexusmod.mermar.recursos;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.catalogo.FonteCatalogo;

class FonteCatalogoXmlTest {

	@Test
	void adaptadorEEFachadaEntregamCatalogosEAvisosIdenticos() {
		ClassLoader classLoader = Catalogo.class.getClassLoader();
		List<String> avisosAdaptador = new ArrayList<>();
		FonteCatalogo fonte = new FonteCatalogoXml(classLoader);
		Catalogo viaAdaptador = fonte.carregar(avisosAdaptador::add);

		List<String> avisosFachada = new ArrayList<>();
		Catalogo viaFachada = CatalogoXml.carregar(classLoader, avisosFachada::add);

		assertEquals(viaAdaptador.dados(), viaFachada.dados());
		assertEquals(avisosAdaptador, avisosFachada);
	}

	@Test
	void perfilProvisorioDelegaComAvisosEResultadoIdenticos() {
		ClassLoader classLoader = Catalogo.class.getClassLoader();
		List<String> avisosFachada = new ArrayList<>();
		Catalogo viaFachada = CatalogoXml.carregarProvisorio(classLoader, avisosFachada::add);

		List<String> avisosAdaptador = new ArrayList<>();
		Catalogo viaAdaptador = new FonteCatalogoXml(classLoader).carregarProvisorio(avisosAdaptador::add);

		assertEquals(viaFachada.dados(), viaAdaptador.dados());
		assertEquals(avisosFachada, avisosAdaptador);
		assertTrue(avisosAdaptador.stream().anyMatch(aviso -> aviso.contains("perfil provisório")));
	}

	@Test
	void fachadaPreservaErroDeClassLoaderAusenteEAvisosNulos() {
		NullPointerException erroCarregar = assertThrows(NullPointerException.class,
				() -> CatalogoXml.carregar((ClassLoader) null));
		assertEquals("classLoader é obrigatório", erroCarregar.getMessage());
		NullPointerException erroProvisorio = assertThrows(NullPointerException.class,
				() -> CatalogoXml.carregarProvisorio((ClassLoader) null));
		assertEquals("classLoader é obrigatório", erroProvisorio.getMessage());

		ClassLoader classLoader = Catalogo.class.getClassLoader();
		assertDoesNotThrow(() -> CatalogoXml.carregar(classLoader, null));
		assertDoesNotThrow(() -> CatalogoXml.carregarProvisorio(classLoader, null));
	}
}
