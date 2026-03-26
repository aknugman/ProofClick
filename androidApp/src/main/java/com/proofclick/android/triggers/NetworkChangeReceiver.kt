package com.proofclick.android.triggers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.proofclick.android.notifications.AndroidProofNotifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NetworkChangeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork
        val caps = connectivityManager.getNetworkCapabilities(network)
        val isWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true

        CoroutineScope(Dispatchers.IO).launch {
            if (isWifi) {
                PrivacyPurger.purge(context)
            } else {
                AndroidProofNotifier(context).notifyLeavingHome("Уходите? Сделайте ProofClick сейчас.")
            }
        }
    }
}
