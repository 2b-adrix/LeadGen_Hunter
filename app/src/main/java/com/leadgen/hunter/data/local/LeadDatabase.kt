package com.leadgen.hunter.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.leadgen.hunter.data.local.entity.LeadEntity

@Database(entities = [LeadEntity::class], version = 2, exportSchema = false)
@TypeConverters(Converters::class)
abstract class LeadDatabase : RoomDatabase() {
    abstract val leadDao: LeadDao
}