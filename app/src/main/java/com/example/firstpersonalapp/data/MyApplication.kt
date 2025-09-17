package com.example.firstpersonalapp.data

import android.app.Application
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

class MyApplication : Application() {

    lateinit var supabaseClient: SupabaseClient
        private set // 외부에서는 읽기만 가능하도록

    override fun onCreate() {
        super.onCreate()

        supabaseClient = createSupabaseClient(
            supabaseUrl = "https://mzktrlwzwwvnafiwndjo.supabase.co",
            supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im16a3RybHd6d3d2bmFmaXduZGpvIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTYyNzI1NzEsImV4cCI6MjA3MTg0ODU3MX0.O6ddfTrcj1dvA0PLaDDmXeoYVxDU2wL6kR9g_ISFCJ0"
        ) {
            install(Postgrest) // 데이터베이스 사용 시
        }
    }
}