package com.app.swnl.core.auth

/** Public client configuration only. Generate with scripts/configure_supabase.py. */
object SupabaseConfiguration {
    const val publicKey = "sb_publishable_ACJWlzQHlZjBrEguHvfOxg_3BJgxAaH"
    const val hostedUrl = ""
    val url: String get() = hostedUrl.ifBlank { localSupabaseUrl() }
}
