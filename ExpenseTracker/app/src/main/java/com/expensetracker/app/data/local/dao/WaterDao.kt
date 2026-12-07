package com.expensetracker.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.expensetracker.app.data.entity.WaterSettingsEntity

@Dao
interface WaterDao {
    @Query("SELECT * FROM water_settings")
    suspend fun getAllSettingsForCleanup(): List<WaterSettingsEntity>
}
