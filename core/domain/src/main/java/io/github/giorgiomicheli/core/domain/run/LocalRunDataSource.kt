package io.github.giorgiomicheli.core.domain.run
import io.github.giorgiomicheli.core.domain.location.LocationTimestamp
import io.github.giorgiomicheli.core.domain.util.DataFailure
import io.github.giorgiomicheli.core.domain.util.Result
import kotlinx.coroutines.flow.Flow

typealias RunId = String

/*
    In other projects I called this a "repository" which duty is to abstract the operations
    that we can do on a specific datasource, without even knowing about which specific datasource
    we're using.
 */
interface LocalRunDataSource {

    fun getRuns(): Flow<List<Run>>
    suspend fun getRun(id: RunId): Run?
    fun getRunIdsWithTrack(): Flow<List<RunId>>
    suspend fun upsertRun(run: Run): Result<RunId, DataFailure.Local>
    /**
     * @param track the GPS points of the run, a list for each segment between the pauses
     */
    suspend fun upsertRunWithTrack(
        run: Run,
        track: List<List<LocationTimestamp>>
    ): Result<RunId, DataFailure.Local>
    /**
     * Empty if the run was recorded on another device, or before the tracks were saved
     */
    suspend fun getTrack(id: RunId): List<List<LocationTimestamp>>
    suspend fun upsertRuns(runList: List<Run>): Result<List<RunId>, DataFailure.Local>
    suspend fun deleteRun(id: String)
    suspend fun deleteAllRuns()




}