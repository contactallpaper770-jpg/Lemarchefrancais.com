package com.example.utils

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import com.example.config.AppConfig

sealed class UrlType {
    object InternalWebView : UrlType()
    object HandledByIntent : UrlType()
    object ExternalCustomTab : UrlType()
}

object UrlHandler {

    fun handleUrl(context: Context, urlString: String): UrlType {
        val uri = Uri.parse(urlString) ?: return UrlType.InternalWebView
        val scheme = uri.scheme?.lowercase() ?: ""
        val host = uri.host?.lowercase() ?: ""

        // Handle Tel, Mailto, SMS
        when (scheme) {
            "tel" -> {
                launchIntent(context, Intent(Intent.ACTION_DIAL, uri))
                return UrlType.HandledByIntent
            }
            "mailto" -> {
                launchIntent(context, Intent(Intent.ACTION_SENDTO, uri))
                return UrlType.HandledByIntent
            }
            "sms" -> {
                launchIntent(context, Intent(Intent.ACTION_VIEW, uri))
                return UrlType.HandledByIntent
            }
            "whatsapp" -> {
                handleWhatsApp(context, uri)
                return UrlType.HandledByIntent
            }
        }

        // Handle WhatsApp URLs
        if (host.contains("wa.me") || host.contains("whatsapp.com")) {
            handleWhatsApp(context, uri)
            return UrlType.HandledByIntent
        }

        // Check if URL belongs to allowed shopify/payment domains
        if (isInternalDomain(host)) {
            return UrlType.InternalWebView
        }

        // External URLs open in Chrome Custom Tab
        openCustomTab(context, uri)
        return UrlType.ExternalCustomTab
    }

    fun isInternalDomain(host: String): Boolean {
        if (host.isEmpty()) return true
        return AppConfig.ALLOWED_DOMAINS.any { domain ->
            host == domain || host.endsWith(".$domain")
        }
    }

    private fun handleWhatsApp(context: Context, uri: Uri) {
        try {
            val isWhatsAppInstalled = isPackageInstalled("com.whatsapp", context.packageManager)
            if (isWhatsAppInstalled) {
                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                    setPackage("com.whatsapp")
                }
                context.startActivity(intent)
            } else {
                // Fallback to Chrome Custom Tab or browser
                val webUri = if (uri.scheme == "whatsapp") {
                    Uri.parse("https://wa.me/${AppConfig.WHATSAPP_NUMBER.replace("+", "")}")
                } else uri
                openCustomTab(context, webUri)
            }
        } catch (_: Exception) {
            openCustomTab(context, uri)
        }
    }

    fun openWhatsAppDirect(context: Context) {
        val cleanNumber = AppConfig.WHATSAPP_NUMBER.replace("+", "").replace(" ", "")
        val uri = Uri.parse("https://wa.me/$cleanNumber")
        handleWhatsApp(context, uri)
    }

    private fun openCustomTab(context: Context, uri: Uri) {
        try {
            val customTabsIntent = CustomTabsIntent.Builder()
                .setShowTitle(true)
                .build()
            customTabsIntent.launchUrl(context, uri)
        } catch (_: Exception) {
            try {
                val fallbackIntent = Intent(Intent.ACTION_VIEW, uri)
                context.startActivity(fallbackIntent)
            } catch (_: Exception) {
                // Ignore if no browser available
            }
        }
    }

    private fun launchIntent(context: Context, intent: Intent) {
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            // Ignore
        }
    }

    private fun isPackageInstalled(packageName: String, packageManager: PackageManager): Boolean {
        return try {
            packageManager.getPackageInfo(packageName, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }
}
