package com.irrestritos.bloqueio

import android.content.Context
import android.os.SystemClock

object Senha {
    const val SENHA = "M1k278g@;"

    private fun p(c: Context) = c.getSharedPreferences("senha", Context.MODE_PRIVATE)

    fun bloqueadoAte(c: Context): Long = p(c).getLong("ate", 0L)

    fun segundosRestantes(c: Context): Long {
        val r = (bloqueadoAte(c) - SystemClock.elapsedRealtime()) / 1000
        return if (r > 0) r else 0
    }

    fun conferir(c: Context, digitada: String): Boolean {
        if (digitada == SENHA) {
            p(c).edit().putInt("erros", 0).putLong("ate", 0L).apply()
            return true
        }
        val erros = p(c).getInt("erros", 0) + 1
        val espera = when {
            erros >= 7 -> 24L * 60 * 60
            erros == 6 -> 60L * 60
            erros == 5 -> 15L * 60
            erros == 4 -> 5L * 60
            erros == 3 -> 60L
            else -> 0L
        }
        p(c).edit().putInt("erros", erros)
            .putLong("ate", if (espera > 0) SystemClock.elapsedRealtime() + espera * 1000 else 0L)
            .apply()
        return false
    }
}
