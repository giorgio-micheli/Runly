package io.github.giorgiomicheli.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey

/*
    A GPS point of a run. The track of a run is made of segments, a new one starts after every pause.
    We save a row per point, instead of the whole track in a single row, because Android can't read
    rows bigger than about 2 MB and a very long run could exceed that size.
    When a run is deleted, its points are deleted too (CASCADE).
 */
@Entity(
    tableName = "run_track_points",
    primaryKeys = ["run_id", "segment_index", "point_index"],
    foreignKeys = [
        ForeignKey(
            entity = RunEntity::class,
            parentColumns = ["id"],
            childColumns = ["run_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class RunTrackPointEntity(
    @ColumnInfo(name = "run_id")
    val runId: String,
    @ColumnInfo(name = "segment_index")
    val segmentIndex: Int,
    @ColumnInfo(name = "point_index")
    val pointIndex: Int,
    val latitude: Double,
    val longitude: Double,
    val altitude: Double,
    @ColumnInfo(name = "elapsed_millis")
    val elapsedMillis: Long // time since the start of the run, without the pauses
)
