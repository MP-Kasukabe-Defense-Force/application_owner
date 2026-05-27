package com.example.owner_prototype.data

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseClientProvider {
    val client = createSupabaseClient(
        supabaseUrl = "https://cjgxvvssthblohfilbjz.supabase.co",
        supabaseKey = "sb_publishable_7SIGCPPNVAq5FIHxQYh6eA_eiOQmCA8"
    ) {
        install(Auth)
        install(Postgrest)
    }
}
