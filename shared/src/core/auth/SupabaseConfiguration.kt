package com.app.swnl.core.auth

/** Public client configuration only. Generate with scripts/configure_supabase.py. */
object SupabaseConfiguration {
    const val publicKey = "sb_publishable_BDX3KA3wHk8QG86ybqt-UQ_-tVrMUFX"
    const val hostedUrl = "https://ojetokjiatwazfcwbgcg.supabase.co"
    val url: String get() = hostedUrl.ifBlank { localSupabaseUrl() }
}
