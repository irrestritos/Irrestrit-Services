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
        Gesto.BAIXO -> R.drawable.ic_gesto_baixo
        Gesto.BAIXO2 -> R.drawable.ic_gesto_baixo2
        Gesto.HORIZONTAL -> R.drawable.ic_gesto_horizontal
        Gesto.MESA -> R.drawable.ic_gesto_mesa
        Gesto.LATERAL -> R.drawable.ic_gesto_lateral
        Gesto.LATERAL2 -> R.drawable.ic_gesto_lateral2
        Gesto.VERTICAL -> R.drawable.ic_gesto_vertical
        Gesto.PUNHO -> R.drawable.ic_gesto_punho
        Gesto.VOLANTE -> R.drawable.ic_gesto_volante
        Gesto.FRENTE2 -> R.drawable.ic_gesto_frente2
        Gesto.INCLINAR_LR -> R.drawable.ic_gesto_inclinar_lr
        Gesto.INCLINAR_FB -> R.drawable.ic_gesto_inclinar_fb
        Gesto.CIRCULO -> R.drawable.ic_gesto_circulo
        Gesto.COSTAS -> R.drawable.ic_gesto_costas
        Gesto.LATERAL_TOQUE -> R.drawable.ic_gesto_lateral_toque
        Gesto.COBRIR2 -> R.drawable.ic_gesto_cobrir2
        Gesto.OUVIDO -> R.drawable.ic_gesto_ouvido
        Gesto.BOLSO -> R.drawable.ic_gesto_bolso
    }

val Funcao.icone: Int
    get() = when (this) {
        Funcao.VOL_MAIS -> R.drawable.ic_funcao_vol_mais
        Funcao.VOL_MENOS -> R.drawable.ic_funcao_vol_menos
        Funcao.BARRA -> R.drawable.ic_funcao_barra
        Funcao.VOL_TOQUE -> R.drawable.ic_funcao_vol_toque
        Funcao.VOL_ALARME -> R.drawable.ic_funcao_vol_alarme
        Funcao.SILENCIAR -> R.drawable.ic_funcao_silenciar
        Funcao.VIBRAR -> R.drawable.ic_funcao_vibrar
        Funcao.NAO_PERTURBE -> R.drawable.ic_funcao_nao_perturbe
        Funcao.TOCAR -> R.drawable.ic_funcao_tocar
        Funcao.PROXIMA -> R.drawable.ic_funcao_proxima
        Funcao.ANTERIOR -> R.drawable.ic_funcao_anterior
        Funcao.LIGAR_TELA -> R.drawable.ic_funcao_ligar_tela
        Funcao.BLOQUEAR -> R.drawable.ic_funcao_bloquear
        Funcao.BRILHO_MAIS -> R.drawable.ic_funcao_brilho_mais
        Funcao.BRILHO_MENOS -> R.drawable.ic_funcao_brilho_menos
        Funcao.BRILHO_AUTO -> R.drawable.ic_funcao_brilho_auto
        Funcao.ROTACAO -> R.drawable.ic_funcao_rotacao
        Funcao.MANTER_ACESA -> R.drawable.ic_funcao_manter_acesa
        Funcao.CAPTURA -> R.drawable.ic_funcao_captura
        Funcao.FILTRO_ESCURO -> R.drawable.ic_funcao_filtro_escuro
        Funcao.LANTERNA -> R.drawable.ic_funcao_lanterna
        Funcao.ABRIR_APP -> R.drawable.ic_funcao_abrir_app
        Funcao.ABRIR_SITE -> R.drawable.ic_funcao_abrir_site
        Funcao.LIGAR_CONTATO -> R.drawable.ic_funcao_ligar_contato
        Funcao.ASSISTENTE -> R.drawable.ic_funcao_assistente
        Funcao.ALARME -> R.drawable.ic_funcao_alarme
        Funcao.TIMER -> R.drawable.ic_funcao_timer
        Funcao.VOLTAR -> R.drawable.ic_funcao_voltar
        Funcao.INICIO -> R.drawable.ic_funcao_inicio
        Funcao.RECENTES -> R.drawable.ic_funcao_recentes
        Funcao.NOTIFICACOES -> R.drawable.ic_funcao_notificacoes
        Funcao.AJUSTES -> R.drawable.ic_funcao_ajustes
        Funcao.DESLIGAR -> R.drawable.ic_funcao_desligar
        Funcao.ATENDER -> R.drawable.ic_funcao_atender
        Funcao.ENCERRAR -> R.drawable.ic_funcao_encerrar
        Funcao.SILENCIAR_TOQUE -> R.drawable.ic_funcao_silenciar_toque
        Funcao.HORA -> R.drawable.ic_funcao_hora
        Funcao.BATERIA -> R.drawable.ic_funcao_bateria
        Funcao.GRAVAR -> R.drawable.ic_funcao_gravar
        Funcao.SALVAR_LOCAL -> R.drawable.ic_funcao_salvar_local
        Funcao.ENVIAR_LOCAL_SMS -> R.drawable.ic_funcao_enviar_local_sms
        Funcao.SOCORRO -> R.drawable.ic_funcao_socorro
        Funcao.WIFI_PAINEL -> R.drawable.ic_funcao_wifi_painel
        Funcao.BLUETOOTH_PAINEL -> R.drawable.ic_funcao_bluetooth_painel
    }

