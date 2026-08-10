package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.config.AppConfig
import com.example.utils.LocaleHelper
import com.example.utils.UrlHandler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Le Marché Français", appName)
  }

  @Test
  fun `verify internal shopify domains`() {
    assertTrue(UrlHandler.isInternalDomain("lemarchefrancais.com"))
    assertTrue(UrlHandler.isInternalDomain("checkout.shopify.com"))
  }

  @Test
  fun `verify locale helper url generation`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val url = LocaleHelper.buildLocalizedUrl(AppConfig.BASE_URL, context)
    assertTrue(url.contains("lemarchefrancais.com"))
  }
}
