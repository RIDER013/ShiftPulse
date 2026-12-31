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
    init { FirebaseBootstrap.initialize(context) }
    private val configured = FirebaseApp.getApps(context).isNotEmpty()
    private val auth: FirebaseAuth? = if (configured) FirebaseAuth.getInstance() else null
    private val firestore: FirebaseFirestore? = if (configured) FirebaseFirestore.getInstance() else null

    fun isConfigured(): Boolean = configured

    suspend fun signInAdmin(email: String, password: String) {
        val instance = auth ?: error("Firebase is not configured. Offline mode is active.")
        val user = instance.signInWithEmailAndPassword(email, password).await().user
            ?: error("Administrator sign-in failed.")
        val claims = user.getIdToken(true).await().claims
        check(claims["admin"] == true) {
            "This account is not authorized as an administrator."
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
