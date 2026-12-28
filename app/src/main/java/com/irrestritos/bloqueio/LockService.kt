package com.irrestritos.bloqueio

import android.accessibilityservice.AccessibilityService
import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.location.LocationManager
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.media.RingtoneManager
import android.net.Uri
import android.os.BatteryManager
import android.os.PowerManager
import android.os.SystemClock
import android.provider.AlarmClock
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.telecom.TelecomManager
import android.telephony.SmsManager
import android.view.KeyEvent
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.FrameLayout
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.abs
import kotlin.math.atan2

class LockService : AccessibilityService(), SensorEventListener {
    private val sensores by lazy { getSystemService(SensorManager::class.java) }
    private val audio by lazy { getSystemService(AudioManager::class.java) }

    private var desde = 0L
    private var armado = false
    private var deitado = 0L
    private var armadoH = false
    private var viradaAntes = 0L
    private var ultimo = 0L
    private var coberto = 0L
    private var pertoAntes = true
    private var pertoDesde = 0L
    private var escuroDesde = 0L
    private var claroAntes = true
    private var quieto = true
    private var mudouDesde = 0L
    private val g = FloatArray(3)
    private val trocas = IntArray(3)
    private val sinal = IntArray(3)
    private val inicio = LongArray(3)
    private var anguloZ = 0f
    private var giroAcumulado = 0f
    private var giroDesde = 0L
    private var inclX = 0f
    private var inclY = 0f
    private var inclXDesde = 0L
    private var inclYDesde = 0L
    private var trajeto = mutableListOf<Pair<Float, Float>>()
    private var batidasDesde = 0L
    private var batidas = 0
    private var lanterna = false
    private var voz: TextToSpeech? = null
    private var gravador: MediaRecorder? = null
    private var gravando = false
    private var overlay: FrameLayout? = null
    private var som: MediaPlayer? = null

