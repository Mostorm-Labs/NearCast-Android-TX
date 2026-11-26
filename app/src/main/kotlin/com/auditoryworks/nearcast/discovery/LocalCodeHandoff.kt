package com.auditoryworks.nearcast.discovery

class ReceiverRuntimeChanged : IllegalStateException()

/** Keep the code entry bound to the runtime selected before the user typed the code. */
fun ReceiverDevice.requirePairingRuntime(expectedRuntime: String?) {
    if (runtimeInstanceId != expectedRuntime) throw ReceiverRuntimeChanged()
}

/** Consume a completed code request only while the verified route and saved pin still match. */
fun ReceiverActionState.localCodeReceiver(current: ReceiverDevice?, savedPin: String?): ReceiverDevice? {
    val requested = device ?: return null
    val live = current ?: return null
    if (phase != ReceiverPhase.SHOWN || candidate != null || fingerprint == null ||
        !validFingerprint(fingerprint) || savedPin != fingerprint ||
        live.routeKey != requested.routeKey || live.capabilities != requested.capabilities ||
        !live.selectable || live.localReady == false) return null
    return live
}
