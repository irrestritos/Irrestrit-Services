package com.irrestritos.bloqueio

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.widget.*

object Visual {
    fun fundo(c: Context) = Color.parseColor("#0D0D12")

    fun aplicarJanela(a: android.app.Activity) {
        a.window.decorView.setBackgroundColor(fundo(a))
        a.window.statusBarColor = fundo(a)
        a.window.navigationBarColor = fundo(a)
    }
    fun cartao(c: Context) = Color.parseColor("#1C1C24")
    fun borda(c: Context) = Color.parseColor("#2E2E38")
    fun roxo(c: Context) = Color.parseColor("#8B5CF6")
    fun texto(c: Context) = Color.parseColor("#F2F2F7")
    fun textoFraco(c: Context) = Color.parseColor("#9A9AA8")
    fun verde(c: Context) = Color.parseColor("#34D399")
    fun vermelho(c: Context) = Color.parseColor("#F87171")

    fun pillStatus(c: Context, cor: Int) = GradientDrawable().apply {
        setColor(Color.argb(40, Color.red(cor), Color.green(cor), Color.blue(cor)))
        cornerRadius = 100f
    }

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

    fun estilizarSwitch(s: Switch) {
        val c = s.context
        fun trilha(cor: Int) = GradientDrawable().apply { setColor(cor); cornerRadius = 60f }
        fun bola(cor: Int) = GradientDrawable().apply { setColor(cor); cornerRadius = 60f }
        val trilha = StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_checked), trilha(roxo(c)))
            addState(intArrayOf(), trilha(Color.parseColor("#3A3A46")))
        }
        val bolinha = StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_checked), bola(Color.parseColor("#2A1B4D")))
            addState(intArrayOf(), bola(Color.parseColor("#8A8A96")))
        }
        s.trackDrawable = trilha
        s.thumbDrawable = bolinha
        s.setTextColor(texto(c))
    }

    fun botaoRoxo(c: Context, t: String) = Button(c).apply {
        text = t; isAllCaps = false; setTextColor(Color.WHITE); textSize = 16f
        background = pill(c); setPadding(32, 28, 32, 28)
    }
}

fun TextView.comIcone(res: Int, tam: Int = 24) {
    val px = (tam * resources.displayMetrics.density).toInt()
    val d = context.getDrawable(res)?.mutate()?.apply { setBounds(0, 0, px, px) }
    compoundDrawablePadding = px / 2
    setCompoundDrawablesRelative(d, null, null, null)
}

class AdaptadorIcones(c: Context, nomes: List<String>, private val icones: List<Int>) :
    ArrayAdapter<String>(c, android.R.layout.simple_spinner_item, nomes) {
    init { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

    private fun decorar(v: android.view.View, i: Int, cor: Int?) = v.apply {
        (this as TextView).comIcone(icones[i])
        if (cor != null) setTextColor(cor)
        compoundDrawablesRelative[0]?.setTint(currentTextColor)
    }

    override fun getView(i: Int, v: android.view.View?, p: android.view.ViewGroup) =
        decorar(super.getView(i, v, p), i, Visual.texto(context))

    override fun getDropDownView(i: Int, v: android.view.View?, p: android.view.ViewGroup) =
        decorar(super.getDropDownView(i, v, p), i, null)
}
