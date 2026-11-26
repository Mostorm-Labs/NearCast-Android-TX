package com.auditoryworks.nearcast.updates

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import com.auditoryworks.nearcast.BuildConfig
import com.auditoryworks.nearcast.R

internal fun createAppUpdates(activity: ComponentActivity, onError: (String) -> Unit): AppUpdates =
    PlayAppUpdates(activity, onError)

private class PlayAppUpdates(
    private val activity: ComponentActivity,
    onError: (String) -> Unit
) : AppUpdates(onError) {
    override fun checkFromSettings() {
        message = ""
        val listing = Uri.parse("https://play.google.com/store/apps/details")
            .buildUpon()
            .appendQueryParameter("id", BuildConfig.APPLICATION_ID)
            .build()
        try {
            activity.startActivity(Intent(Intent.ACTION_VIEW, listing).setPackage("com.android.vending"))
        } catch (_: ActivityNotFoundException) {
            try {
                activity.startActivity(Intent(Intent.ACTION_VIEW, listing))
            } catch (_: ActivityNotFoundException) {
                showError(activity.getString(R.string.play_update_open_failed))
            }
        }
    }
}
