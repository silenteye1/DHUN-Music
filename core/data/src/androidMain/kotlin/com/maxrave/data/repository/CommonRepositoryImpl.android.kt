package com.maxrave.data.repository

import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteDatabase.OPEN_READONLY
import android.webkit.CookieManager
import com.maxrave.domain.data.model.cookie.CookieItem
import java.io.File
import java.net.Authenticator
import java.net.PasswordAuthentication

actual fun setProxyAuthenticator(username: String, password: String) {
    Authenticator.setDefault(
        object : Authenticator() {
            override fun getPasswordAuthentication(): PasswordAuthentication? {
                if (requestorType == RequestorType.PROXY) {
                    return PasswordAuthentication(username, password.toCharArray())
                }
                return null
            }
        },
    )
}

actual fun clearProxyAuthenticator() {
    Authenticator.setDefault(null)
}

actual fun getCookies(url: String, packageName: String): CookieItem {
    return try {
        val projection =
            arrayOf(
                CookieItem.HOST,
                CookieItem.EXPIRY,
                CookieItem.PATH,
                CookieItem.NAME,
                CookieItem.VALUE,
                CookieItem.SECURE,
            )
        CookieManager.getInstance().flush()
        val cookieList = mutableListOf<CookieItem.Content>()
        val dbPath =
            File("/data/data/${packageName}/").walkTopDown().find { it.name == "Cookies" }
                ?: throw Exception("Cookies File not found!")

        SQLiteDatabase.openDatabase(
            dbPath.absolutePath,
            null,
            OPEN_READONLY,
        ).use { db ->
            db.query(
                "cookies",
                projection,
                null,
                null,
                null,
                null,
                null,
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    val expiry = cursor.getLong(cursor.getColumnIndexOrThrow(CookieItem.EXPIRY))
                    val name = cursor.getString(cursor.getColumnIndexOrThrow(CookieItem.NAME))
                    val value = cursor.getString(cursor.getColumnIndexOrThrow(CookieItem.VALUE))
                    val path = cursor.getString(cursor.getColumnIndexOrThrow(CookieItem.PATH))
                    val secure = cursor.getLong(cursor.getColumnIndexOrThrow(CookieItem.SECURE)) == 1L
                    val hostKey = cursor.getString(cursor.getColumnIndexOrThrow(CookieItem.HOST))

                    val host = if (hostKey.isNotEmpty() && hostKey[0] != '.') ".$hostKey" else hostKey
                    cookieList.add(
                        CookieItem.Content(
                            domain = host,
                            name = name,
                            value = value,
                            isSecure = secure,
                            expiresUtc = expiry,
                            hostKey = host,
                            path = path,
                        ),
                    )
                }
            }
        }
        CookieItem(url, cookieList)
    } catch (e: Exception) {
        e.printStackTrace()
        CookieItem(url, emptyList())
    }
}
