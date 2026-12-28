package com.irrestritos.bloqueio

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.widget.*

object Visual {
    fun fundo(c: Context) = Color.parseColor("#0D0D12")
    fun cartao(c: Context) = Color.parseColor("#1C1C24")
    fun borda(c: Context) = Color.parseColor("#2E2E38")
    fun roxo(c: Context) = Color.parseColor("#8B5CF6")
    fun texto(c: Context) = Color.parseColor("#F2F2F7")
    fun textoFraco(c: Context) = Color.parseColor("#9A9AA8")
    fun verde(c: Context) = Color.parseColor("#34D399")

    fun card(c: Context, raio: Float = 22f) = GradientDrawable().apply {
        setColor(cartao(c)); cornerRadius = raio; setStroke(2, borda(c))
    }

    fun pill(c: Context) = GradientDrawable().apply { setColor(roxo(c)); cornerRadius = 100f }

    fun campo(c: Context) = GradientDrawable().apply {
        setColor(cartao(c)); cornerRadius = 18f; setStroke(2, borda(c))
    }

    fun titulo(c: Context, t: String, tam: Float = 24f) = TextView(c).apply {
        text = t; textSize = tam; setTextColor(texto(c)); setTypeface(typeface, android.graphics.Typeface.BOLD)
    }

    fun subtitulo(c: Context, t: String) = TextView(c).apply {
        text = t; textSize = 14f; setTextColor(textoFraco(c))
    }

    fun botaoRoxo(c: Context, t: String) = Button(c).apply {
        text = t; isAllCaps = false; setTextColor(Color.WHITE); textSize = 16f
        background = pill(c); setPadding(32, 28, 32, 28)
    }
}

val iconeGesto = mapOf(
    Gesto.BAIXO to "📱⬇", Gesto.BAIXO2 to "📱⬇²", Gesto.HORIZONTAL to "📲", Gesto.MESA to "🖐️",
    Gesto.LATERAL to "〰️", Gesto.LATERAL2 to "〰️²", Gesto.VERTICAL to "↕️", Gesto.PUNHO to "🌀",
    Gesto.VOLANTE to "🎡", Gesto.FRENTE2 to "➡️➡️", Gesto.INCLINAR_LR to "↔️", Gesto.INCLINAR_FB to "↕️",
    Gesto.CIRCULO to "⭕", Gesto.COSTAS to "✊", Gesto.LATERAL_TOQUE to "👉", Gesto.COBRIR2 to "🤚",
    Gesto.OUVIDO to "👂", Gesto.BOLSO to "👖"
)

val iconeFuncao = mapOf(
    Funcao.VOL_MAIS to "🔊", Funcao.VOL_MENOS to "🔉", Funcao.BARRA to "🎚️", Funcao.VOL_TOQUE to "🔔",
    Funcao.VOL_ALARME to "⏰", Funcao.SILENCIAR to "🔇", Funcao.VIBRAR to "📳", Funcao.NAO_PERTURBE to "🌙",
    Funcao.TOCAR to "⏯️", Funcao.PROXIMA to "⏭️", Funcao.ANTERIOR to "⏮️", Funcao.LIGAR_TELA to "💡",
    Funcao.BLOQUEAR to "🔒", Funcao.BRILHO_MAIS to "🔆", Funcao.BRILHO_MENOS to "🔅", Funcao.BRILHO_AUTO to "🌗",
    Funcao.ROTACAO to "🔄", Funcao.MANTER_ACESA to "📟", Funcao.CAPTURA to "📸", Funcao.FILTRO_ESCURO to "🕶️",
    Funcao.LANTERNA to "🔦", Funcao.ABRIR_APP to "📂", Funcao.ABRIR_SITE to "🌐", Funcao.LIGAR_CONTATO to "📞",
    Funcao.ASSISTENTE to "🎙️", Funcao.ALARME to "⏰", Funcao.TIMER to "⏱️", Funcao.VOLTAR to "⬅️",
    Funcao.INICIO to "🏠", Funcao.RECENTES to "🗂️", Funcao.NOTIFICACOES to "🔔", Funcao.AJUSTES to "⚙️",
    Funcao.DESLIGAR to "⏻", Funcao.ATENDER to "☎️", Funcao.ENCERRAR to "🔴", Funcao.SILENCIAR_TOQUE to "🔕",
    Funcao.HORA to "🕐", Funcao.BATERIA to "🔋", Funcao.GRAVAR to "🎙️", Funcao.SALVAR_LOCAL to "📍",
    Funcao.ENVIAR_LOCAL_SMS to "✉️", Funcao.SOCORRO to "🆘", Funcao.WIFI_PAINEL to "📶", Funcao.BLUETOOTH_PAINEL to "🔵"
)
