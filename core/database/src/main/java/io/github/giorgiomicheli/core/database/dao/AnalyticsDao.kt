package io.github.giorgiomicheli.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import io.github.giorgiomicheli.core.database.entity.RunEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AnalyticsDao {
    // The dates are ISO strings in UTC, so they can be compared alphabetically
    @Query("SELECT * FROM runs WHERE date_time_utc >= :startUtc")
    fun getRunsFrom(startUtc: String): Flow<List<RunEntity>>
}
