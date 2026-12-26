package com.dsg.nexusmod.mermar.dominio.efeito;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public record ResultadoEfeitoGloria(boolean escolhaPendente, String detalhe, ObjetoJson extra) {
}
