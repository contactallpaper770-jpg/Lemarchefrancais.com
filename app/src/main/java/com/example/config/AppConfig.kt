package com.example.config

object AppConfig {
    const val BASE_URL = "https://lemarchefrancais.com/"
    const val CART_URL = "https://lemarchefrancais.com/cart"
    const val APP_NAME = "Le Marché Français"
    const val APPLICATION_ID = "com.lemarchefrancais.app"
    const val VERSION_NAME = "1.0.0"
    const val VERSION_CODE = 1
    const val FALLBACK_LANGUAGE = "fr"

    // Domains allowed within WebView for seamless browsing, cart, and payment processing
    val ALLOWED_DOMAINS = listOf(
        "lemarchefrancais.com",
        "www.lemarchefrancais.com",
        "myshopify.com",
        "shopify.com",
        "shopifypay.com",
        "pay.shopify.com",
        "checkout.shopify.com",
        "stripe.com",
        "paypal.com",
        "paypal.me",
        "3dsecure",
        "visa.com",
        "mastercard.com"
    )

    const val WHATSAPP_NUMBER = "+972540000000" // Support contact fallback
}
