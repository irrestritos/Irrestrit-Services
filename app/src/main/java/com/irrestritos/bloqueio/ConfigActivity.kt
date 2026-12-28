package com.irrestritos.bloqueio

import android.app.Activity
import android.content.Intent
import android.app.AlertDialog
import android.graphics.Color
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.TypedValue
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.*

class ConfigActivity : TelaModelo() {
    private lateinit var status: TextView
    private lateinit var pontoStatus: TextView
    private lateinit var linhaStatus: LinearLayout

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        Visual.aplicarJanela(this)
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
                setPadding(56, 260, 56, 56)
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
        window.statusBarColor = corFundo
        window.navigationBarColor = corFundo
        val config = getSharedPreferences("config", MODE_PRIVATE)
        val bordaCampo = Color.parseColor("#5A5862")

        // Campo com ícone e seta que abre a lista de opções
        fun seletor(titulo: String, nomes: List<String>, icones: List<Int>, aoEscolher: (Int) -> Unit): View {
            val img = icone(icones[0])
            val nome = texto(nomes[0], 23)
            return linha().apply {
                background = caixa(corCartao, 14, bordaCampo)
                setPadding(u(20), 0, u(20), 0)
                addView(img, pos(u(30), u(30)))
                addView(nome, LinearLayout.LayoutParams(0, justo, 1f).apply { setMargins(u(12), 0, u(12), 0) })
                addView(icone(R.drawable.ic_abrir), pos(u(30), u(30)))
                setOnClickListener {
                    AlertDialog.Builder(this@ConfigActivity).setTitle(titulo)
                        .setAdapter(AdaptadorIcones(this@ConfigActivity, nomes, icones)) { _, i ->
                            img.setImageResource(icones[i]); nome.text = nomes[i]; aoEscolher(i)
                        }.show()
                }
            }
        }

        var gesto = Gesto.values()[0]
        var funcao = Funcao.values()[0]
        val campoGesto = seletor("Gesto", Gesto.values().map { it.nome }, Gesto.values().map { it.icone }) { gesto = Gesto.values()[it] }
        val campoFuncao = seletor("Ação", Funcao.values().map { it.nome }, Funcao.values().map { it.icone }) { funcao = Funcao.values()[it] }
        val campoExtra = EditText(this).apply {
            hint = "Extra (site, número ou pacote do app, se a função pedir)"
            setHintTextColor(corFraca); setTextColor(corTexto); setSingleLine()
            setTextSize(TypedValue.COMPLEX_UNIT_PX, u(22).toFloat())
            background = caixa(corCartao, 14, bordaCampo); setPadding(u(18), 0, u(18), 0)
        }

        val criadas = coluna()
        fun atualizar() {
            criadas.removeAllViews()
            for (g in Gesto.values()) {
                val f = Funcao.valueOf(regras().getString(g.name, null) ?: continue)
                criadas.addView(linha().apply {
                    background = caixa(corCartao, 18)
                    minimumHeight = u(70)
                    setPadding(u(22), u(14), u(4), u(14))
                    setOnClickListener { startActivity(Intent(this@ConfigActivity, GestureDetailActivity::class.java).putExtra("gesto", g.name)) }
                    addView(icone(g.icone), pos(u(32), u(32)))
                    addView(texto("${g.nome} → ${f.nome}", 23), LinearLayout.LayoutParams(0, justo, 1f).apply { leftMargin = u(12) })
                    addView(texto("✕", 28).apply {
                        gravity = Gravity.CENTER; contentDescription = "Remover"
                        setOnClickListener { regras().edit().remove(g.name).apply(); avisarAtualizacao(); atualizar() }
                    }, pos(u(58), u(58)))
                }, pos(cheio, justo, baixo = 12))
            }
        }

        val criar = linha().apply {
            gravity = Gravity.CENTER
            background = GradientDrawable().apply { setColor(lilas); cornerRadius = u(100).toFloat() }
            addView(icone(R.drawable.ic_mais, roxoEscuro), pos(u(28), u(28), dir = 14))
            addView(texto("Criar", 23, roxoEscuro, true))
            setOnClickListener {
                regras().edit().putString(gesto.name, funcao.name).apply()
                extras().edit().putString(gesto.name, campoExtra.text.toString()).apply()
                campoExtra.text.clear()
                avisarAtualizacao()
                atualizar()
            }
        }
        atualizar()

        status = texto("", 21)
        pontoStatus = texto("●  ", 18)
        linhaStatus = linha().apply {
            setPadding(u(16), 0, u(17), 0)
            addView(pontoStatus); addView(status)
        }
        val engrenagem = icone(R.drawable.ic_perm_config_sistema).apply {
            contentDescription = "Permissões"
            background = caixa(corCartao, 100, bordaCampo); setPadding(u(17), u(17), u(17), u(17))
            setOnClickListener { startActivity(Intent(this@ConfigActivity, PermissionsActivity::class.java)) }
        }
        val topo = linha().apply {
            addView(coluna().apply {
                addView(texto("Bloqueio Virado", 36, forte = true))
                addView(linhaStatus, pos(justo, u(40), topo = 16))
            }, LinearLayout.LayoutParams(0, justo, 1f))
            addView(engrenagem, pos(u(66), u(66)))
        }

