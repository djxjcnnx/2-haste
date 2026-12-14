package app.arash.vpn

import hev.htproxy.TProxyService
import java.io.File

/** TUN -> SOCKS5 127.0.0.1:1819 using hev-socks5-tunnel (prebuilt AAR). */
object Tun2Socks {
    fun start(tunFd: Int, filesDir: String) {
        val cfg = File(filesDir, "hev.yml")
        cfg.writeText("""
            tunnel:
              mtu: 1500
            socks5:
              port: $SOCKS_PORT
              address: 127.0.0.1
              udp: 'udp'
            misc:
              log-level: warn
        """.trimIndent())
        TProxyService.TProxyStartService(cfg.absolutePath, tunFd)
    }
    /** {upload bytes, download bytes} since the tunnel started, or null if the library cannot tell. */
    fun stats(): LongArray? = try {
        val r = TProxyService::class.java.getMethod("TProxyGetStats").invoke(null) as? LongArray
        if (r != null && r.size >= 4) longArrayOf(r[1], r[3]) else null
    } catch (_: Throwable) { null }
    fun stop() { try { TProxyService.TProxyStopService() } catch (_: Throwable) {} }
}
