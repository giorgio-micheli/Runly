package io.github.giorgiomicheli.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import io.github.giorgiomicheli.core.database.entity.DeletedRunSyncEntity
import io.github.giorgiomicheli.core.database.entity.RunPendingSyncEntity
import io.github.giorgiomicheli.core.domain.run.RunId
import kotlinx.coroutines.flow.Flow

@Dao
interface RunPendingSyncDao {

    @Query("SELECT * FROM run_pending_sync_entities WHERE user_id = :userId")
    suspend fun getAllRunPendingSyncEntities(userId: String): List<RunPendingSyncEntity>

    @Query("SELECT * FROM run_pending_sync_entities WHERE run_id = :runId")
    suspend fun getRunPendingSyncEntity(runId: String): RunPendingSyncEntity?

    // Only the ids, so the map pictures aren't loaded in memory
    @Query("SELECT run_id FROM run_pending_sync_entities")
    fun getPendingRunIds(): Flow<List<String>>

    @Upsert
    suspend fun upsertRunPendingSyncEntity(entity: RunPendingSyncEntity)

    @Query("DELETE FROM run_pending_sync_entities WHERE run_id = :runId")
    suspend fun deleteRunPendingSyncEntity(runId: String)

    @Query("SELECT * FROM deleted_run_sync_entities WHERE user_id = :userId")
    suspend fun getAllDeleteRunSyncEntities(userId: String): List<DeletedRunSyncEntity>

    @Upsert
    suspend fun upsertDeleteRunSyncEntity(entity: DeletedRunSyncEntity)

    @Query("DELETE FROM deleted_run_sync_entities WHERE run_id = :runId")
    suspend fun deleteDeletedRunSyncEntity(runId: String)
}