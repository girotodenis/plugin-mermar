package com.dsg.nexusmod.mermar.aplicacao;

import java.util.Locale;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.comando.ComandoJogo;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Conversão na borda entre documentos de comando legados e intenções tipadas.
 * O documento JSON permanece a representação fiel de entrada/saída (mesmos
 * aliases, campos opcionais e extensões); os campos de ID/valor são expostos
 * como Value Objects pelos acessores tipados de {@link ComandoJogo}, que
 * convertem apenas valores presentes e válidos sem alterar a validação atual.
 *
 * <p>Tolera apenas os aliases históricos do protocolo: {@code DECLARAR} e
 * {@code DECLARAR_META} caem em {@link ComandoJogo.DeclararVitoria}, e
 * {@code ENTERRAR} e {@code ENTERRAR_OURO} caem em
 * {@link ComandoJogo.EnterrarOuroDireto}. Atividades de porto são despachadas
 * por {@code atividade}/{@code servico}/{@code operacao}; o documento original
 * é preservado na intenção tipada e devolvido integralmente na codificação. A
 * validação de regra continua no agregado {@link Partida} — aqui só se escolhe
 * o tipo de comando, sem rejeitar campos ausentes.</p>
 */
public final class CodecComandoJogo {

	private CodecComandoJogo() {
	}

	/**
	 * Decodifica o documento de comando na intenção tipada correspondente.
	 * Ações não reconhecidas não falham: viram {@link ComandoJogo.Desconhecida}
	 * (ou {@link ComandoJogo.AcaoPortoDesconhecida} quando a atividade de porto
	 * é desconhecida), deixando a rejeição para o domínio.
	 *
	 * @param documento documento JSON de entrada; não pode ser {@code null}
	 * @return intenção tipada preservando o documento original
	 * @throws NullPointerException se {@code documento} for {@code null}
	 */
	public static ComandoJogo decodificar(ObjetoJson documento) {
		Objects.requireNonNull(documento, "documento do comando é obrigatório");
		String acao = normalizar(documento.getString("acao").orElse(""));
		if (acao.equals(Preparacao.ACAO_ESCOLHER_NAVIO)) {
			return new ComandoJogo.EscolherNavio(documento);
		}
		if (acao.equals(Preparacao.ACAO_ESCOLHER_CAPITAO_DRAFT)) {
			return new ComandoJogo.EscolherCapitaoDraft(documento);
		}
		if (acao.equals(Partida.ACAO_ESCOLHER_SUCESSOR)) {
			return new ComandoJogo.EscolherSucessor(documento);
		}
		if (acao.equals(Partida.ACAO_ESCOLHER_EVENTO)) {
			return new ComandoJogo.EscolherEvento(documento);
		}
		if (acao.equals(Partida.ACAO_ADICIONAR_CARTA_TESTE)) {
			return new ComandoJogo.AdicionarCartaTeste(documento);
		}
		if (acao.equals(Partida.ACAO_ADICIONAR_RECURSO_TESTE)) {
			return new ComandoJogo.AdicionarRecursoTeste(documento);
		}
		if (acao.equals(Partida.ACAO_CONFIRMAR_RESUMO)) {
			return new ComandoJogo.ConfirmarResumo(documento);
		}
		if (acao.equals(Partida.ACAO_CONFIRMAR_FEEDBACK)) {
			return new ComandoJogo.ConfirmarFeedback(documento);
		}
		if (acao.equals(Partida.ACAO_CONFIRMAR_RELATORIO_BATALHA)) {
			return new ComandoJogo.ConfirmarRelatorioBatalha(documento);
		}
		if (acao.equals(Partida.ACAO_RESOLVER_DECISAO)) {
			return new ComandoJogo.ResolverDecisao(documento);
		}
		if (acao.equals(Partida.ACAO_MOVER)) {
			return new ComandoJogo.Mover(documento);
		}
		if (acao.equals(Partida.ACAO_RASTREAR)) {
			return new ComandoJogo.Rastrear(documento);
		}
		if (acao.equals(Partida.ACAO_PASSAR)) {
			return new ComandoJogo.Passar(documento);
		}
		if (acao.equals(Partida.ACAO_USAR_CARTA_GLORIA)) {
			return new ComandoJogo.UsarCartaGloria(documento);
		}
		if (acao.equals(Partida.ACAO_APOSENTAR)) {
			return new ComandoJogo.Aposentar(documento);
		}
		if (acao.equals(Partida.ACAO_DECLARAR_VITORIA)
				|| acao.equalsIgnoreCase("DECLARAR") || acao.equalsIgnoreCase("DECLARAR_META")) {
			return new ComandoJogo.DeclararVitoria(documento);
		}
		if (acao.equals(Partida.ACAO_APLICAR_SAQUE)) {
			return new ComandoJogo.AplicarSaque(documento);
		}
		if (acao.equals(Partida.ACAO_PAGAR_PERDAO)) {
			return new ComandoJogo.PagarPerdao(documento);
		}
		if (acao.equals(Partida.ACAO_PORTO)) {
			return decodificarAcaoPorto(documento);
		}
		if (acao.equalsIgnoreCase("ENTERRAR") || acao.equals("ENTERRAR_OURO")) {
			return new ComandoJogo.EnterrarOuroDireto(documento);
		}
		return new ComandoJogo.Desconhecida(documento);
	}

