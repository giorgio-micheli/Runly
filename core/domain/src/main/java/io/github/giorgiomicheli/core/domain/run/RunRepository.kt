package io.github.giorgiomicheli.core.domain.run

import io.github.giorgiomicheli.core.domain.location.LocationTimestamp
import io.github.giorgiomicheli.core.domain.util.DataFailure
import io.github.giorgiomicheli.core.domain.util.EmptyResult
import io.github.giorgiomicheli.core.domain.util.Result
import kotlinx.coroutines.flow.Flow

interface RunRepository {

    fun getRuns(): Flow<List<Run>>
    suspend fun getRun(id: RunId): Run?
    /**
     * The runs that have the GPS track saved on this device
     */
    fun getRunIdsWithTrack(): Flow<List<RunId>>
    /**
     * The runs that haven't been sent to the back-end yet
     */
    fun getPendingRunIds(): Flow<List<RunId>>
    suspend fun getTrack(id: RunId): List<List<LocationTimestamp>>
    suspend fun fetchRuns(): EmptyResult<DataFailure>
    suspend fun upsertRun(
        run: Run,
        mapPicture: ByteArray,
        track: List<List<LocationTimestamp>>
    ): Result<RunId, DataFailure>
    suspend fun deleteRun(id: RunId)
    suspend fun deleteAllRuns()
    suspend fun syncPendingRuns()
    suspend fun logout(): EmptyResult<DataFailure.Network>
}