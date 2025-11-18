package ai.ondevice.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a conversation thread for chat history.
 * Each thread contains multiple messages.
 */
@Entity(tableName = "conversation_threads")
data class ConversationThread(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val modelId: String,
    val taskId: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
