package com.rider.watermanager.data

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Optional cloud adapter. It remains safely offline until Firebase configuration
 * is supplied at build/runtime. Never place service-account credentials in the APK.
 */
class WaterOnlineGateway(context: Context) {
    private val configured = FirebaseApp.getApps(context).isNotEmpty()
    private val auth: FirebaseAuth? = if (configured) FirebaseAuth.getInstance() else null
    private val firestore: FirebaseFirestore? = if (configured) FirebaseFirestore.getInstance() else null

    fun isConfigured(): Boolean = configured

    suspend fun signIn(email: String, password: String) {
        val instance = auth ?: error("Firebase is not configured. Offline mode is active.")
        instance.signInWithEmailAndPassword(email, password).await()
    }

    suspend fun submitComplaint(item: ComplaintEntity) {
        val store = firestore ?: error("Firebase is not configured. Complaint is saved offline.")
        store.collection("complaints").document(item.id).set(
            mapOf(
                "id" to item.id,
                "category" to item.category,
                "description" to item.description,
                "area" to item.area,
                "status" to item.status,
                "createdAt" to item.createdAt
            )
        ).await()
    }

    suspend fun submitCommunityReport(item: CommunityReportEntity) {
        val store = firestore ?: error("Firebase is not configured. Report is saved offline.")
        store.collection("communityReports").document(item.id).set(
            mapOf(
                "id" to item.id,
                "category" to item.category,
                "description" to item.description,
                "area" to item.area,
                "confirmations" to item.confirmations,
                "createdAt" to item.createdAt
            )
        ).await()
    }
}
