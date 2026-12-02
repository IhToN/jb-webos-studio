package com.atalgaba.jbwebosstudio.tizen.sdk

/**
 * How to reach the background service of the SDK, as the service records it in its connection file.
 *
 * The token authorises calls to the service on this machine. It is not shown to the user or logged, so the
 * text form of this class leaves it out.
 */
internal class ServiceConnection(val port: Int, val token: String, val pid: Long) {
    override fun toString(): String = "ServiceConnection(port=$port, pid=$pid)"
}
