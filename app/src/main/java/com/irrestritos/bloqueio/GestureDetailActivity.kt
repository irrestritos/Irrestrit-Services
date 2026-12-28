package com.irrestritos.bloqueio

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.*

class GestureDetailActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val gesto = Gesto.valueOf(intent.getStringExtra("gesto") ?: Gesto.BAIXO.name)
        val funcaoAtual = Funcao.valueOf(regras().getString(gesto.name, Funcao.BLOQUEAR.name) ?: Funcao.BLOQUEAR.name)

        val voltar = TextView(this).apply { text = "←"; textSize = 26f; setTextColor(Visual.texto(this@GestureDetailActivity)); setOnClickListener { finish() } }
        val titulo = Visual.titulo(this, "Gesto: ${gesto.nome}", 19f)
        val topo = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            addView(voltar); addView(titulo)
        }

        val cartaoGesto = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; background = Visual.card(this@GestureDetailActivity); setPadding(32, 32, 32, 32)
            addView(TextView(this@GestureDetailActivity).apply { text = iconeGesto[gesto]; textSize = 28f })
            addView(Visual.titulo(this@GestureDetailActivity, "Gesto", 15f).apply { setPadding(0, 16, 0, 0) })
            addView(Visual.subtitulo(this@GestureDetailActivity, gesto.nome))
        }

        val tituloAcao = Visual.titulo(this, "Escolher ação", 15f)
        val subAcao = Visual.subtitulo(this, "Selecione a ação ao realizar o gesto")
        val spinner = Spinner(this).apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, Funcao.values().map { "${iconeFuncao[it]}  ${it.nome}" })
            setSelection(funcaoAtual.ordinal)
            background = Visual.campo(this@GestureDetailActivity)
        }
        val campoExtra = EditText(this).apply {
            hint = "Extra (se aplicável)"; setText(extras().getString(gesto.name, ""))
            setHintTextColor(Visual.textoFraco(this@GestureDetailActivity)); setTextColor(Visual.texto(this@GestureDetailActivity))
            background = Visual.campo(this@GestureDetailActivity); setPadding(32, 28, 32, 28)
        }

        val salvar = Visual.botaoRoxo(this, "💾  Salvar").apply {
            setOnClickListener {
                val f = Funcao.values()[spinner.selectedItemPosition]
                regras().edit().putString(gesto.name, f.name).apply()
                extras().edit().putString(gesto.name, campoExtra.text.toString()).apply()
                avisarAtualizacao()
                finish()
            }
        }

        fun espaco(h: Int) = android.view.View(this).apply { layoutParams = LinearLayout.LayoutParams(0, h) }
        setContentView(ScrollView(this).apply {
            setBackgroundColor(Visual.fundo(this@GestureDetailActivity))
            addView(LinearLayout(this@GestureDetailActivity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(40, 72, 40, 40)
                addView(topo); addView(espaco(24))
                addView(cartaoGesto); addView(espaco(24))
                addView(LinearLayout(this@GestureDetailActivity).apply {
                    orientation = LinearLayout.VERTICAL; background = Visual.card(this@GestureDetailActivity); setPadding(32, 32, 32, 32)
                    addView(tituloAcao); addView(subAcao); addView(espaco(12)); addView(spinner); addView(espaco(16)); addView(campoExtra)
                })
                addView(espaco(32)); addView(salvar)
            })
        })
    }
}