    private val torch = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(id: String, ligada: Boolean) { if (id == camera()) lanterna = ligada }
    }

    private fun camera(): String? {
        val cm = getSystemService(CameraManager::class.java)
        return cm.cameraIdList.firstOrNull {
            cm.getCameraCharacteristics(it).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        }
    }

    private var tela: PowerManager.WakeLock? = null

    private val atualizador = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) { ligar() }
    }

    override fun onServiceConnected() {
        getSystemService(CameraManager::class.java).registerTorchCallback(torch, null)
        voz = TextToSpeech(this) { if (it == TextToSpeech.SUCCESS) voz?.language = Locale("pt", "BR") }
        @Suppress("DEPRECATION")
        tela = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "bloqueio:sensores")
        if (getSharedPreferences("config", MODE_PRIVATE).getBoolean("sempre_ativo", false)) tela?.acquire()
        if (android.os.Build.VERSION.SDK_INT >= 33)
            registerReceiver(atualizador, IntentFilter(ACAO_ATUALIZAR), RECEIVER_NOT_EXPORTED)
        else
            @Suppress("UnspecifiedRegisterReceiverFlag") registerReceiver(atualizador, IntentFilter(ACAO_ATUALIZAR))
        ligar()
    }

    private fun sensoresNecessarios(): Set<Int> =
        Gesto.values().filter { regras().contains(it.name) }.flatMap { it.sensoresUsados }.toSet()

    private fun ligar() {
        desligar()
        armado = false; armadoH = false; desde = 0L; deitado = 0L; viradaAntes = 0L
        coberto = 0L; pertoAntes = true; pertoDesde = 0L; escuroDesde = 0L; claroAntes = true
        quieto = true; mudouDesde = 0L
        for (tipo in sensoresNecessarios())
            sensores.getDefaultSensor(tipo)?.let { sensores.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
    }

    private fun desligar() = sensores.unregisterListener(this)

    override fun onSensorChanged(e: SensorEvent) {
        val p = getSharedPreferences("config", MODE_PRIVATE)
        if (!p.getBoolean("ativo", true)) return
        val agora = SystemClock.elapsedRealtime()
        when (e.sensor.type) {
            Sensor.TYPE_PROXIMITY -> {
                val perto = e.values[0] < minOf(e.sensor.maximumRange, 5f)
                if (perto && !pertoAntes) {
                    if (agora - coberto < 1500) { coberto = 0L; disparar(Gesto.COBRIR2) } else coberto = agora
                    pertoDesde = agora
                }
                if (perto && agora - pertoDesde > 1500) disparar(Gesto.OUVIDO)
                pertoAntes = perto
            }
            Sensor.TYPE_LIGHT -> {
                val claro = e.values[0] > 10f
                if (!claro && claroAntes) escuroDesde = agora
                if (claro != claroAntes && agora - escuroDesde < 2500) disparar(Gesto.BOLSO)
                claroAntes = claro
            }
            Sensor.TYPE_GYROSCOPE -> {
                val vel = e.values[2]
                if (abs(vel) > 2f) { if (giroDesde == 0L) giroDesde = agora; giroAcumulado += vel * 0.02f }
                else if (giroDesde != 0L && agora - giroDesde < 1200) {
                    if (abs(giroAcumulado) > 8f) disparar(if (abs(giroAcumulado) > 14f) Gesto.VOLANTE else Gesto.PUNHO)
                    giroDesde = 0L; giroAcumulado = 0f
                } else { giroDesde = 0L; giroAcumulado = 0f }
            }
            Sensor.TYPE_ACCELEROMETER -> processarAcelerometro(e, agora, p)
        }
    }

    private fun processarAcelerometro(e: SensorEvent, agora: Long, p: android.content.SharedPreferences) {
        val (x, y, z) = e.values
        for (i in 0..2) g[i] = 0.8f * g[i] + 0.2f * e.values[i]
        agitar(0, x - g[0], Gesto.LATERAL, Gesto.LATERAL2, agora)
        agitar(1, y - g[1], Gesto.VERTICAL, null, agora)
        agitar(2, -(y - g[1]), Gesto.FRENTE2, null, agora)

        val pico = abs(x - g[0]) + abs(y - g[1]) + abs(z - g[2])
        if (pico > 18f) {
            if (agora - batidasDesde > 700) { batidasDesde = agora; batidas = 1 } else batidas++
            if (batidas >= 2) { disparar(Gesto.COSTAS); disparar(Gesto.LATERAL_TOQUE); batidas = 0 }
        }

        val inclinacaoX = Math.toDegrees(atan2(x.toDouble(), 9.8)).toFloat()
        val inclinacaoY = Math.toDegrees(atan2(y.toDouble(), 9.8)).toFloat()
        if (abs(inclinacaoX) > 25f && inclXDesde == 0L) inclXDesde = agora
        if (inclXDesde != 0L && abs(inclinacaoX) < 8f) {
            if (agora - inclXDesde < 1500) disparar(Gesto.INCLINAR_LR)
            inclXDesde = 0L
        }
        if (abs(inclinacaoY) > 25f && inclYDesde == 0L) inclYDesde = agora
        if (inclYDesde != 0L && abs(inclinacaoY) < 8f) {
            if (agora - inclYDesde < 1500) disparar(Gesto.INCLINAR_FB)
            inclYDesde = 0L
        }

        trajeto.add(x to y)
        if (trajeto.size > 40) trajeto.removeAt(0)
        if (trajeto.size == 40) {
            val xs = trajeto.map { it.first }; val ys = trajeto.map { it.second }
            val amplitude = (xs.max() - xs.min()) + (ys.max() - ys.min())
            val voltouAoInicio = abs(trajeto.first().first - trajeto.last().first) < 2f &&
                abs(trajeto.first().second - trajeto.last().second) < 2f
            if (amplitude > 14f && voltouAoInicio) { disparar(Gesto.CIRCULO); trajeto.clear() }
        }

        val parado = abs(x - g[0]) < 0.6f && abs(y - g[1]) < 0.6f && abs(z - g[2]) < 0.6f
        if (parado != quieto) { mudouDesde = agora; quieto = parado }
        if (agora - mudouDesde in 300..2000 && abs(z) > 7f) disparar(Gesto.MESA)

        if (abs(x) < 4f) armadoH = true
        if (armadoH && abs(x) > 8.5f) {
            if (deitado == 0L) deitado = agora
            if (agora - deitado > 500) { armadoH = false; disparar(Gesto.HORIZONTAL) }
        } else deitado = 0L

        if (z > 5f) armado = true
        if (!armado || z > -8.5f) { desde = 0L; return }
        if (desde == 0L) desde = agora
        if (agora - desde >= p.getInt("atraso", 800)) {
            armado = false
            if (agora - viradaAntes < 4000) { viradaAntes = 0L; disparar(Gesto.BAIXO2) }
            else { viradaAntes = agora; disparar(Gesto.BAIXO) }
        }
    }

    private fun agitar(i: Int, v: Float, simples: Gesto, dobrado: Gesto?, agora: Long) {
        if (abs(v) < 12f) return
        val s = if (v > 0) 1 else -1
        if (agora - inicio[i] > 1000) { inicio[i] = agora; trocas[i] = 0 } else if (s != sinal[i]) trocas[i]++
        sinal[i] = s
        if (trocas[i] >= 3) {
            trocas[i] = 0
            disparar(simples)
            if (dobrado != null) {
                if (agora - ultimoAgitar(i) < 1500) disparar(dobrado)
                marcarAgitar(i, agora)
            }
        }
    }
    private val agitarMarca = LongArray(3)
    private fun ultimoAgitar(i: Int) = agitarMarca[i]
    private fun marcarAgitar(i: Int, t: Long) { agitarMarca[i] = t }

    private fun disparar(gesto: Gesto) {
        val nome = regras().getString(gesto.name, null) ?: return
        val agora = SystemClock.elapsedRealtime()
        if (agora - ultimo < 1200) return
        ultimo = agora
        val funcao = Funcao.valueOf(nome)
        val extra = extras().getString(gesto.name, "") ?: ""
        if (confirmacoes().getBoolean(gesto.name, false)) confirmar(funcao, extra) else executar(funcao, extra)
    }

    private var pergunta: android.app.AlertDialog? = null

    private fun confirmar(f: Funcao, extra: String) {
        if (pergunta?.isShowing == true) return
        val tema = android.view.ContextThemeWrapper(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
        pergunta = android.app.AlertDialog.Builder(tema).setTitle(f.nome).setMessage("Executar esta ação?")
            .setPositiveButton("Sim") { _, _ -> executar(f, extra) }
            .setNegativeButton("Não", null).create().apply {
                window?.setType(WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY)
                show()
            }
    }

    private fun executar(f: Funcao, extra: String) {
        fun volume(stream: Int, d: Int) = audio.adjustStreamVolume(stream, d, AudioManager.FLAG_SHOW_UI)
        fun tecla(k: Int) { audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, k)); audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, k)) }
        fun falar(t: String) = voz?.speak(t, TextToSpeech.QUEUE_FLUSH, null, "fala")
        fun abrirFora(i: Intent) { i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); try { startActivity(i) } catch (ex: Exception) {} }
        when (f) {
            Funcao.VOL_MAIS -> volume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE)
            Funcao.VOL_MENOS -> volume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER)
            Funcao.BARRA -> volume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_SAME)
            Funcao.VOL_TOQUE -> volume(AudioManager.STREAM_RING, AudioManager.ADJUST_SAME)
            Funcao.VOL_ALARME -> volume(AudioManager.STREAM_ALARM, AudioManager.ADJUST_SAME)
            Funcao.SILENCIAR -> try { audio.ringerMode = AudioManager.RINGER_MODE_SILENT } catch (ex: Exception) {}
            Funcao.VIBRAR -> try { audio.ringerMode = AudioManager.RINGER_MODE_VIBRATE } catch (ex: Exception) {}
            Funcao.NAO_PERTURBE -> try {
                val nm = getSystemService(android.app.NotificationManager::class.java)
                nm.setInterruptionFilter(
                    if (nm.currentInterruptionFilter == android.app.NotificationManager.INTERRUPTION_FILTER_ALL)
                        android.app.NotificationManager.INTERRUPTION_FILTER_NONE
                    else android.app.NotificationManager.INTERRUPTION_FILTER_ALL)
            } catch (ex: Exception) {}
            Funcao.TOCAR -> tecla(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
            Funcao.PROXIMA -> tecla(KeyEvent.KEYCODE_MEDIA_NEXT)
            Funcao.ANTERIOR -> tecla(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
            Funcao.LIGAR_TELA -> {
                @Suppress("DEPRECATION")
                val wl = getSystemService(PowerManager::class.java)
                    .newWakeLock(PowerManager.FULL_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP, "bloqueio:tela")
                wl.acquire(3000)
            }
            Funcao.BLOQUEAR -> performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
            Funcao.BRILHO_MAIS, Funcao.BRILHO_MENOS -> try {
                val atual = Settings.System.getInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)
                val novo = (atual + if (f == Funcao.BRILHO_MAIS) 40 else -40).coerceIn(0, 255)
                Settings.System.putInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS, novo)
            } catch (ex: Exception) {}
            Funcao.BRILHO_AUTO -> try {
                val atual = Settings.System.getInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS_MODE, 0)
                Settings.System.putInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS_MODE,
                    if (atual == Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC) Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
                    else Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC)
            } catch (ex: Exception) {}
            Funcao.ROTACAO -> try {
                val atual = Settings.System.getInt(contentResolver, Settings.System.ACCELEROMETER_ROTATION, 0)
                Settings.System.putInt(contentResolver, Settings.System.ACCELEROMETER_ROTATION, 1 - atual)
            } catch (ex: Exception) {}
            Funcao.MANTER_ACESA -> {
                @Suppress("DEPRECATION")
                val wl = getSystemService(PowerManager::class.java)
                    .newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK, "bloqueio:acesa")
                if (wl.isHeld) wl.release() else wl.acquire(10 * 60 * 1000L)
            }
            Funcao.CAPTURA -> performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT)
            Funcao.FILTRO_ESCURO -> alternarFiltro()
            Funcao.LANTERNA -> camera()?.let { getSystemService(CameraManager::class.java).setTorchMode(it, !lanterna) }
            Funcao.ABRIR_APP -> packageManager.getLaunchIntentForPackage(extra)?.let { abrirFora(it) }
            Funcao.ABRIR_SITE -> abrirFora(Intent(Intent.ACTION_VIEW, Uri.parse(if ("://" in extra) extra else "https://$extra")))
            Funcao.LIGAR_CONTATO -> try { abrirFora(Intent(Intent.ACTION_CALL, Uri.parse("tel:$extra"))) } catch (ex: Exception) {}
            Funcao.ASSISTENTE -> abrirFora(Intent(Intent.ACTION_VOICE_COMMAND))
            Funcao.ALARME -> abrirFora(Intent(AlarmClock.ACTION_SET_ALARM)
                .putExtra(AlarmClock.EXTRA_MINUTES, (extra.toIntOrNull() ?: 5)).putExtra(AlarmClock.EXTRA_SKIP_UI, false))
            Funcao.TIMER -> abrirFora(Intent(AlarmClock.ACTION_SET_TIMER)
                .putExtra(AlarmClock.EXTRA_LENGTH, (extra.toIntOrNull() ?: 60)).putExtra(AlarmClock.EXTRA_SKIP_UI, false))
            Funcao.VOLTAR -> performGlobalAction(GLOBAL_ACTION_BACK)
            Funcao.INICIO -> performGlobalAction(GLOBAL_ACTION_HOME)
            Funcao.RECENTES -> performGlobalAction(GLOBAL_ACTION_RECENTS)
            Funcao.NOTIFICACOES -> performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)
            Funcao.AJUSTES -> performGlobalAction(GLOBAL_ACTION_QUICK_SETTINGS)
            Funcao.DESLIGAR -> performGlobalAction(GLOBAL_ACTION_POWER_DIALOG)
            Funcao.ATENDER -> tecla(KeyEvent.KEYCODE_HEADSETHOOK)
            Funcao.ENCERRAR -> try {
                getSystemService(TelecomManager::class.java).endCall()
            } catch (ex: Exception) { tecla(KeyEvent.KEYCODE_HEADSETHOOK) }
            Funcao.SILENCIAR_TOQUE -> try { audio.ringerMode = AudioManager.RINGER_MODE_VIBRATE } catch (ex: Exception) {}
            Funcao.HORA -> falar(SimpleDateFormat("HH:mm", Locale("pt", "BR")).format(Date()))
            Funcao.BATERIA -> falar("Bateria em " + getSystemService(BatteryManager::class.java)
                .getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) + " por cento")
            Funcao.GRAVAR -> alternarGravacao()
            Funcao.SALVAR_LOCAL -> salvarLocalizacao()
            Funcao.ENVIAR_LOCAL_SMS -> enviarLocalizacaoSms(extra)
            Funcao.SOCORRO -> dispararSocorro()
            Funcao.WIFI_PAINEL -> abrirFora(Intent(Settings.Panel.ACTION_WIFI))
            Funcao.BLUETOOTH_PAINEL -> abrirFora(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
        }
    }

    private fun alternarFiltro() {
        val wm = getSystemService(WindowManager::class.java)
        if (overlay != null) { wm.removeView(overlay); overlay = null; return }
        val v = FrameLayout(this).apply { setBackgroundColor(0x99000000.toInt()) }
        val tipo = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        val lp = WindowManager.LayoutParams(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
            tipo, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            android.graphics.PixelFormat.TRANSLUCENT)
        try { wm.addView(v, lp); overlay = v } catch (ex: Exception) {}
    }

    private fun alternarGravacao() {
        if (gravando) {
            try { gravador?.stop() } catch (ex: Exception) {}
            gravador?.release(); gravador = null; gravando = false; return
        }
        val arq = java.io.File(getExternalFilesDir(null), "gravacao_${System.currentTimeMillis()}.m4a")
        gravador = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setOutputFile(arq.absolutePath)
            try { prepare(); start(); gravando = true } catch (ex: Exception) {}
        }
    }

    private fun salvarLocalizacao() {
        try {
            val lm = getSystemService(LocationManager::class.java)
            val loc = lm.getProviders(true).asSequence().mapNotNull { lm.getLastKnownLocation(it) }.maxByOrNull { it.time }
            if (loc != null) java.io.File(getExternalFilesDir(null), "localizacoes.txt")
                .appendText("${Date()}: ${loc.latitude}, ${loc.longitude}\n")
        } catch (ex: Exception) {}
    }

    private fun enviarLocalizacaoSms(numero: String) {
        if (numero.isBlank()) return
        try {
            val lm = getSystemService(LocationManager::class.java)
            val loc = lm.getProviders(true).asSequence().mapNotNull { lm.getLastKnownLocation(it) }.maxByOrNull { it.time }
            if (loc != null) getSystemService(SmsManager::class.java)
                .sendTextMessage(numero, null, "Minha localização: https://maps.google.com/?q=${loc.latitude},${loc.longitude}", null, null)
        } catch (ex: Exception) {}
    }

    private fun dispararSocorro() {
        try {
            som?.release()
            som = MediaPlayer.create(this, RingtoneManager.getActualDefaultRingtoneUri(this, RingtoneManager.TYPE_ALARM))
            som?.setAudioStreamType(AudioManager.STREAM_ALARM)
            som?.isLooping = true
            som?.start()
            android.os.Handler(mainLooper).postDelayed({ som?.stop(); som?.release(); som = null }, 15000)
        } catch (ex: Exception) {}
    }

    override fun onAccuracyChanged(s: Sensor?, a: Int) {}
    override fun onAccessibilityEvent(e: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onUnbind(intent: Intent?): Boolean {
        desligar()
        tela?.let { if (it.isHeld) it.release() }
        try { unregisterReceiver(atualizador) } catch (ex: Exception) {}
        getSystemService(CameraManager::class.java).unregisterTorchCallback(torch)
        voz?.shutdown()
        overlay?.let { getSystemService(WindowManager::class.java).removeView(it) }
        return super.onUnbind(intent)
    }
}
