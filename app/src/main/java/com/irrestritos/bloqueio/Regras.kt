package com.irrestritos.bloqueio

import android.content.Context
import android.content.Intent

enum class Gesto(val nome: String, val extra: String? = null) {
    BAIXO("Virar a tela para baixo"),
    BAIXO2("Virar duas vezes"),
    HORIZONTAL("Colocar na horizontal"),
    MESA("Deixar sobre a mesa ou pegar"),
    LATERAL("Agitar lateralmente"),
    LATERAL2("Agitar duas vezes"),
    VERTICAL("Sacudir para cima e para baixo"),
    PUNHO("Girar o punho"),
    VOLANTE("Girar como um volante e voltar"),
    FRENTE2("Dois movimentos rápidos para frente"),
    INCLINAR_LR("Inclinar para a esquerda ou direita e voltar"),
    INCLINAR_FB("Inclinar para frente ou para trás e voltar"),
    CIRCULO("Desenhar um círculo no ar"),
    COSTAS("Dois ou três toques nas costas"),
    LATERAL_TOQUE("Toque na lateral"),
    COBRIR2("Cobrir o sensor duas vezes"),
    OUVIDO("Levar ao ouvido"),
    BOLSO("Colocar no bolso ou tirar")
}

enum class Funcao(val nome: String, val pedeExtra: String? = null) {
    VOL_MAIS("Aumentar volume (mídia)"), VOL_MENOS("Baixar volume (mídia)"), BARRA("Abrir a barra de volume"),
    VOL_TOQUE("Ajustar volume do toque"), VOL_ALARME("Ajustar volume do alarme"),
    SILENCIAR("Silenciar"), VIBRAR("Modo vibrar"), NAO_PERTURBE("Ativar/desativar Não perturbe"),
    TOCAR("Tocar ou pausar"), PROXIMA("Próxima música"), ANTERIOR("Música anterior"),
    LIGAR_TELA("Ligar a tela"), BLOQUEAR("Bloquear a tela"),
    BRILHO_MAIS("Aumentar brilho"), BRILHO_MENOS("Diminuir brilho"), BRILHO_AUTO("Ligar/desligar brilho automático"),
    ROTACAO("Ligar/desligar rotação automática"), MANTER_ACESA("Manter a tela acesa"),
    CAPTURA("Captura de tela"), FILTRO_ESCURO("Filtro escuro sobre a tela"),
    LANTERNA("Ligar ou desligar a lanterna"),
    ABRIR_APP("Abrir um app", "Pacote do app (ex: com.whatsapp)"),
    ABRIR_SITE("Abrir um site", "Endereço do site"),
    LIGAR_CONTATO("Ligar para um contato", "Número do telefone"),
    ASSISTENTE("Abrir o assistente de voz"), ALARME("Criar alarme (minutos à frente)", "Minutos até o alarme"),
    TIMER("Criar timer (segundos)", "Duração em segundos"),
    VOLTAR("Voltar"), INICIO("Início"), RECENTES("Apps recentes"),
    NOTIFICACOES("Abrir notificações"), AJUSTES("Ajustes rápidos"), DESLIGAR("Menu de desligar"),
    ATENDER("Atender chamada"), ENCERRAR("Recusar/encerrar chamada"), SILENCIAR_TOQUE("Silenciar o toque da chamada"),
    HORA("Falar a hora"), BATERIA("Falar a bateria"),
    GRAVAR("Iniciar/parar gravação de áudio"), SALVAR_LOCAL("Salvar localização atual"),
    ENVIAR_LOCAL_SMS("Enviar localização por SMS", "Número do telefone"), SOCORRO("Disparar som de socorro"),
    WIFI_PAINEL("Abrir painel de Wi-Fi"), BLUETOOTH_PAINEL("Abrir painel de Bluetooth")
}

val Gesto.sensoresUsados: Set<Int>
    get() = when (this) {
        Gesto.PUNHO, Gesto.VOLANTE -> setOf(android.hardware.Sensor.TYPE_GYROSCOPE)
        Gesto.COBRIR2, Gesto.OUVIDO -> setOf(android.hardware.Sensor.TYPE_PROXIMITY)
        Gesto.BOLSO -> setOf(android.hardware.Sensor.TYPE_PROXIMITY, android.hardware.Sensor.TYPE_LIGHT)
        else -> setOf(android.hardware.Sensor.TYPE_ACCELEROMETER)
    }

const val ACAO_ATUALIZAR = "com.irrestritos.bloqueio.ATUALIZAR_SENSORES"

fun Context.avisarAtualizacao() = sendBroadcast(Intent(ACAO_ATUALIZAR).setPackage(packageName))

val Gesto.icone: Int
    get() = when (this) {
        Gesto.BAIXO, Gesto.BAIXO2, Gesto.HORIZONTAL, Gesto.MESA -> R.drawable.ic_rotacao
        Gesto.LATERAL, Gesto.LATERAL2, Gesto.VERTICAL, Gesto.FRENTE2 -> R.drawable.ic_sacudir
        Gesto.PUNHO, Gesto.VOLANTE -> R.drawable.ic_girar
        Gesto.INCLINAR_LR, Gesto.INCLINAR_FB, Gesto.CIRCULO -> R.drawable.ic_inclinar
        Gesto.COSTAS, Gesto.LATERAL_TOQUE -> R.drawable.ic_toque
        Gesto.COBRIR2, Gesto.OUVIDO, Gesto.BOLSO -> R.drawable.ic_proximidade
    }

val Funcao.icone: Int
    get() = when (this) {
        Funcao.VOL_MAIS, Funcao.VOL_MENOS, Funcao.BARRA, Funcao.VOL_TOQUE, Funcao.VOL_ALARME,
        Funcao.SILENCIAR, Funcao.VIBRAR, Funcao.NAO_PERTURBE, Funcao.TOCAR, Funcao.PROXIMA,
        Funcao.ANTERIOR, Funcao.SILENCIAR_TOQUE -> R.drawable.ic_som
        Funcao.LIGAR_TELA, Funcao.BLOQUEAR, Funcao.BRILHO_MAIS, Funcao.BRILHO_MENOS, Funcao.BRILHO_AUTO,
        Funcao.ROTACAO, Funcao.MANTER_ACESA, Funcao.CAPTURA, Funcao.FILTRO_ESCURO -> R.drawable.ic_tela
        Funcao.LANTERNA -> R.drawable.ic_lampada
        Funcao.ABRIR_APP, Funcao.ABRIR_SITE, Funcao.LIGAR_CONTATO, Funcao.ASSISTENTE,
        Funcao.ALARME, Funcao.TIMER -> R.drawable.ic_atalho
        Funcao.VOLTAR, Funcao.INICIO, Funcao.RECENTES, Funcao.NOTIFICACOES,
        Funcao.AJUSTES, Funcao.DESLIGAR -> R.drawable.ic_navegacao
        Funcao.ATENDER, Funcao.ENCERRAR -> R.drawable.ic_chamada
        else -> R.drawable.ic_utilidade
    }

fun Context.confirmacoes() = getSharedPreferences("confirmar", Context.MODE_PRIVATE)

fun Context.regras() = getSharedPreferences("regras", Context.MODE_PRIVATE)
fun Context.extras() = getSharedPreferences("extras", Context.MODE_PRIVATE)
