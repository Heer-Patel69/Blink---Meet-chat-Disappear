package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "Alex Chen",
    val username: String = "@ephemeral_alex",
    val blinkCode: String = "4829",
    val isInvisible: Boolean = false,
    val dataExpirationHours: Int = 24,
    val isSelfDestructEnabled: Boolean = false,
    val isScreenshotLockdownEnabled: Boolean = true,
    val nodeLocation: String = "Seattle Sector",
    val avatarUrl: String = "https://lh3.googleusercontent.com/aida-public/AB6AXuDbXTDtvATXuNutatlsYRmn3KJJcCxC2ZuA37huliRaHIWLiqOQXS_zAGaP9ezfFvibv4UMTPnW3Ce5mNyef5ypSglbfY_OB7WW8c-tOEISiJwrxSuizyqDe7sKaPzo2XLI1TV1BTfhNS68yIOVw7NnUGcUiIwal2ZyYcT2G-0d-_FJrDqN4DBX2mKXlln7vI6SGTblSh9R1NQU8MRQUE-PsihK8nHiD2nZxMSgQ10DnfS0TQC0xKLgde8RwtEebOzbz4RjRzRhIic",
    val unlockedBadges: String = "Privacy Pioneer"
)

@Entity(tableName = "friend_connection")
data class FriendConnection(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val username: String,
    val avatarUrl: String? = null,
    val status: String, // "Pulse Active" or "Stealth Mode"
    val isPending: Boolean,
    val isQuickAdd: Boolean = false,
    val relationshipInfo: String? = null, // "From Contacts", "Mutual Friend: Sarah J."
    val timeAgo: String? = null
)

@Entity(tableName = "blink_node")
data class BlinkNode(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val category: String, // "Tech", "Privacy", "Music", "Art", "Gaming", "Wellness"
    val membersCount: String,
    val isJoined: Boolean = false,
    val isTrending: Boolean = false,
    val imageType: Int = 0 // Determines background styling in Compose
)

@Entity(tableName = "chat_message")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val chatId: String, // "group_design" or "private_luna"
    val senderName: String,
    val senderAvatarUrl: String? = null,
    val messageText: String,
    val imageUrl: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isSentByMe: Boolean,
    val selfDestructSeconds: Int? = null, // Duration of timer if in Whisper/self-destruct mode
    val timeLeftSeconds: Int? = null // Remaining seconds if active countdown
)
