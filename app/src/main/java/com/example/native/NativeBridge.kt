package com.example.native

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast

class NativeBridge(private val context: Context) {

    fun openUrl(urlStr: String): Boolean {
        return try {
            val formattedUrl = if (!urlStr.startsWith("http://") && !urlStr.startsWith("https://")) {
                "https://$urlStr"
            } else {
                urlStr
            }
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(formattedUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun openMaps(query: String = ""): Boolean {
        return try {
            val uri = if (query.isNotBlank()) {
                Uri.parse("geo:0,0?q=${Uri.encode(query)}")
            } else {
                Uri.parse("https://maps.google.com")
            }
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            openUrl("https://maps.google.com")
        }
    }

    fun openYouTube(query: String = ""): Boolean {
        return try {
            val url = if (query.isNotBlank()) {
                "https://www.youtube.com/results?search_query=${Uri.encode(query)}"
            } else {
                "https://www.youtube.com"
            }
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            openUrl("https://www.youtube.com")
        }
    }

    fun openSystemSettings(): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun openAppByName(appName: String): String {
        return try {
            val lower = appName.lowercase().trim()
            val pm = context.packageManager

            // Check if known alias
            when {
                lower.contains("youtube") || lower.contains("music") -> {
                    openYouTube()
                    return "Opened YouTube"
                }
                lower.contains("map") -> {
                    openMaps()
                    return "Opened Maps"
                }
                lower.contains("setting") -> {
                    openSystemSettings()
                    return "Opened System Settings"
                }
                lower.contains("browser") || lower.contains("chrome") -> {
                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(browserIntent)
                    return "Opened Web Browser"
                }
            }

            val launchIntent = pm.getLaunchIntentForPackage(appName)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
                "Opened application $appName"
            } else {
                openUrl("https://www.google.com/search?q=${Uri.encode(appName)}")
                "Opened search for $appName"
            }
        } catch (e: Exception) {
            "Unable to open application: ${e.localizedMessage}"
        }
    }

    fun getDeviceInfo(): String {
        return "Android OS, SDK ${android.os.Build.VERSION.SDK_INT}, Model ${android.os.Build.MODEL}"
    }
}
