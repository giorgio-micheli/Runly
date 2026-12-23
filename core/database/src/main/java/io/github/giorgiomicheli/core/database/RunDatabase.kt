package io.github.giorgiomicheli.core.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import io.github.giorgiomicheli.core.database.dao.AnalyticsDao
import io.github.giorgiomicheli.core.database.dao.RunDao
import io.github.giorgiomicheli.core.database.dao.RunPendingSyncDao
import io.github.giorgiomicheli.core.database.entity.DeletedRunSyncEntity
import io.github.giorgiomicheli.core.database.entity.RunEntity
import io.github.giorgiomicheli.core.database.entity.RunPendingSyncEntity
import io.github.giorgiomicheli.core.database.entity.RunTrackPointEntity

@Database(
    entities = [
        RunEntity::class,
        RunPendingSyncEntity::class,
        DeletedRunSyncEntity::class,
        RunTrackPointEntity::class
    ],
    version = 2,
    autoMigrations = [
        AutoMigration(from = 1, to = 2) // adds the run_track_points table
    ]
)
abstract class RunDatabase : RoomDatabase() {

    abstract val runDao: RunDao
    abstract val runPendingSyncDao: RunPendingSyncDao
    abstract val analyticsDao: AnalyticsDao
}