        // Linha com título, descrição opcional e chave à direita
        fun opcao(titulo: View, descricao: String?, marcada: Boolean, aoMudar: (Boolean) -> Unit) = linha().apply {
            addView(coluna().apply {
                addView(titulo)
                if (descricao != null) addView(texto(descricao, 20, corFraca), pos(justo, justo, topo = 7))
            }, LinearLayout.LayoutParams(0, justo, 1f).apply { rightMargin = u(16) })
            addView(chave(marcada).apply { setOnCheckedChangeListener { _, v -> aoMudar(v) } })
        }

        val cartaoAtivar = coluna().apply {
            background = caixa(corCartao, 22); setPadding(u(22), u(24), u(22), u(24))
            addView(opcao(texto("Gestos ativados", 26, forte = true), "Executar ações ao mover o aparelho",
                config.getBoolean("ativo", true)) { config.edit().putBoolean("ativo", it).apply() })
        }

        val cartaoNovo = coluna().apply {
            background = caixa(corCartao, 22); setPadding(u(22), u(26), u(22), u(22))
            addView(texto("Novo gesto", 23, forte = true))
            addView(campoGesto, pos(cheio, u(66), topo = 18))
            addView(campoFuncao, pos(cheio, u(66), topo = 17))
            addView(campoExtra, pos(cheio, u(66), topo = 17))
            addView(criar, pos(cheio, u(55), topo = 17))
        }

        val rotulo = texto("", 23, corFraca)
        fun mostrarAtraso(ms: Int) { rotulo.text = "Tempo virado antes de bloquear: ${ms / 1000.0} s" }
        mostrarAtraso(config.getInt("atraso", 800))
        val barra = SeekBar(this).apply {
            min = 2; max = 30; progress = config.getInt("atraso", 800) / 100
            progressTintList = ColorStateList.valueOf(lilas); thumbTintList = ColorStateList.valueOf(lilas)
            progressBackgroundTintList = ColorStateList.valueOf(Color.parseColor("#6B6872"))
            setPadding(u(11), 0, u(11), 0)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar, v: Int, user: Boolean) { config.edit().putInt("atraso", v * 100).apply(); mostrarAtraso(v * 100) }
                override fun onStartTrackingTouch(s: SeekBar) {}
                override fun onStopTrackingTouch(s: SeekBar) {}
            })
        }
        val acessibilidade = linha().apply {
            gravity = Gravity.CENTER
            background = caixa(corCartao, 100, bordaCampo)
            addView(icone(R.drawable.ic_perm_acessibilidade), pos(u(30), u(30), dir = 12))
            addView(texto("Abrir Acessibilidade", 23))
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        val atalho = android.content.ComponentName(this, "$packageName.Icone")
        val oculto = packageManager.getComponentEnabledSetting(atalho) == PackageManager.COMPONENT_ENABLED_STATE_DISABLED

        val cartaoAjustes = coluna().apply {
            background = caixa(corCartao, 22); setPadding(u(22), u(24), u(22), u(18))
            addView(rotulo)
            addView(barra, pos(cheio, u(44), topo = 10))
            addView(acessibilidade, pos(cheio, u(55), topo = 9))
            addView(opcao(texto("Ocultar ícone da gaveta", 23), null, oculto) {
                packageManager.setComponentEnabledSetting(atalho,
                    if (it) PackageManager.COMPONENT_ENABLED_STATE_DISABLED else PackageManager.COMPONENT_ENABLED_STATE_DEFAULT,
                    PackageManager.DONT_KILL_APP)
            }, pos(cheio, justo, topo = 14))
            addView(opcao(texto("Gestos com a tela bloqueada", 23), "Gasta mais bateria",
                config.getBoolean("sempre_ativo", false)) { config.edit().putBoolean("sempre_ativo", it).apply() },
                pos(cheio, justo, topo = 18))
        }

        val tudo = coluna().apply {
            setPadding(u(22), u(10), u(22), u(22))
            addView(topo)
            addView(cartaoAtivar, pos(cheio, justo, topo = 23))
            addView(cartaoNovo, pos(cheio, justo, topo = 23))
            addView(texto("Gestos ativos", 23, forte = true), pos(justo, justo, topo = 24))
            addView(texto("Toque em um gesto para ajustar", 20, corFraca), pos(justo, justo, topo = 7, baixo = 12))
            addView(criadas)
            addView(cartaoAjustes, pos(cheio, justo, topo = 10))
        }
        setContentView(ScrollView(this).apply { setBackgroundColor(corFundo); fitsSystemWindows = true; addView(tudo) })
        atualizarStatus()
    }

    private fun atualizarStatus() {
        val ligado = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            ?.contains("$packageName/") == true
        val cor = if (ligado) Visual.verde(this) else Visual.vermelho(this)
        status.text = if (ligado) "Serviço: ativado" else "Serviço: desativado"
        status.setTextColor(cor)
        pontoStatus.setTextColor(cor)
        linhaStatus.background = Visual.pillStatus(this, cor)
    }
}
