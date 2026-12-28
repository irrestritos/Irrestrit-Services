package com.irrestritos.bloqueio

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.*

fun construirTelaSenha(c: Context, aoEntrar: () -> Unit): View {
    val logo = ImageView(c).apply {
        setImageResource(R.drawable.logo_coruja)
        layoutParams = LinearLayout.LayoutParams(220, 220).apply { gravity = Gravity.CENTER }
    }
    val titulo = TextView(c).apply {
        text = "Irrestrit Services"; textSize = 24f; setTextColor(Color.parseColor("#F2F2F5"))
        typeface = Typeface.DEFAULT_BOLD; gravity = Gravity.CENTER
    }
    val subtitulo = TextView(c).apply {
        text = "Configurações protegidas"; textSize = 15f; setTextColor(Color.parseColor("#9A9AA5")); gravity = Gravity.CENTER
    }
    val acesso = TextView(c).apply {
        text = "Acesso restrito"; textSize = 17f; setTextColor(Color.parseColor("#F2F2F5")); typeface = Typeface.DEFAULT_BOLD
    }
    val instrucao = TextView(c).apply {
        text = "Digite sua senha para acessar"; textSize = 14f; setTextColor(Color.parseColor("#9A9AA5"))
    }
    val campo = EditText(c).apply {
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        hint = "Senha"; setHintTextColor(Color.parseColor("#6B6B75")); setTextColor(Color.parseColor("#F2F2F5"))
        background = c.getDrawable(R.drawable.bg_input)
        setPadding(48, 36, 48, 36)
    }
    val aviso = TextView(c).apply { setTextColor(Color.parseColor("#E06666")); gravity = Gravity.CENTER }
    fun atualizarAviso() {
        val s = Senha.segundosRestantes(c)
        aviso.text = if (s > 0) "Tente novamente em ${formatarTempo(s)}" else ""
        campo.isEnabled = s <= 0
    }
    atualizarAviso()
    val entrar = Button(c).apply {
        text = "Entrar"; setTextColor(Color.WHITE); isAllCaps = false
        background = c.getDrawable(R.drawable.bg_botao)
        setOnClickListener {
            if (Senha.segundosRestantes(c) > 0) { atualizarAviso(); return@setOnClickListener }
            if (Senha.conferir(c, campo.text.toString())) aoEntrar()
            else { campo.text.clear(); atualizarAviso() }
        }
    }
    val esqueceu = TextView(c).apply {
        text = "Esqueceu a senha?"; setTextColor(Color.parseColor("#B9A4F7")); gravity = Gravity.CENTER
        setOnClickListener {
            AlertDialog.Builder(c).setTitle("Senha esquecida")
                .setMessage("Não existe recuperação automática. A senha só pode ser trocada por quem criou o app.")
                .setPositiveButton("Entendi", null).show()
        }
    }
    fun espaco(altura: Int) = View(c).apply { layoutParams = LinearLayout.LayoutParams(0, altura) }
    return LinearLayout(c).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(Color.parseColor("#0E0E12"))
        setPadding(56, 160, 56, 56)
        addView(espaco(40)); addView(logo); addView(espaco(24)); addView(titulo); addView(subtitulo)
        addView(espaco(48)); addView(acesso); addView(instrucao); addView(espaco(16))
        addView(campo); addView(espaco(20)); addView(entrar); addView(espaco(16)); addView(esqueceu)
        addView(espaco(16)); addView(aviso)
    }
}

fun formatarTempo(s: Long): String = when {
    s >= 3600 -> "${s / 3600} h"
    s >= 60 -> "${s / 60} min"
    else -> "$s s"
}
