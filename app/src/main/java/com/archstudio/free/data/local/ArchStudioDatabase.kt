package com.archstudio.free.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.archstudio.free.data.local.dao.ProjectDao
import com.archstudio.free.data.local.entity.ProjectEntity

@Database(
    entities = [ProjectEntity::class],
    version = 2,
    exportSchema = false
)
abstract class ArchStudioDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
}
