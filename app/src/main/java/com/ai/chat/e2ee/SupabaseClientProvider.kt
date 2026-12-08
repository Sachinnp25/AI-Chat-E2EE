
package com.ai.chat.e2ee

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.functions.Functions

object SupabaseClientProvider {

    private const val SUPABASE_URL =
        "https://zqjmkuticiqezkrpfskv.supabase.co"

    private const val SUPABASE_PUBLISHABLE_KEY =
        "sb_publishable_X7T1vQMmDW0IjNEAlWj1vQ_09p38g7q"

    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_PUBLISHABLE_KEY
    ) {
        install(Auth)
        install(Postgrest)
        install(Realtime)
        install(Functions)
    }
}
