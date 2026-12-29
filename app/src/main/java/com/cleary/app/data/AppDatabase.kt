package com.cleary.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Folder::class, Deck::class, Card::class, Question::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(OptionsListConverter::class, DeckTypeConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun folderDao(): FolderDao
    abstract fun deckDao(): DeckDao
    abstract fun cardDao(): CardDao
    abstract fun questionDao(): QuestionDao

    companion object {
        /** Version 2 adds the optional photo columns. Existing rows keep NULL = no photo. */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE cards ADD COLUMN frontImage TEXT")
                db.execSQL("ALTER TABLE cards ADD COLUMN backImage TEXT")
                db.execSQL("ALTER TABLE questions ADD COLUMN questionImage TEXT")
                db.execSQL("ALTER TABLE folders ADD COLUMN coverImage TEXT")
            }
        }

        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cleary.db"
                ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
            }
    }
}
