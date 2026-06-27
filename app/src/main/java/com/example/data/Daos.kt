package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BlinkDao {

    // Profile Settings
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    // Friend Connections
    @Query("SELECT * FROM friend_connection")
    fun getAllConnections(): Flow<List<FriendConnection>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConnection(connection: FriendConnection)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConnections(connections: List<FriendConnection>)

    @Query("UPDATE friend_connection SET isPending = :isPending WHERE id = :id")
    suspend fun updatePendingState(id: Int, isPending: Boolean)

    @Query("DELETE FROM friend_connection WHERE id = :id")
    suspend fun deleteConnection(id: Int)

    // Blink Nodes
    @Query("SELECT * FROM blink_node")
    fun getAllNodes(): Flow<List<BlinkNode>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNode(node: BlinkNode)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNodes(nodes: List<BlinkNode>)

    @Query("UPDATE blink_node SET isJoined = :isJoined WHERE id = :id")
    suspend fun updateNodeJoinedState(id: Int, isJoined: Boolean)

    // Chat Messages
    @Query("SELECT * FROM chat_message WHERE chatId = :chatId ORDER BY timestamp ASC")
    fun getMessagesForChat(chatId: String): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage)

    @Query("UPDATE chat_message SET timeLeftSeconds = :timeLeft WHERE id = :id")
    suspend fun updateMessageTimeLeft(id: Int, timeLeft: Int)

    @Query("DELETE FROM chat_message WHERE id = :id")
    suspend fun deleteMessage(id: Int)

    @Query("DELETE FROM chat_message WHERE timeLeftSeconds <= 0")
    suspend fun clearExpiredMessages()
}
