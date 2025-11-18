package ai.ondevice.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

/**
 * DAO for conversation history operations.
 * All functions are suspend for non-blocking database access.
 */
@Dao
interface ConversationDao {
    @Insert
    suspend fun insertThread(thread: ConversationThread): Long
    
    @Insert
    suspend fun insertMessage(message: ConversationMessage)
    
    @Update
    suspend fun updateThread(thread: ConversationThread)
    
    @Query("SELECT * FROM conversation_threads ORDER BY updatedAt DESC")
    suspend fun getAllThreads(): List<ConversationThread>
    
    @Query("SELECT * FROM conversation_messages WHERE threadId = :threadId ORDER BY timestamp ASC")
    suspend fun getMessagesForThread(threadId: Long): List<ConversationMessage>
    
    @Query("SELECT * FROM conversation_threads WHERE id = :threadId")
    suspend fun getThreadById(threadId: Long): ConversationThread?
    
    @Query("DELETE FROM conversation_threads WHERE id = :threadId")
    suspend fun deleteThread(threadId: Long)
}
