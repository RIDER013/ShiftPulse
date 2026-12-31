package com.rider.watermanager.data

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.tasks.await

/**
 * Optional cloud adapter. It remains safely offline until Firebase configuration
 * is supplied at build/runtime. Never place service-account credentials in the APK.
 */
class WaterOnlineGateway(context: Context) {
    init { FirebaseBootstrap.initialize(context) }
    private val configured = FirebaseApp.getApps(context).isNotEmpty()
    private val auth: FirebaseAuth? = if (configured) FirebaseAuth.getInstance() else null
    private val firestore: FirebaseFirestore? = if (configured) FirebaseFirestore.getInstance() else null

    fun isConfigured(): Boolean = configured

    suspend fun signInAdmin(email: String, password: String) {
        val instance = auth ?: error("Firebase is not configured. Offline mode is active.")
        val user = instance.signInWithEmailAndPassword(email, password).await().user
            ?: error("Administrator sign-in failed.")
        val claims = try {
            user.getIdToken(true).await().claims
        } catch (error: Exception) {
            instance.signOut()
            throw error
        }
        if (claims["admin"] != true) {
            instance.signOut()
            error("This account is not authorized as an administrator.")
        }
    }

    fun signOut() {
        auth?.signOut()
    }

    private suspend fun requireUserId(): String {
        val instance = auth ?: error("Firebase is not configured. Offline mode is active.")
        val current = instance.currentUser
        return current?.uid ?: instance.signInAnonymously().await().user?.uid
            ?: error("Could not create a resident session.")
    }

    suspend fun submitComplaint(item: ComplaintEntity) {
        val store = firestore ?: error("Firebase is not configured. Complaint is saved offline.")
        val userId = requireUserId()
        store.collection("complaints").document(item.id).set(
            mapOf(
                "id" to item.id,
                "userId" to userId,
                "category" to item.category,
                "description" to item.description,
                "area" to item.area,
                "status" to item.status,
                "createdAt" to item.createdAt
            )
        ).await()
    }

    suspend fun confirmCommunityReport(id: String) {
        val store = firestore ?: error("Firebase is not configured.")
        requireUserId()
        store.collection("communityReports").document(id)
            .update("confirmations", FieldValue.increment(1))
            .await()
    }

    suspend fun updateComplaintStatus(id: String, status: String) {
        val store = firestore ?: error("Firebase is not configured.")
        requireAdmin()
        store.collection("complaints").document(id).update(
            mapOf("status" to status, "updatedAt" to System.currentTimeMillis())
        ).await()
    }

    suspend fun verifyCommunityReport(id: String, verified: Boolean) {
        val store = firestore ?: error("Firebase is not configured.")
        requireAdmin()
        store.collection("communityReports").document(id).update("verified", verified).await()
    }

    suspend fun fetchComplaints(admin: Boolean): List<ComplaintEntity> {
        val store = firestore ?: return emptyList()
        val userId = if (admin) {
            requireAdmin()
            null
        } else requireUserId()
        val query = if (admin) store.collection("complaints")
            else store.collection("complaints").whereEqualTo("userId", userId)
        return query.get().await().documents.mapNotNull { document ->
            val id = document.getString("id") ?: document.id
            ComplaintEntity(
                id = id,
                category = document.getString("category") ?: "Other",
                description = document.getString("description") ?: "",
                area = document.getString("area") ?: "",
                status = document.getString("status") ?: "Submitted",
                createdAt = document.getLong("createdAt") ?: System.currentTimeMillis(),
                updatedAt = document.getLong("updatedAt") ?: System.currentTimeMillis()
            )
        }
    }

    suspend fun fetchCommunityReports(): List<CommunityReportEntity> {
        val store = firestore ?: return emptyList()
        requireUserId()
        return store.collection("communityReports").get().await().documents.mapNotNull { document ->
            CommunityReportEntity(
                id = document.getString("id") ?: document.id,
                category = document.getString("category") ?: "Other",
                description = document.getString("description") ?: "",
                area = document.getString("area") ?: "",
                confirmations = (document.getLong("confirmations") ?: 0L).toInt(),
                verified = document.getBoolean("verified") ?: false,
                createdAt = document.getLong("createdAt") ?: System.currentTimeMillis()
            )
        }
    }

    suspend fun fetchSupply(area: String): List<SupplyEventEntity> {
        val store = firestore ?: return emptyList()
        return store.collection("supplyEvents")
            .whereEqualTo("area", area)
            .get()
            .await()
            .documents
            .mapNotNull { document ->
                val start = document.getLong("startsAt") ?: return@mapNotNull null
                val end = document.getLong("endsAt") ?: return@mapNotNull null
                SupplyEventEntity(
                    id = document.id,
                    area = document.getString("area") ?: area,
                    status = document.getString("status") ?: "Published",
                    startsAt = start,
                    endsAt = end,
                    note = document.getString("note") ?: "",
                    updatedAt = document.getLong("updatedAt") ?: start
                )
            }
    }

    suspend fun publishSupply(item: SupplyEventEntity) {
        val store = firestore ?: error("Firebase is not configured.")
        requireAdmin()
        store.collection("supplyEvents").document(item.id).set(
            mapOf(
                "id" to item.id,
                "area" to item.area,
                "status" to item.status,
                "startsAt" to item.startsAt,
                "endsAt" to item.endsAt,
                "note" to item.note,
                "updatedAt" to item.updatedAt
            )
        ).await()
    }

    suspend fun registerDeviceToken(token: String) {
        if (token.isBlank()) return
        val store = firestore ?: return
        val userId = requireUserId()
        store.collection("deviceTokens").document(userId).set(
            mapOf("userId" to userId, "token" to token, "updatedAt" to System.currentTimeMillis())
        ).await()
    }

    private suspend fun requireAdmin() {
        val user = auth?.currentUser ?: error("Administrator session expired.")
        val claims = user.getIdToken(true).await().claims
        check(claims["admin"] == true) { "Administrator permission is required." }
    }

    suspend fun submitCommunityReport(item: CommunityReportEntity) {
        val store = firestore ?: error("Firebase is not configured. Report is saved offline.")
        val userId = requireUserId()
        store.collection("communityReports").document(item.id).set(
            mapOf(
                "id" to item.id,
                "userId" to userId,
                "category" to item.category,
                "description" to item.description,
                "area" to item.area,
                "confirmations" to item.confirmations,
                "createdAt" to item.createdAt
            )
        ).await()
    }
}
