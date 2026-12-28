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

class GestureDetailActivity : TelaModelo() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        Visual.aplicarJanela(this)
        window.statusBarColor = corFundo
        window.navigationBarColor = corFundo
        val gesto = Gesto.valueOf(intent.getStringExtra("gesto") ?: Gesto.BAIXO.name)
        var funcao = Funcao.valueOf(regras().getString(gesto.name, Funcao.BLOQUEAR.name) ?: Funcao.BLOQUEAR.name)
        val ao = gesto.nome.replaceFirstChar { it.lowercase() }
        val config = getSharedPreferences("config", MODE_PRIVATE)

        val topo = linha().apply {
            addView(icone(R.drawable.ic_voltar_fino).apply {
                setPadding(u(16), u(16), u(16), u(16)); contentDescription = "Voltar"; setOnClickListener { finish() }
            }, pos(u(72), u(72), esq = 9))
            addView(texto("Gesto: ${gesto.nome}", 35).apply { maxLines = 2 }, LinearLayout.LayoutParams(0, justo, 1f).apply { leftMargin = u(9) })
            addView(icone(R.drawable.ic_ajuda).apply {
                setPadding(u(18), u(18), u(18), u(18)); contentDescription = "Ajuda"
                setOnClickListener {
                    AlertDialog.Builder(this@GestureDetailActivity).setTitle(gesto.nome)
                        .setMessage("Escolha a ação que será feita ao $ao. Toque em Salvar para aplicar.")
                        .setPositiveButton("OK", null).show()
                }
            }, pos(u(72), u(72), dir = 20))
        }

        val cartaoGesto = cartao().apply {
            setPadding(u(22), u(28), u(22), u(40))
            addView(icone(gesto.icone), pos(u(66), u(62), esq = 3))
            addView(texto("Gesto", 27, forte = true), pos(justo, justo, topo = 33))
            addView(texto(gesto.nome, 22, corFraca), pos(justo, justo, topo = 12))
        }

        // Seletor de ação
        val iconeAcao = icone(funcao.icone)
        val nomeAcao = texto("", 24)
        val descAcao = texto("", 20, corFraca)
        val seletor = linha().apply {
            background = caixa(corCartao, 14, Color.parseColor("#5A5862"))
            minimumHeight = u(112)
            setPadding(u(18), u(16), u(20), u(16))
            addView(iconeAcao, pos(u(34), u(34)))
            addView(coluna().apply { addView(nomeAcao); addView(descAcao, pos(justo, justo, topo = 6)) },
                LinearLayout.LayoutParams(0, justo, 1f).apply { setMargins(u(12), 0, u(12), 0) })
            addView(icone(R.drawable.ic_abrir), pos(u(30), u(30)))
        }

        val rotuloConfirmar = texto("", 23)
        val confirmar = chave(confirmacoes().getBoolean(gesto.name, false))
        val salvarTexto = texto("", 23, roxoEscuro, true)

        fun mostrarAcao() {
            val verbo = if (funcao == Funcao.BLOQUEAR) "bloquear" else "executar"
            iconeAcao.setImageResource(funcao.icone)
            nomeAcao.text = funcao.nome
            descAcao.text = "${funcao.descricao} ao $ao"
            rotuloConfirmar.text = "Confirmar antes de $verbo"
            salvarTexto.text = "Salvar: ${funcao.nome}"
        }
        mostrarAcao()
        seletor.setOnClickListener {
            AlertDialog.Builder(this).setTitle("Escolher ação")
                .setAdapter(AdaptadorIcones(this, Funcao.values().map { it.nome }, Funcao.values().map { it.icone })) { _, i ->
                    funcao = Funcao.values()[i]; mostrarAcao()
                }.show()
        }

        val cartaoAcao = cartao().apply {
            setPadding(u(22), u(28), u(22), u(22))
            addView(texto("Escolher ação", 24, forte = true))
            addView(texto("Selecione a ação ao realizar o gesto", 20, corFraca), pos(justo, justo, topo = 9))
            addView(seletor, pos(cheio, justo, topo = 26))
        }

        val campoExtra = EditText(this).apply {
            hint = "Extra (se aplicável)"; setText(extras().getString(gesto.name, ""))
            setHintTextColor(corFraca); setTextColor(corTexto); setSingleLine()
            setTextSize(TypedValue.COMPLEX_UNIT_PX, u(23).toFloat())
            background = caixa(corCartao, 14, Color.parseColor("#5A5862")); setPadding(u(18), 0, u(18), 0)
        }

        val cartaoOpcoes = cartao().apply {
            setPadding(u(22), u(22), u(22), u(22))
            addView(linha().apply {
                addView(rotuloConfirmar, LinearLayout.LayoutParams(0, justo, 1f))
                addView(confirmar)
            }, pos(cheio, u(46)))
            // O tempo virado só vale para os gestos de virar a tela
            if (gesto == Gesto.BAIXO || gesto == Gesto.BAIXO2) {
                val rotulo = texto("", 23)
                fun mostrar(ms: Int) { rotulo.text = "Tempo virado antes de bloquear: ${ms / 1000.0} s" }
                mostrar(config.getInt("atraso", 800))
                addView(rotulo, pos(justo, justo, topo = 36))
                addView(SeekBar(this@GestureDetailActivity).apply {
                    min = 2; max = 30; progress = config.getInt("atraso", 800) / 100
                    progressTintList = ColorStateList.valueOf(lilas); thumbTintList = ColorStateList.valueOf(lilas)
                    progressBackgroundTintList = ColorStateList.valueOf(Color.parseColor("#6B6872"))
                    setPadding(u(11), 0, u(11), 0)
                    setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                        override fun onProgressChanged(s: SeekBar, v: Int, u: Boolean) { mostrar(v * 100) }
                        override fun onStartTrackingTouch(s: SeekBar) {}
                        override fun onStopTrackingTouch(s: SeekBar) { config.edit().putInt("atraso", s.progress * 100).apply() }
                    })
                }, pos(cheio, u(44), topo = 10))
            }
            addView(texto("Atraso / Sensibilidade", 23), pos(justo, justo, topo = 28))
            addView(campoExtra, pos(cheio, u(66), topo = 16))
        }

        val salvar = linha().apply {
            gravity = Gravity.CENTER
            background = GradientDrawable().apply { setColor(lilas); cornerRadius = u(100).toFloat() }
            addView(icone(R.drawable.ic_mais, roxoEscuro), pos(u(28), u(28), dir = 14))
            addView(salvarTexto)
            setOnClickListener {
                regras().edit().putString(gesto.name, funcao.name).apply()
                extras().edit().putString(gesto.name, campoExtra.text.toString()).apply()
                confirmacoes().edit().putBoolean(gesto.name, confirmar.isChecked).apply()
                avisarAtualizacao()
                finish()
            }
        }

        val conteudo = coluna().apply {
            addView(texto("Configurar ação do gesto", 25, forte = true), pos(justo, justo, topo = 30, esq = 22))
            addView(texto("Ação ao $ao", 20, corFraca), pos(justo, justo, topo = 8, esq = 22))
            addView(cartaoGesto, pos(cheio, justo, topo = 26, esq = 23, dir = 23))
            addView(cartaoAcao, pos(cheio, justo, topo = 25, esq = 23, dir = 23))
            addView(cartaoOpcoes, pos(cheio, justo, topo = 25, esq = 23, dir = 23, baixo = 25))
        }

        setContentView(coluna().apply {
            setBackgroundColor(corFundo); fitsSystemWindows = true
            addView(topo, pos(cheio, u(108)))
            addView(ScrollView(this@GestureDetailActivity).apply { addView(conteudo) }, LinearLayout.LayoutParams(cheio, 0, 1f))
            addView(salvar, pos(cheio, u(67), topo = 12, esq = 28, dir = 28, baixo = 28))
        })
    }
}
