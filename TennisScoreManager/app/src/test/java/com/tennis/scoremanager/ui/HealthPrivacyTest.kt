// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later
package com.tennis.scoremanager.ui

import android.app.Application
import android.content.Intent
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import com.tennis.scoremanager.HealthPrivacyActivity
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.ConscryptMode

/** Il link "norme sulla privacy" dei permessi di Health Connect deve aprire l'informativa, non la schermata principale. */
@RunWith(RobolectricTestRunner::class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk = [35], application = Application::class)
class HealthPrivacyTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test fun permissionLinksOpenThePrivacyScreen() {
        val intents = listOf(
            Intent("androidx.health.ACTION_SHOW_PERMISSIONS_RATIONALE"),
            Intent("android.intent.action.VIEW_PERMISSION_USAGE").addCategory("android.intent.category.HEALTH_PERMISSIONS"),
        )
        for (i in intents) {
            val found = app.packageManager.queryIntentActivities(i.setPackage(app.packageName), PackageManager.MATCH_ALL)
            assertEquals(HealthPrivacyActivity::class.java.name, found.single().activityInfo.targetActivity)
        }
    }
}
