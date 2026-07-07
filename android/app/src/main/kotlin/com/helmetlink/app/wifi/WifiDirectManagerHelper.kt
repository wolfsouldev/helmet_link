package com.helmetlink.app.wifi

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.wifi.p2p.WifiP2pConfig
import android.net.wifi.p2p.WifiP2pDevice
import android.net.wifi.p2p.WifiP2pDeviceList
import android.net.wifi.p2p.WifiP2pInfo
import android.net.wifi.p2p.WifiP2pManager

/**
 * Encapsula WifiP2pManager (WiFi Direct).
 *
 * Responsabilidades: buscar dispositivos, crear/unirse a grupo,
 * gestionar IP y reconexión automática.
 *
 * NOTA (spike pendiente): la fiabilidad de WifiP2pManager varía mucho
 * entre fabricantes; hay que medir la latencia real UDP sobre el grupo
 * WiFi Direct antes de fijar los tamaños de buffer en AppConstants.
 */
class WifiDirectManagerHelper(
    private val context: Context,
    private val onPeerFound: (WifiP2pDevice) -> Unit,
    private val onStateChanged: (String) -> Unit,
    private val onGroupInfo: (isGroupOwner: Boolean, groupOwnerAddress: String) -> Unit,
) {
    private val manager: WifiP2pManager? =
        context.getSystemService(Context.WIFI_P2P_SERVICE) as? WifiP2pManager
    private var channel: WifiP2pManager.Channel? = null
    private var receiverRegistered = false

    private val peerListListener = WifiP2pManager.PeerListListener { peers: WifiP2pDeviceList ->
        peers.deviceList.forEach(onPeerFound)
    }

    private val connectionInfoListener =
        WifiP2pManager.ConnectionInfoListener { info: WifiP2pInfo ->
            if (info.groupFormed) {
                onGroupInfo(
                    info.isGroupOwner,
                    info.groupOwnerAddress?.hostAddress ?: "",
                )
                onStateChanged("connected")
            }
        }

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context, intent: Intent) {
            when (intent.action) {
                WifiP2pManager.WIFI_P2P_STATE_CHANGED_ACTION -> {
                    val enabled = intent.getIntExtra(
                        WifiP2pManager.EXTRA_WIFI_STATE,
                        WifiP2pManager.WIFI_P2P_STATE_DISABLED,
                    ) == WifiP2pManager.WIFI_P2P_STATE_ENABLED
                    if (!enabled) onStateChanged("off")
                }
                WifiP2pManager.WIFI_P2P_PEERS_CHANGED_ACTION -> {
                    manager?.requestPeers(channel, peerListListener)
                }
                WifiP2pManager.WIFI_P2P_CONNECTION_CHANGED_ACTION -> {
                    manager?.requestConnectionInfo(channel, connectionInfoListener)
                }
            }
        }
    }

    fun initialize(looper: android.os.Looper) {
        channel = manager?.initialize(context, looper, null)
    }

    fun registerReceivers() {
        if (receiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(WifiP2pManager.WIFI_P2P_STATE_CHANGED_ACTION)
            addAction(WifiP2pManager.WIFI_P2P_PEERS_CHANGED_ACTION)
            addAction(WifiP2pManager.WIFI_P2P_CONNECTION_CHANGED_ACTION)
        }
        context.registerReceiver(receiver, filter)
        receiverRegistered = true
    }

    fun unregisterReceivers() {
        if (!receiverRegistered) return
        context.unregisterReceiver(receiver)
        receiverRegistered = false
    }

    fun startDiscovery() {
        onStateChanged("searching")
        manager?.discoverPeers(channel, object : WifiP2pManager.ActionListener {
            override fun onSuccess() { /* onPeerFound llega vía BroadcastReceiver */ }
            override fun onFailure(reason: Int) { onStateChanged("error") }
        })
    }

    fun stopDiscovery() {
        manager?.stopPeerDiscovery(channel, null)
    }

    fun connect(deviceAddress: String) {
        val config = WifiP2pConfig().apply { this.deviceAddress = deviceAddress }
        onStateChanged("connecting")
        manager?.connect(channel, config, object : WifiP2pManager.ActionListener {
            override fun onSuccess() { /* estado final llega por CONNECTION_CHANGED */ }
            override fun onFailure(reason: Int) { onStateChanged("error") }
        })
    }

    fun disconnect() {
        manager?.removeGroup(channel, null)
        onStateChanged("off")
    }
}
