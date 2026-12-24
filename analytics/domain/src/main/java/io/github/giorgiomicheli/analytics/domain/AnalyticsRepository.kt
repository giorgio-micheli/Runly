package io.github.giorgiomicheli.analytics.domain

import kotlinx.coroutines.flow.Flow

interface AnalyticsRepository {
    /** Emits again every time the saved runs change */
    fun getAnalyticsValues(period: AnalyticsPeriod): Flow<AnalyticsValues>
}