fun Context.confirmacoes() = getSharedPreferences("confirmar", Context.MODE_PRIVATE)

fun Context.regras() = getSharedPreferences("regras", Context.MODE_PRIVATE)
fun Context.extras() = getSharedPreferences("extras", Context.MODE_PRIVATE)

val Funcao.descricao: String
    get() = when (this) {
        Funcao.VOL_MAIS -> "Aumenta o volume da mídia"
        Funcao.VOL_MENOS -> "Baixa o volume da mídia"
        Funcao.BARRA -> "Mostra a barra de volume"
        Funcao.VOL_TOQUE -> "Abre o ajuste do volume do toque"
        Funcao.VOL_ALARME -> "Abre o ajuste do volume do alarme"
        Funcao.SILENCIAR -> "Coloca o aparelho no silencioso"
        Funcao.VIBRAR -> "Coloca o aparelho para vibrar"
        Funcao.NAO_PERTURBE -> "Liga ou desliga o Não perturbe"
        Funcao.TOCAR -> "Toca ou pausa a mídia"
        Funcao.PROXIMA -> "Pula para a próxima música"
        Funcao.ANTERIOR -> "Volta para a música anterior"
        Funcao.LIGAR_TELA -> "Liga a tela do dispositivo"
        Funcao.BLOQUEAR -> "Bloqueia a tela do dispositivo imediatamente"
        Funcao.BRILHO_MAIS -> "Aumenta o brilho da tela"
        Funcao.BRILHO_MENOS -> "Diminui o brilho da tela"
        Funcao.BRILHO_AUTO -> "Liga ou desliga o brilho automático"
        Funcao.ROTACAO -> "Liga ou desliga a rotação automática"
        Funcao.MANTER_ACESA -> "Mantém a tela acesa"
        Funcao.CAPTURA -> "Faz uma captura de tela"
        Funcao.FILTRO_ESCURO -> "Liga ou desliga o filtro escuro"
        Funcao.LANTERNA -> "Liga ou desliga a lanterna"
        Funcao.ABRIR_APP -> "Abre o app informado"
        Funcao.ABRIR_SITE -> "Abre o site informado"
        Funcao.LIGAR_CONTATO -> "Liga para o número informado"
        Funcao.ASSISTENTE -> "Abre o assistente de voz"
        Funcao.ALARME -> "Cria um alarme"
        Funcao.TIMER -> "Cria um timer"
        Funcao.VOLTAR -> "Volta para a tela anterior"
        Funcao.INICIO -> "Vai para a tela inicial"
        Funcao.RECENTES -> "Mostra os apps recentes"
        Funcao.NOTIFICACOES -> "Abre as notificações"
        Funcao.AJUSTES -> "Abre os ajustes rápidos"
        Funcao.DESLIGAR -> "Abre o menu de desligar"
        Funcao.ATENDER -> "Atende a chamada"
        Funcao.ENCERRAR -> "Recusa ou encerra a chamada"
        Funcao.SILENCIAR_TOQUE -> "Silencia o toque da chamada"
        Funcao.HORA -> "Fala a hora atual"
        Funcao.BATERIA -> "Fala o nível da bateria"
        Funcao.GRAVAR -> "Inicia ou para a gravação de áudio"
        Funcao.SALVAR_LOCAL -> "Salva a localização atual"
        Funcao.ENVIAR_LOCAL_SMS -> "Envia a localização por SMS"
        Funcao.SOCORRO -> "Toca um som de socorro"
        Funcao.WIFI_PAINEL -> "Abre o painel de Wi-Fi"
        Funcao.BLUETOOTH_PAINEL -> "Abre os ajustes de Bluetooth"
    }
