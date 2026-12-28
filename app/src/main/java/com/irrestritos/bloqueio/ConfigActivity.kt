package com.irrestritos.bloqueio

import android.app.Activity
import android.content.Intent
import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.*

class ConfigActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var pontoStatus: TextView

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        window.decorView.setBackgroundColor(Visual.fundo(this))
        mostrarSenha()
    }

    override fun onResume() { super.onResume(); if (::status.isInitialized) atualizarStatus() }

    private fun mostrarSenha() {
        val logo = ImageView(this).apply {
            setImageResource(R.drawable.logo_coruja)
            layoutParams = LinearLayout.LayoutParams(340, 340).apply { gravity = Gravity.CENTER_HORIZONTAL; bottomMargin = 24 }
        }
        val campo = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            hint = "Senha"; setHintTextColor(Visual.textoFraco(this@ConfigActivity)); setTextColor(Visual.texto(this@ConfigActivity))
            background = Visual.campo(this@ConfigActivity); setPadding(40, 32, 40, 32)
        }
        val olho = Button(this).apply {
            text = "👁"; setTextColor(Visual.textoFraco(this@ConfigActivity)); background = null
            setOnClickListener {
                val visivel = campo.inputType == (InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD)
                campo.inputType = if (visivel) InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                                   else InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                campo.setSelection(campo.text.length)
            }
        }
        val linhaCampo = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; background = Visual.campo(this@ConfigActivity)
            addView(campo, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(olho)
            (campo.layoutParams as LinearLayout.LayoutParams).let { }
            campo.background = null
        }
        val aviso = TextView(this).apply { setTextColor(Visual.textoFraco(this@ConfigActivity)) }
        fun atualizarAviso() {
            val s = Senha.segundosRestantes(this)
            aviso.text = if (s > 0) "Tente novamente em ${formatar(s)}" else ""
            campo.isEnabled = s <= 0
        }
        atualizarAviso()
        val entrar = Visual.botaoRoxo(this, "Entrar").apply {
            setOnClickListener {
                if (Senha.segundosRestantes(this@ConfigActivity) > 0) { atualizarAviso(); return@setOnClickListener }
                if (Senha.conferir(this@ConfigActivity, campo.text.toString())) mostrarConfig()
                else { campo.text.clear(); atualizarAviso() }
            }
        }
        val esqueceu = TextView(this).apply {
            text = "Esqueceu a senha?"; setTextColor(Visual.roxo(this@ConfigActivity)); gravity = Gravity.CENTER
            setOnClickListener {
                AlertDialog.Builder(this@ConfigActivity).setTitle("Senha")
                    .setMessage("Não existe recuperação dentro do app, por segurança. Guarde a senha em um local confiável.")
                    .setPositiveButton("Entendi", null).show()
            }
        }
        fun espaco(h: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(0, h) }
        setContentView(ScrollView(this).apply {
            setBackgroundColor(Visual.fundo(this@ConfigActivity))
            addView(LinearLayout(this@ConfigActivity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(56, 180, 56, 56)
                addView(logo); addView(espaco(12))
                addView(Visual.titulo(this@ConfigActivity, "Irrestrit Services").apply { gravity = Gravity.CENTER_HORIZONTAL })
                addView(Visual.subtitulo(this@ConfigActivity, "Configurações protegidas").apply { gravity = Gravity.CENTER_HORIZONTAL })
                addView(espaco(56))
                addView(Visual.titulo(this@ConfigActivity, "Acesso restrito", 18f))
                addView(Visual.subtitulo(this@ConfigActivity, "Digite sua senha para acessar"))
                addView(espaco(16))
                addView(linhaCampo); addView(espaco(20))
                addView(entrar); addView(espaco(16))
                addView(esqueceu); addView(aviso)
            })
        })
    }

    private fun formatar(s: Long): String = when {
        s >= 3600 -> "${s / 3600} h"
        s >= 60 -> "${s / 60} min"
        else -> "$s s"
    }

    private fun mostrarConfig() {
        fun <T> lista(itens: List<T>) = Spinner(this).apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, itens)
        }
        val gestos = lista(Gesto.values().map { "${iconeGesto[it]}  ${it.nome}" })
        val funcoes = lista(Funcao.values().map { "${iconeFuncao[it]}  ${it.nome}" })
        val criadas = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        fun cartaoGesto(texto: String, aoClicar: () -> Unit, aoRemover: (() -> Unit)?): View {
            val linha = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL; background = Visual.card(this@ConfigActivity)
                setPadding(32, 28, 32, 28); gravity = Gravity.CENTER_VERTICAL
                (layoutParams as? LinearLayout.LayoutParams)
                setOnClickListener { aoClicar() }
            }
            linha.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(0, 0, 0, 16) }
            linha.addView(TextView(this).apply {
                text = texto; setTextColor(Visual.texto(this@ConfigActivity)); textSize = 15f
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            if (aoRemover != null) linha.addView(TextView(this).apply {
                text = "✕"; setTextColor(Visual.textoFraco(this@ConfigActivity)); textSize = 18f
                setPadding(24, 0, 0, 0)
                setOnClickListener { aoRemover() }
            })
            return linha
        }

        fun atualizar() {
            criadas.removeAllViews()
            for (g in Gesto.values()) {
                val f = regras().getString(g.name, null) ?: continue
                criadas.addView(cartaoGesto("${iconeGesto[g]}  ${g.nome} → ${Funcao.valueOf(f).nome}",
                    { startActivity(Intent(this, GestureDetailActivity::class.java).putExtra("gesto", g.name)) },
                    { regras().edit().remove(g.name).apply(); avisarAtualizacao(); atualizar() }))
            }
        }

        val tituloNovo = Visual.titulo(this, "Novo gesto", 17f)
        val campoExtra = EditText(this).apply {
            hint = "Extra (site, número ou pacote do app, se a função pedir)"
            setHintTextColor(Visual.textoFraco(this@ConfigActivity)); setTextColor(Visual.texto(this@ConfigActivity))
            background = Visual.campo(this@ConfigActivity); setPadding(32, 28, 32, 28)
        }
        gestos.background = Visual.campo(this); funcoes.background = Visual.campo(this)
        val criar = Visual.botaoRoxo(this, "+  Criar").apply {
            setOnClickListener {
                val g = Gesto.values()[gestos.selectedItemPosition]
                regras().edit().putString(g.name, Funcao.values()[funcoes.selectedItemPosition].name).apply()
                extras().edit().putString(g.name, campoExtra.text.toString()).apply()
                campoExtra.text.clear()
                avisarAtualizacao()
                atualizar()
            }
        }
        atualizar()

        status = TextView(this).apply { textSize = 14f; setTextColor(Visual.textoFraco(this@ConfigActivity)) }
        pontoStatus = TextView(this).apply { text = "●  "; textSize = 14f }
        val linhaStatus = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; addView(pontoStatus); addView(status) }

        val chave = Switch(this).apply {
            text = "Gestos ativados"; setTextColor(Visual.texto(this@ConfigActivity)); textSize = 16f
            isChecked = getSharedPreferences("config", MODE_PRIVATE).getBoolean("ativo", true)
            setOnCheckedChangeListener { _, v -> getSharedPreferences("config", MODE_PRIVATE).edit().putBoolean("ativo", v).apply() }
        }
        val sempreAtivo = Switch(this).apply {
            text = "Gestos com a tela bloqueada (gasta mais bateria)"; setTextColor(Visual.texto(this@ConfigActivity)); textSize = 14f
            isChecked = getSharedPreferences("config", MODE_PRIVATE).getBoolean("sempre_ativo", false)
            setOnCheckedChangeListener { _, v -> getSharedPreferences("config", MODE_PRIVATE).edit().putBoolean("sempre_ativo", v).apply() }
        }
        val rotulo = Visual.subtitulo(this, "")
        val p = getSharedPreferences("config", MODE_PRIVATE)
        fun mostrarAtraso(ms: Int) { rotulo.text = "Tempo virado antes de bloquear: ${ms / 1000.0} s" }
        val barra = SeekBar(this).apply {
            min = 2; max = 30
            progress = p.getInt("atraso", 800) / 100
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar, v: Int, u: Boolean) { p.edit().putInt("atraso", v * 100).apply(); mostrarAtraso(v * 100) }
                override fun onStartTrackingTouch(s: SeekBar) {}
                override fun onStopTrackingTouch(s: SeekBar) {}
            })
        }
        mostrarAtraso(p.getInt("atraso", 800))
        val botaoAcessibilidade = Button(this).apply {
            text = "🧏  Abrir Acessibilidade"; isAllCaps = false; setTextColor(Visual.texto(this@ConfigActivity))
            background = Visual.campo(this@ConfigActivity); setPadding(24, 28, 24, 28)
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        val icone = android.content.ComponentName(this, "$packageName.Icone")
        val ocultar = Switch(this).apply {
            text = "Ocultar ícone da gaveta"; setTextColor(Visual.texto(this@ConfigActivity)); textSize = 16f
            isChecked = packageManager.getComponentEnabledSetting(icone) == android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            setOnCheckedChangeListener { _, v ->
                packageManager.setComponentEnabledSetting(icone,
                    if (v) android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                    else android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DEFAULT,
                    android.content.pm.PackageManager.DONT_KILL_APP)
            }
        }
        val engrenagem = TextView(this).apply {
            text = "⚙️"; textSize = 24f; background = Visual.card(this@ConfigActivity, 100f); setPadding(20, 20, 20, 20)
            setOnClickListener { startActivity(Intent(this@ConfigActivity, PermissionsActivity::class.java)) }
        }
        val topo = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            addView(LinearLayout(this@ConfigActivity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                addView(Visual.titulo(this@ConfigActivity, "Bloqueio Virado", 22f))
                addView(linhaStatus)
            })
            addView(engrenagem)
        }
        fun cartao(vararg v: View) = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; background = Visual.card(this@ConfigActivity)
            setPadding(32, 32, 32, 32)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = 24 }
            v.forEach { addView(it) }
        }
        val tudo = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 72, 40, 40)
            addView(topo)
            addView(cartao(chave, sempreAtivo))
            addView(cartao(tituloNovo, gestos, funcoes, campoExtra, criar))
            addView(Visual.titulo(this@ConfigActivity, "Gestos ativos", 17f).apply { setPadding(8, 32, 0, 12) })
            addView(criadas)
            addView(cartao(rotulo, barra, botaoAcessibilidade, ocultar))
        }
        setContentView(ScrollView(this).apply { setBackgroundColor(Visual.fundo(this@ConfigActivity)); addView(tudo) })
        atualizarStatus()
    }

    private fun atualizarStatus() {
        val ligado = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            ?.contains("$packageName/") == true
        status.text = if (ligado) "Serviço: ativado" else "Serviço: desativado"
        pontoStatus.setTextColor(if (ligado) Visual.verde(this) else Color.parseColor("#F87171"))
    }
}