	/**
	 * Devolve o mesmo documento, sem normalizar aliases nem omitir campos.
	 *
	 * @param comando intenção tipada já decodificada ou construída
	 * @return cópia defensiva do documento JSON original
	 * @throws NullPointerException se {@code comando} for {@code null}
	 */
	public static ObjetoJson codificar(ComandoJogo comando) {
		return Objects.requireNonNull(comando, "intenção é obrigatória").documento().copia();
	}

	private static ComandoJogo decodificarAcaoPorto(ObjetoJson documento) {
		String atividade = normalizar(documento.getString("atividade").orElse(""));
		String servico = normalizar(documento.getString("servico").orElse(""));
		String operacao = normalizar(documento.getString("operacao").orElse(""));

		if (atividade.equals(AcaoPorto.ATIVIDADE_VENDER)) {
			return new ComandoJogo.Vender(documento);
		}
		if (atividade.equals(AcaoPorto.ATIVIDADE_COMPRAR)) {
			// Presença de "cargas" distingue confirmar compra de apenas consultar a oferta.
			return documento.contains("cargas")
					? new ComandoJogo.Comprar(documento)
					: new ComandoJogo.ConsultarOfertaCompra(documento);
		}
		if (atividade.equals(AcaoPorto.ATIVIDADE_ESTALEIRO)) {
			if (servico.equals(AcaoPorto.SERVICO_COMPRAR_NAVIO)) {
				return new ComandoJogo.ComprarNavio(documento);
			}
			if (servico.equals(AcaoPorto.SERVICO_REPARAR)) {
				// "local" indica reparo pontual; sua ausência indica reparo completo.
				return documento.contains("local")
						? new ComandoJogo.Reparar(documento)
						: new ComandoJogo.ReparoCompleto(documento);
			}
			if (servico.equals(AcaoPorto.SERVICO_MODIFICACAO)) {
				return new ComandoJogo.ComprarModificacao(documento);
			}
			if (servico.equals(AcaoPorto.SERVICO_REATIVAR_CASCO)) {
				return new ComandoJogo.ReativarCasco(documento);
			}
			if (servico.equals(AcaoPorto.SERVICO_ARMA_ESPECIAL)) {
				return new ComandoJogo.ArmaEspecial(documento);
			}
		}
		if (atividade.equals(AcaoPorto.ATIVIDADE_RECRUTAR)) {
			if (operacao.equals(AcaoPorto.RECRUTAMENTO_TESTAR)) {
				return new ComandoJogo.RecrutarTestar(documento);
			}
			if (operacao.equals(AcaoPorto.RECRUTAMENTO_CONFIRMAR)) {
				return new ComandoJogo.RecrutarConfirmar(documento);
			}
			if (operacao.equals(AcaoPorto.RECRUTAMENTO_CANCELAR)) {
				return new ComandoJogo.RecrutarCancelar(documento);
			}
		}
		if (atividade.equals(AcaoPorto.ATIVIDADE_RUMOR)) {
			if (operacao.equals("OBTER")) {
				return new ComandoJogo.ObterRumor(documento);
			}
			if (operacao.equals("INVESTIGAR")) {
				return new ComandoJogo.InvestigarRumorNoPorto(documento);
			}
		}
		if (atividade.equals(AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR)) {
			return new ComandoJogo.InvestigarRumorDireto(documento);
		}
		if (atividade.equals(AcaoPorto.ATIVIDADE_MISSAO)) {
			if (operacao.equals("REIVINDICAR")) {
				return new ComandoJogo.ReivindicarMissao(documento);
			}
			if (operacao.equals("PROGRESSO")) {
				return new ComandoJogo.ProgressoMissao(documento);
			}
			if (operacao.equals("CONCLUIR")) {
				return new ComandoJogo.ConcluirMissao(documento);
			}
		}
		if (atividade.equals(AcaoPorto.ATIVIDADE_ESPECIALISTA)) {
			return new ComandoJogo.ContratarEspecialista(documento);
		}
		// Aliases históricos da atividade de enterrar ouro no porto.
		if (atividade.equals(AcaoPorto.ATIVIDADE_ENTERRAR_OURO) || atividade.equals("ENTERRAR")
				|| atividade.equals("ENTERRAR_OURO_NO_PORTO")) {
			return new ComandoJogo.EnterrarOuro(documento);
		}
		if (atividade.isEmpty()) {
			return new ComandoJogo.AbrirAcaoPorto(documento);
		}
		return new ComandoJogo.AcaoPortoDesconhecida(documento);
	}

	private static String normalizar(String valor) {
		return valor.trim().toUpperCase(Locale.ROOT);
	}
}
