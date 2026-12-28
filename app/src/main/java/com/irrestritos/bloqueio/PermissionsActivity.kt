package com.irrestritos.bloqueio

import android.app.Activity
import android.app.AlertDialog
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.widget.*

private enum class Tipo { ADMIN, ESPECIAL, RUNTIME, ADB }

private class Item(val icone: Int, val titulo: String, val secao: String, val tipo: Tipo,
                    val permissoes: Array<String> = arrayOf(), val acao: (PermissionsActivity) -> Unit = {})

class PermissionsActivity : Activity() {
    private lateinit var dpm: DevicePolicyManager
    private lateinit var admin: ComponentName
    private lateinit var caixa: LinearLayout
    private val itens = mutableListOf<Item>()

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        Visual.aplicarJanela(this)
        dpm = getSystemService(DevicePolicyManager::class.java)
        admin = ComponentName(this, AdminReceiver::class.java)
        montarLista()
        val voltar = TextView(this).apply { text = "←"; textSize = 26f; setTextColor(Visual.texto(this@PermissionsActivity)); setOnClickListener { finish() } }
        val cabecalho = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(LinearLayout(this@PermissionsActivity).apply {
                orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
                addView(voltar)
                addView(Visual.titulo(this@PermissionsActivity, "Permissões e Segurança", 20f))
            })
            addView(Visual.subtitulo(this@PermissionsActivity, "Gerencie permissões e comportamento do app"))
        }
        caixa = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        setContentView(ScrollView(this).apply {
            setBackgroundColor(Visual.fundo(this@PermissionsActivity))
            addView(LinearLayout(this@PermissionsActivity).apply {
                orientation = LinearLayout.VERTICAL; setPadding(40, 160, 40, 40)
                addView(cabecalho); addView(caixa)
            })
        })
        redesenhar()
    }

    override fun onResume() { super.onResume(); if (::caixa.isInitialized) redesenhar() }
    override fun onRequestPermissionsResult(c: Int, p: Array<out String>, r: IntArray) { redesenhar() }
    private fun admAtivo() = dpm.isAdminActive(admin)

    private fun pedirSenhaEntao(acao: () -> Unit) {
        val campo = EditText(this).apply { inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD }
        AlertDialog.Builder(this).setTitle("Digite a senha").setView(campo)
            .setPositiveButton("OK") { _, _ ->
                if (Senha.conferir(this, campo.text.toString())) acao()
                else Toast.makeText(this, "Senha incorreta", Toast.LENGTH_SHORT).show()
                redesenhar()
            }.setNegativeButton("Cancelar", null).show()
    }

    private fun montarLista() {
        val s1 = "Proteção & Sistema"; val s2 = "Permissões de Hardware & Mídia"; val s3 = "Avançado"
        itens.add(Item(R.drawable.ic_perm_forcar_parada, "Bloquear Forçar Parada", s1, Tipo.ADMIN))
        itens.add(Item(R.drawable.ic_perm_desinstalar, "Bloquear Desinstalar", s1, Tipo.ADMIN))
        itens.add(Item(R.drawable.ic_perm_acessibilidade, "Acessibilidade", s1, Tipo.ESPECIAL) { it.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) })
        itens.add(Item(R.drawable.ic_perm_sobrepor, "Aparecer sobre outros apps", s1, Tipo.ESPECIAL) {
            it.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${it.packageName}")))
        })
        itens.add(Item(R.drawable.ic_perm_nao_perturbe, "Acesso ao Não perturbe", s1, Tipo.ESPECIAL) { it.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)) })
        itens.add(Item(R.drawable.ic_perm_config_sistema, "Modificar configurações do sistema", s1, Tipo.ESPECIAL) {
            it.startActivity(Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:${it.packageName}")))
        })
        itens.add(Item(R.drawable.ic_perm_bateria, "Ignorar otimização de bateria", s1, Tipo.ESPECIAL) { it.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) })
        if (Build.VERSION.SDK_INT >= 31)
            itens.add(Item(R.drawable.ic_perm_alarmes, "Alarmes e lembretes exatos", s1, Tipo.ESPECIAL) { it.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${it.packageName}"))) })
        if (Build.VERSION.SDK_INT >= 33)
            itens.add(Item(R.drawable.ic_perm_notificacoes, "Notificações", s2, Tipo.RUNTIME, arrayOf(android.Manifest.permission.POST_NOTIFICATIONS)))
        itens.add(Item(R.drawable.ic_perm_microfone, "Microfone", s2, Tipo.RUNTIME, arrayOf(android.Manifest.permission.RECORD_AUDIO)))
        itens.add(Item(R.drawable.ic_perm_localizacao, "Localização", s2, Tipo.RUNTIME, arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION)))
        itens.add(Item(R.drawable.ic_perm_sms, "SMS", s2, Tipo.RUNTIME, arrayOf(android.Manifest.permission.SEND_SMS)))
        itens.add(Item(R.drawable.ic_perm_telefone, "Telefone", s2, Tipo.RUNTIME, arrayOf(android.Manifest.permission.READ_PHONE_STATE, android.Manifest.permission.CALL_PHONE)))
        itens.add(Item(R.drawable.ic_perm_contatos, "Contatos", s2, Tipo.RUNTIME, arrayOf(android.Manifest.permission.READ_CONTACTS)))
        if (Build.VERSION.SDK_INT >= 31)
            itens.add(Item(R.drawable.ic_perm_bluetooth, "Bluetooth", s2, Tipo.RUNTIME, arrayOf(android.Manifest.permission.BLUETOOTH_CONNECT)))
        itens.add(Item(R.drawable.ic_perm_adb, "Alterar configurações seguras (ADB)", s3, Tipo.ADB))
    }

    private fun concedida(p: Array<String>) = p.all { checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }

    private fun redesenhar() {
        caixa.removeAllViews()
        var secaoAtual = ""
        for (item in itens) {
            if (item.secao != secaoAtual) {
                secaoAtual = item.secao
                caixa.addView(Visual.titulo(this, secaoAtual, 15f).apply { setPadding(8, 36, 0, 12) })
            }
            val linha = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL; background = Visual.card(this@PermissionsActivity)
                setPadding(28, 24, 28, 24); gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { bottomMargin = 14 }
            }
            linha.addView(ImageView(this).apply { setImageResource(item.icone); setPadding(0, 0, 24, 0) })
            linha.addView(TextView(this).apply {
                text = item.titulo; setTextColor(Visual.texto(this@PermissionsActivity)); textSize = 15f
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            val sw = Switch(this)
            Visual.estilizarSwitch(sw)
            when (item.tipo) {
                Tipo.ADMIN -> {
                    sw.isChecked = admAtivo()
                    sw.setOnClickListener {
                        val ligar = !admAtivo(); sw.isChecked = admAtivo()
                        pedirSenhaEntao {
                            if (ligar) startActivity(Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
                                .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin)
                                .putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "Impede forçar parada e desinstalação sem a senha do app."))
                            else dpm.removeActiveAdmin(admin)
                        }
                    }
                }
                Tipo.ESPECIAL -> { sw.isChecked = false; sw.setOnClickListener { sw.isChecked = false; item.acao(this) } }
                Tipo.RUNTIME -> {
                    sw.isChecked = concedida(item.permissoes)
                    sw.setOnClickListener {
                        if (!concedida(item.permissoes)) requestPermissions(item.permissoes, 1)
                        else startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
                        sw.isChecked = concedida(item.permissoes)
                    }
                }
                Tipo.ADB -> {
                    sw.isChecked = checkSelfPermission(android.Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED
                    sw.setOnClickListener {
                        sw.isChecked = checkSelfPermission(android.Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED
                        AlertDialog.Builder(this).setTitle("Comandos ADB")
                            .setMessage("Conceder:\nadb shell pm grant $packageName android.permission.WRITE_SECURE_SETTINGS\n\n" +
                                "Remover:\nadb shell pm revoke $packageName android.permission.WRITE_SECURE_SETTINGS")
                            .setPositiveButton("Fechar", null).show()
                    }
                }
            }
            linha.addView(sw)
            caixa.addView(linha)
        }
    }
}
