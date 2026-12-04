package com.example.examen_danielgarcia

import android.app.Activity
import android.content.ContentResolver
import android.content.res.ColorStateList
import android.graphics.ImageDecoder
import android.net.Uri
import android.view.View
import android.view.WindowInsets
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toolbar
import java.io.IOException
import kotlin.math.roundToInt

fun Activity.ajustarBarras(raiz: View) {
    window.setDecorFitsSystemWindows(false)
    raiz.setOnApplyWindowInsetsListener { vista, insets ->
        val margenes = insets.getInsets(
            WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout() or WindowInsets.Type.ime()
        )
        vista.setPadding(margenes.left, margenes.top, margenes.right, margenes.bottom)
        insets
    }
    raiz.requestApplyInsets()
}

fun Activity.configurarVolver(toolbar: Toolbar) {
    toolbar.setNavigationIcon(R.drawable.ic_atras)
    toolbar.setNavigationContentDescription(R.string.volver)
    toolbar.setNavigationOnClickListener { finish() }
}

fun TextView.mostrarEstado(resuelta: Boolean) {
    setText(if (resuelta) R.string.resuelta else R.string.pendiente)
    val color = if (resuelta) R.color.estado_resuelta else R.color.estado_pendiente
    backgroundTintList = ColorStateList.valueOf(context.getColor(color))
    setTextColor(context.getColor(if (resuelta) R.color.white else R.color.black))
}

fun ImageView.mostrarImagen(uri: Uri, maximo: Int): Boolean {
    if (uri.scheme == ContentResolver.SCHEME_ANDROID_RESOURCE) {
        setImageURI(uri)
        return drawable != null
    }

    return try {
        val origen = ImageDecoder.createSource(context.contentResolver, uri)
        val foto = ImageDecoder.decodeDrawable(origen) { decoder, info, _ ->
            val ladoMayor = maxOf(info.size.width, info.size.height)
            if (ladoMayor > maximo) {
                val escala = maximo.toFloat() / ladoMayor
                decoder.setTargetSize(
                    (info.size.width * escala).roundToInt().coerceAtLeast(1),
                    (info.size.height * escala).roundToInt().coerceAtLeast(1)
                )
            }
        }
        setImageDrawable(foto)
        true
    } catch (_: IOException) {
        setImageResource(android.R.drawable.ic_menu_gallery)
        false
    } catch (_: SecurityException) {
        setImageResource(android.R.drawable.ic_menu_gallery)
        false
    }
}
