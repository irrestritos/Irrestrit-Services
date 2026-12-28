package com.irrestritos.bloqueio

import android.app.Activity
import android.app.AlertDialog
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.*

/** Cores, medidas e peças compartilhadas pelas telas que seguem o modelo */
abstract class TelaModelo : Activity() {
    protected val corFundo = Color.parseColor("#111114")
    protected val corCartao = Color.parseColor("#1A1A1E")
    protected val corBorda = Color.parseColor("#38383E")
    protected val corTexto = Color.parseColor("#E6E1E9")
    protected val corFraca = Color.parseColor("#CAC4D0")
    protected val lilas = Color.parseColor("#C9ADFF")
    protected val roxoEscuro = Color.parseColor("#35215E")

    // Medidas tiradas do modelo (756 px de largura), proporcionais a qualquer tela
    protected fun u(v: Int) = (v * resources.displayMetrics.widthPixels / 756f).toInt()

    protected fun texto(t: String, tam: Int, cor: Int = corTexto, forte: Boolean = false) = TextView(this).apply {
        text = t; setTextColor(cor); setTextSize(TypedValue.COMPLEX_UNIT_PX, u(tam).toFloat())
        includeFontPadding = false
        if (forte) typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }

    protected fun caixa(cor: Int, raio: Int, borda: Int = corBorda) = GradientDrawable().apply {
        setColor(cor); cornerRadius = u(raio).toFloat(); setStroke(u(2), borda)
    }

    protected fun icone(res: Int, cor: Int = corTexto) = ImageView(this).apply {
        setImageResource(res); imageTintList = ColorStateList.valueOf(cor)
    }

    protected fun pos(w: Int, h: Int, topo: Int = 0, esq: Int = 0, dir: Int = 0, baixo: Int = 0) =
        LinearLayout.LayoutParams(w, h).apply { setMargins(u(esq), u(topo), u(dir), u(baixo)) }

    protected val cheio = LinearLayout.LayoutParams.MATCH_PARENT
    protected val justo = LinearLayout.LayoutParams.WRAP_CONTENT

    protected fun coluna() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    protected fun linha() = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
    protected fun cartao() = coluna().apply { background = caixa(corCartao, 22) }

    protected fun chave(marcada: Boolean) = Switch(this).apply {
        fun forma(cor: Int, borda: Int, w: Int, h: Int) = GradientDrawable().apply {
            setColor(cor); cornerRadius = u(h).toFloat(); setSize(u(w), u(h)); setStroke(u(3), borda)
        }
        fun estados(ligado: GradientDrawable, desligado: GradientDrawable) = StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_checked), ligado); addState(intArrayOf(), desligado)
        }
        trackDrawable = estados(forma(lilas, lilas, 74, 46), forma(Color.parseColor("#36343B"), Color.parseColor("#8E8A95"), 74, 46))
        thumbDrawable = estados(forma(roxoEscuro, lilas, 37, 46), forma(Color.parseColor("#8E8A95"), Color.TRANSPARENT, 37, 46))
        // bolinha redonda dentro da trilha
        thumbDrawable = android.graphics.drawable.InsetDrawable(thumbDrawable, 0, u(8), u(7), u(8))
        switchMinWidth = u(74); showText = false; background = null
        isChecked = marcada
    }
}
