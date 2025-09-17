package com.example.firstpersonalapp.ui

import com.example.firstpersonalapp.data.AddPersonalNoticeRequest
import com.example.firstpersonalapp.data.MaintenanceInsert
import com.example.firstpersonalapp.data.Profile
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.withContext
import com.example.firstpersonalapp.data.PersonalNoticeEntity
import com.example.firstpersonalapp.data.AdsMainTypeEntity
import com.example.firstpersonalapp.data.MaintenanceEntity
import com.example.firstpersonalapp.data.StatusEntity
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserStatus(
    @SerialName("deleted_at")
    val deletedAt: String? = null
)

@Serializable
data class AppUser(
    @SerialName("role_id")
    val roleId: Int
)

@Serializable
data class UserType(
    val id: Int,
    val title: String
)

object SupabaseManager {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    val supabase = createSupabaseClient(
        supabaseUrl = "https://mzktrlwzwwvnafiwndjo.supabase.co",
        supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im16a3RybHd6d3d2bmFmaXduZGpvIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTYyNzI1NzEsImV4cCI6MjA3MTg0ODU3MX0.O6ddfTrcj1dvA0PLaDDmXeoYVxDU2wL6kR9g_ISFCJ0"
    ) {
        install(Auth)
        install(Postgrest)
    }


    init {
        fetchPersonalNotices()
        fetchMaintenanceItems()
        fetchAdsTypes()
        fetchStatuses()
    }

    var personalNoticesStateFlow = MutableStateFlow(listOf<PersonalNoticeEntity>())
    var maintenanceItemsStateFlow = MutableStateFlow(listOf<MaintenanceEntity>())
    var adsTypesStateFlow = MutableStateFlow(listOf<AdsMainTypeEntity>())
    var statusesStateFlow = MutableStateFlow(listOf<StatusEntity>())
    val currentUserProfile = MutableStateFlow<Profile?>(null)

    suspend fun fetchCurrentUserProfile() {
        try {
            val user = supabase.auth.currentUserOrNull()
            if (user != null) {
                val appUser = supabase.from("app_user").select {
                    filter { eq("id", user.id) }
                }.decodeSingleOrNull<AppUser>()

                if (appUser != null) {
                    val userType = supabase.from("user_type").select {
                        filter { eq("id", appUser.roleId) }
                    }.decodeSingleOrNull<UserType>()

                    if (userType != null) {
                        val profile = Profile(id = user.id, userType = userType.title)
                        currentUserProfile.emit(profile)
                    } else {
                        println("User role title not found in user_type table for role_id: ${appUser.roleId}")
                        currentUserProfile.emit(null)
                    }
                } else {
                    println("User not found in app_user table.")
                    currentUserProfile.emit(null)
                }
            } else {
                currentUserProfile.emit(null)
            }
        } catch (e: Exception) {
            println("Error fetching user profile: ${e.localizedMessage}")
            currentUserProfile.emit(null)
        }
    }

    fun clearUserProfile() {
        currentUserProfile.value = null
    }

    fun fetchPersonalNotices() {
        scope.launch {
            try {
                val notices = supabase.from("personal_notice").select().decodeList<PersonalNoticeEntity>()
                personalNoticesStateFlow.emit(notices)
            } catch (e: Exception) {
                println("Error fetching personal notices: ${e.localizedMessage}")
            }
        }
    }

    fun fetchMaintenanceItems() {
        scope.launch {
            try {
                val items = supabase.from("maintenance").select().decodeList<MaintenanceEntity>()
                maintenanceItemsStateFlow.emit(items)
            } catch (e: Exception) {
                println("Error fetching maintenance items: ${e.localizedMessage}")
                maintenanceItemsStateFlow.emit(emptyList())
            }
        }
    }

    fun fetchAdsTypes() {
        scope.launch {
            try {
                val items = supabase.from("ads_maintype").select().decodeList<AdsMainTypeEntity>()
                adsTypesStateFlow.emit(items)
            } catch (e: Exception) {
                println("Error fetching ads_types: ${e.localizedMessage}")
            }
        }
    }

    fun fetchStatuses() {
        scope.launch {
            try {
                val items = supabase.from("status").select().decodeList<StatusEntity>()
                statusesStateFlow.emit(items)
            } catch (e: Exception) {
                println("Error fetching statuses: ${e.localizedMessage}")
            }
        }
    }

    suspend fun fetchPersonalNoticesSuspend(): List<PersonalNoticeEntity> {
        return supabase.from("personal_notice").select().decodeList<PersonalNoticeEntity>()
    }

    suspend fun deletePersonalNotice(id: Int) {
        supabase.postgrest.from("personal_notice").delete {

            filter {
                eq("id", id)
            }
        }
        fetchPersonalNotices()
    }

    suspend fun addNewPersonalNotice(title: String, content: String) {
        try {
            val request = AddPersonalNoticeRequest(title = title, content = content)
            supabase.from("personal_notice").insert(request)
            fetchPersonalNotices()
        } catch (e: Exception) {
            println("Error adding new personal notice: ${e.localizedMessage}")
            throw e
        }
    }

    suspend fun updatePersonalNotice(id: Int, title: String, content: String) {
        try {
            val request = AddPersonalNoticeRequest(title = title, content = content)
            supabase.from("personal_notice").update(request) {
                filter {
                    eq("id", id)
                }
            }
            fetchPersonalNotices()
        } catch (e: Exception) {
            println("Error updating personal notice: ${e.localizedMessage}")
            throw e
        }
    }

    suspend fun addMaintenanceItem(title: String, content: String, type: Int, statusType: Int) {
        try {
            val newItem = MaintenanceInsert(
                title = title,
                content = content,
                type = type,
                statusType = statusType
            )
            supabase.from("maintenance").insert(newItem)
            fetchMaintenanceItems()
        } catch (e: Exception) {
            println("Error adding maintenance item: ${e.localizedMessage}")
            throw e
        }
    }

    suspend fun updateMaintenanceItem(id: Int, title: String, content: String, type: Int, statusType: Int) {
        try {
            val updatedItem = MaintenanceInsert(
                title = title,
                content = content,
                type = type,
                statusType = statusType
            )
            supabase.from("maintenance").update(updatedItem) {
                filter {
                    eq("id", id)
                }
            }
            fetchMaintenanceItems()
        } catch (e: Exception) {
            println("Error updating maintenance item: ${e.localizedMessage}")
            throw e
        }
    }

    suspend fun deleteMaintenanceItem(id: Int) {
        try {
            supabase.from("maintenance").delete {
                filter {
                    eq("id", id)
                }
            }
            fetchMaintenanceItems()
        } catch (e: Exception) {
            println("Error deleting maintenance item: ${e.localizedMessage}")
            throw e
        }
    }

    suspend fun softDeleteUser() {
        val currentUser = supabase.auth.currentUserOrNull()
        currentUser?.id?.let { userId ->
            try {
                supabase.from("app_user").update(
                    mapOf("deleted_at" to "now()")
                ) {
                    filter {
                        eq("id", userId)
                    }
                }
                supabase.auth.signOut()
            } catch (e: Exception) {
                println("Error soft deleting user: ${e.message}")
            }
        }
    }

    suspend fun isUserSoftDeleted(): Boolean {
        val user = supabase.auth.currentUserOrNull()
        if (user == null) {
            return true
        }
        return try {
            val result = supabase.from("app_user").select {
                filter {
                    eq("id", user.id)
                }
            }.decodeSingleOrNull<UserStatus>()

            result?.deletedAt != null
        } catch (e: Exception) {
            println("Error checking if user is soft deleted: ${e.message}")
            true
        }
    }
}
