package io.github.giorgiomicheli.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import io.github.giorgiomicheli.core.database.entity.RunEntity
import io.github.giorgiomicheli.core.database.entity.RunTrackPointEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RunDao {

    // If we try to insert a run where its id already exist, that record will be updated with the new run data
    @Upsert
    suspend fun upsertRun(run: RunEntity)

    @Upsert
    suspend fun upsertRuns(runs: List<RunEntity>)

    @Upsert
    suspend fun upsertTrackPoints(points: List<RunTrackPointEntity>)

    // In a single transaction, so we can't end up with a run saved without its track
    @Transaction
    suspend fun upsertRunWithTrack(run: RunEntity, points: List<RunTrackPointEntity>) {
        upsertRun(run)
        upsertTrackPoints(points)
    }

    @Query("SELECT * FROM run_track_points WHERE run_id = :runId ORDER BY segment_index, point_index")
    suspend fun getTrackPoints(runId: String): List<RunTrackPointEntity>

    // Only the runs recorded on this device have a track
    @Query("SELECT DISTINCT run_id FROM run_track_points")
    fun getRunIdsWithTrack(): Flow<List<String>>

    @Query("SELECT * FROM runs WHERE id = :id")
    suspend fun getRun(id: String): RunEntity?

    @Query("SELECT * FROM runs ORDER BY date_time_utc DESC")
    fun getRuns(): Flow<List<RunEntity>>

    @Query("DELETE FROM runs WHERE id = :id")
    suspend fun deleteRun(id: String)

    @Query("DELETE FROM runs")
    suspend fun deleteAllRuns()
}