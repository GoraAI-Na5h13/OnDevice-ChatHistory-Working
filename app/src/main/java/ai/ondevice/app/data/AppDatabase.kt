package ai.ondevice.app.data

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * Main Room database for the application.
 * Contains conversation history data.
 */
@Database(
    entities = [
        ConversationThread::class,
        ConversationMessage::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun conversationDao(): ConversationDao
}
