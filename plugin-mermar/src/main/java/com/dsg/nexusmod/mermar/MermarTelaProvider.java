package com.dsg.nexusmod.mermar;

import java.util.List;
import java.util.function.Supplier;

import org.pf4j.Extension;

import com.dsg.nexusmod.di.Inject;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.ui.ScreenDefinition;
import com.dsg.nexusmod.ui.ScreenProvider;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

@Extension
public class MermarTelaProvider implements ScreenProvider {

	@Inject
	private PluginServices services;

	@Override
	public List<ScreenDefinition> screens() {
		return List.of(
				ScreenDefinition.builder()
						.id("mermar.sala")
						.title("Sala em rede")
						.group("Mermar")
						.order(5)
						.iconDescription("FileChooser.homeFolderIcon")
						.factory(this::criarSalaController)
						.build(),
				telaJogo(this::estadoAtual),
				ScreenDefinition.builder()
						.id("mermar.capitaes")
						.title("Capitães")
						.group("Mermar")
						.order(15)
						.iconDescription("FileChooser.listViewIcon")
						.factory(this::criarCapitaesController)
						.build(),
				catalogo("mermar.eventos", "Eventos", 20, TipoCarta.EVENTO),
				catalogo("mermar.gloria", "Glória", 25, TipoCarta.GLORIA),
				catalogo("mermar.carga", "Carga", 30, TipoCarta.CARGA),
				catalogo("mermar.missoes", "Missões", 35, TipoCarta.MISSAO),
				catalogo("mermar.rumores", "Rumores", 40, TipoCarta.RUMOR),
				ScreenDefinition.builder()
						.id("mermar.barcos")
						.title("Barcos")
						.group("Mermar")
						.order(45)
						.iconDescription("FileChooser.listViewIcon")
						.factory(this::criarBarcosController)
						.build());
	}

	private ScreenDefinition catalogo(String id, String titulo, int ordem, TipoCarta tipo) {
		return ScreenDefinition.builder()
				.id(id)
				.title(titulo)
				.group("Mermar")
				.order(ordem)
				.iconDescription("FileChooser.listViewIcon")
				.factory(() -> new MermarCartasCatalogoController(estadoAtual().catalogo(), tipo))
				.build();
	}

	private MermarCartasCatalogoController criarBarcosController() {
		return new MermarCartasCatalogoController(estadoAtual().catalogo());
	}

	private MermarSalaController criarSalaController() {
		return new MermarSalaController(estadoAtual());
	}

	static ScreenDefinition telaJogo(Supplier<MermarEstadoJogo> estado) {
		return ScreenDefinition.builder()
				.id("mermar.jogo")
				.title("Jogo")
				.group("Mermar")
				.order(10)
				.iconDescription("FileChooser.detailsViewIcon")
				.factory(() -> new MermarTelaController(estado.get()))
				.build();
	}

	private MermarCapitaesController criarCapitaesController() {
		return new MermarCapitaesController(estadoAtual());
	}

	private MermarEstadoJogo estadoAtual() {
		PluginServices atuais = services;
		return atuais == null ? new MermarEstadoJogo(CatalogoXml.carregar()) : MermarEstadoJogo.obter(atuais);
	}
}
