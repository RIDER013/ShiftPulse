package com.rider.watermanager.data

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.CancellationException

class WaterSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val database = WaterDatabase.get(applicationContext)
        val dao = database.waterDao()
        val gateway = WaterOnlineGateway(applicationContext)
        if (!gateway.isConfigured()) return Result.success()

        return try {
            val batch = dao.pendingSyncItems()
            batch.forEach { queued ->
                try {
                    when (queued.kind) {
                        "complaint" -> gateway.submitComplaint(
                            ComplaintEntity(
                                id = queued.id,
                                category = queued.category,
                                description = queued.description,
                                area = queued.area,
                                createdAt = queued.createdAt
                            )
                        )
                        "report" -> gateway.submitCommunityReport(
                            CommunityReportEntity(
                                id = queued.id,
                                category = queued.category,
                                description = queued.description,
                                area = queued.area,
                                createdAt = queued.createdAt
                            )
                        )
                        "complaint_status" -> gateway.updateComplaintStatus(
                            queued.targetId ?: queued.id,
                            queued.value ?: error("Missing complaint status")
                        )
                        "report_verify" -> gateway.verifyCommunityReport(
                            queued.targetId ?: queued.id,
                            queued.value?.toBooleanStrictOrNull() ?: error("Missing report verification value")
                        )
                        "report_confirm" -> gateway.confirmCommunityReport(
                            queued.targetId ?: queued.id
                        )
                        "supply" -> gateway.publishSupply(
                            SupplyEventEntity(
                                id = queued.targetId ?: queued.id,
                                area = queued.area,
                                status = queued.value ?: "Published",
                                startsAt = queued.startsAt ?: error("Missing supply start"),
                                endsAt = queued.endsAt ?: error("Missing supply end"),
                                note = queued.note.orEmpty(),
                                updatedAt = queued.createdAt
                            )
                        )
                        else -> {
                            dao.removeSync(queued.id)
                            return@forEach
                        }
                    }
                    dao.removeSync(queued.id)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    dao.incrementSyncAttempt(queued.id)
                    return Result.retry()
                }
            }
            if (batch.size == 50) Result.retry() else Result.success()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            Result.retry()
        }
    }
}

object WaterSyncScheduler {
    fun enqueue(context: Context) {
        val request = OneTimeWorkRequestBuilder<WaterSyncWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "rider-water-manager-cloud-sync",
            ExistingWorkPolicy.APPEND_OR_REPLACE,
            request
        )
    }
}
