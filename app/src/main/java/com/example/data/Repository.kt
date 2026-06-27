package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class BlinkRepository(private val blinkDao: BlinkDao) {

    val userProfile: Flow<UserProfile?> = blinkDao.getUserProfile()
    val allConnections: Flow<List<FriendConnection>> = blinkDao.getAllConnections()
    val allNodes: Flow<List<BlinkNode>> = blinkDao.getAllNodes()

    fun getMessagesForChat(chatId: String): Flow<List<ChatMessage>> {
        return blinkDao.getMessagesForChat(chatId)
    }

    suspend fun saveUserProfile(profile: UserProfile) {
        blinkDao.insertUserProfile(profile)
    }

    suspend fun acceptFriendRequest(id: Int) {
        // Find the request, set isPending = false
        blinkDao.updatePendingState(id, false)
    }

    suspend fun declineFriendRequest(id: Int) {
        // Delete request from database
        blinkDao.deleteConnection(id)
    }

    suspend fun toggleInvisibleMode(isInvisible: Boolean) {
        val currentProfile = userProfile.firstOrNull() ?: UserProfile()
        blinkDao.insertUserProfile(currentProfile.copy(isInvisible = isInvisible))
    }

    suspend fun saveAutoVanishSettings(hours: Int, selfDestruct: Boolean, screenshotLockdown: Boolean) {
        val currentProfile = userProfile.firstOrNull() ?: UserProfile()
        blinkDao.insertUserProfile(
            currentProfile.copy(
                dataExpirationHours = hours,
                isSelfDestructEnabled = selfDestruct,
                isScreenshotLockdownEnabled = screenshotLockdown
            )
        )
    }

    suspend fun addQuickAddFriend(connection: FriendConnection) {
        // Convert from quick add to active friend
        blinkDao.insertConnection(
            connection.copy(
                isQuickAdd = false,
                isPending = false,
                status = "Pulse Active"
            )
        )
    }

    suspend fun addFriendDirectly(connection: FriendConnection) {
        blinkDao.insertConnection(connection)
    }

    suspend fun toggleNodeJoined(nodeId: Int, isJoined: Boolean) {
        blinkDao.updateNodeJoinedState(nodeId, isJoined)
    }

    suspend fun sendChatMessage(chatId: String, senderName: String, text: String, selfDestructSec: Int? = null) {
        val message = ChatMessage(
            chatId = chatId,
            senderName = senderName,
            messageText = text,
            isSentByMe = true,
            selfDestructSeconds = selfDestructSec,
            timeLeftSeconds = selfDestructSec
        )
        blinkDao.insertMessage(message)
    }

    suspend fun insertChatMessage(message: ChatMessage) {
        blinkDao.insertMessage(message)
    }

    suspend fun updateMessageTimeLeft(id: Int, timeLeft: Int) {
        if (timeLeft <= 0) {
            blinkDao.deleteMessage(id)
        } else {
            blinkDao.updateMessageTimeLeft(id, timeLeft)
        }
    }

    suspend fun clearExpiredMessages() {
        blinkDao.clearExpiredMessages()
    }

    suspend fun prepopulateDatabaseIfEmpty() {
        val currentProfile = userProfile.firstOrNull()
        if (currentProfile == null) {
            // 1. Insert default profile
            blinkDao.insertUserProfile(UserProfile())

            // 2. Insert initial community nodes
            blinkDao.insertNodes(
                listOf(
                    BlinkNode(
                        name = "The Silicon Valley Node",
                        description = "Deep dives into zero-knowledge proofs, decentralized computing, and the future of open-source hardware.",
                        category = "Tech",
                        membersCount = "12.8k",
                        isJoined = false,
                        isTrending = true,
                        imageType = 1
                    ),
                    BlinkNode(
                        name = "Sonic Ripples",
                        description = "A collective for experimental soundscapes and audio-reactive visual designers.",
                        category = "Music",
                        membersCount = "4.2k",
                        isJoined = false,
                        isTrending = false,
                        imageType = 2
                    ),
                    BlinkNode(
                        name = "Zen Protocol",
                        description = "Mindfulness meets cryptography. Secure spaces for digital wellness discussions.",
                        category = "Wellness",
                        membersCount = "2.4k",
                        isJoined = false,
                        isTrending = false,
                        imageType = 3
                    ),
                    BlinkNode(
                        name = "Generative Minds",
                        description = "Collaborative AI art prompt sharing and decentralized model hosting.",
                        category = "Art",
                        membersCount = "8.9k",
                        isJoined = false,
                        isTrending = false,
                        imageType = 4
                    ),
                    BlinkNode(
                        name = "Data Sovereignty",
                        description = "Mastering your own digital footprint in the age of global surveillance.",
                        category = "Privacy",
                        membersCount = "1.1k",
                        isJoined = true,
                        isTrending = false,
                        imageType = 5
                    )
                )
            )

            // 3. Insert initial connections
            blinkDao.insertConnections(
                listOf(
                    // Active Connections
                    FriendConnection(
                        name = "Sarah Jenkins",
                        username = "@sjenkins",
                        status = "Pulse Active",
                        isPending = false,
                        avatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDj-Otdq4-CCehAP6cxGueGgiEWoVQjc7Yu0Aa68MV4mwgMoYdonui2VPlgnNv9e46uBc3-cRLIhuQjrpAigXoGIqfa7mVKvZJOi-z9EOL_CHCPXu8weiVLqcWOBtzRM86clSUCc1DKFpsyZ7TlMcHcyOMOn9Kph5kdVfBtC6BK34M7xpqX04lKkGEBQ9xCA3_zgFPqZEGAQu4Yn5mgs0eR8j3AcKY0fifCJAqRHNMIvinyKKlhsdljcqUtZ1a9kDhPR06mQovCk2k"
                    ),
                    FriendConnection(
                        name = "Marcus Chen",
                        username = "@marcus_c",
                        status = "Stealth Mode",
                        isPending = false,
                        avatarUrl = null
                    ),
                    FriendConnection(
                        name = "David R.",
                        username = "@david_r",
                        status = "Pulse Active",
                        isPending = false,
                        avatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDALrFyJSMCOo_OqohsMzdUjs9GdDmrMNaw0kbNKCS75ePcyLQEOBQ1-iFqpZo29CZ-ek3ik9b32oNq6DDLjAvdjGtLAMWTMdpOHtjgAYCtMiYTRkf6bBuPf1rUFqW_-HUmqoxNw3RJ_9rkzaaEACAhglLtODCWJShq0moAny1yYZvSj2v6bthoPQ4u3mrO9w6qFKssuzvkz2JI_TCogAhO_Wdr06Gm4agnBFVrr3xV0l3itG-QFnOzaC6fpeX3JHH471nJTB41uuQ"
                    ),
                    // Pending Requests
                    FriendConnection(
                        name = "Sarah Jenkins",
                        username = "@sjenkins",
                        status = "Pulse Active",
                        isPending = true,
                        timeAgo = "2h ago",
                        avatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDj-Otdq4-CCehAP6cxGueGgiEWoVQjc7Yu0Aa68MV4mwgMoYdonui2VPlgnNv9e46uBc3-cRLIhuQjrpAigXoGIqfa7mVKvZJOi-z9EOL_CHCPXu8weiVLqcWOBtzRM86clSUCc1DKFpsyZ7TlMcHcyOMOn9Kph5kdVfBtC6BK34M7xpqX04lKkGEBQ9xCA3_zgFPqZEGAQu4Yn5mgs0eR8j3AcKY0fifCJAqRHNMIvinyKKlhsdljcqUtZ1a9kDhPR06mQovCk2k"
                    ),
                    FriendConnection(
                        name = "David Chen",
                        username = "@dchen_designs",
                        status = "Stealth Mode",
                        isPending = true,
                        timeAgo = "5h ago",
                        avatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBbw1YZfvuawlknMZSNWvDbR-IEoxdBi7gYwsNx8s0qBGCS-5-B8WY-MbDE3tpnz21rlcOl8EvRTUiwFmFlVfFQNBYVUCYig2bzGqNU0gKkxUiWjjDZT-hV1f4ogLFqpaGqq6AKLcTkplsQ5i-jD-uSk4OLN7l4ghMyNIjeC5kQQDv2bIcQFQekzM92Cm-MuXUVYomTnktKUm0IZD5BpFZnTVPYlaYOVUSX7dDrGTjYaWnQLr-2vlthlPuGzlWutEw6J39esXg6-Yo"
                    ),
                    // Quick Add Candidates
                    FriendConnection(
                        name = "Maria Rodriguez",
                        username = "@maria_r",
                        status = "Offline",
                        isPending = false,
                        isQuickAdd = true,
                        relationshipInfo = "From Contacts"
                    ),
                    FriendConnection(
                        name = "James Wilson",
                        username = "@james_w",
                        status = "Pulse Active",
                        isPending = false,
                        isQuickAdd = true,
                        relationshipInfo = "Mutual Friend: Sarah J."
                    )
                )
            )

            // 4. Insert initial group chat messages ("group_design")
            val designCollectiveMessages = listOf(
                ChatMessage(
                    chatId = "group_design",
                    senderName = "Elena R.",
                    senderAvatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuD4UZX8SWDkKLdO-rbiSWBJO1052BNRddg-2zDMYfXmSrj-yc4jxTdHXonUpw6tIkVBxlwUMpJ9D3phqgMjoGcNVsNWvYGAISmtbivqp0qo7WbUV5lftxYmE9SJEVfgzgNCJclLlMzTVv01gRsS52WAGz1imSFjWZe0QWKQtKyMjzsd2lF0oaYj6nmVxbktul7xn_oWsfETcd-w7NmTbCd10jLAa5_KjsWmW-6D5nV0NZiBrP7nOIpPYxqYbMNm02EKbW8MvPvL6ZE",
                    messageText = "Has everyone reviewed the new fluid grid specs? I think we need to increase the mobile margins to 20px.",
                    isSentByMe = false,
                    timestamp = System.currentTimeMillis() - 600000
                ),
                ChatMessage(
                    chatId = "group_design",
                    senderName = "Elena R.",
                    senderAvatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuD4UZX8SWDkKLdO-rbiSWBJO1052BNRddg-2zDMYfXmSrj-yc4jxTdHXonUpw6tIkVBxlwUMpJ9D3phqgMjoGcNVsNWvYGAISmtbivqp0qo7WbUV5lftxYmE9SJEVfgzgNCJclLlMzTVv01gRsS52WAGz1imSFjWZe0QWKQtKyMjzsd2lF0oaYj6nmVxbktul7xn_oWsfETcd-w7NmTbCd10jLAa5_KjsWmW-6D5nV0NZiBrP7nOIpPYxqYbMNm02EKbW8MvPvL6ZE",
                    messageText = "It feels a bit cramped on smaller devices right now.",
                    isSentByMe = false,
                    timestamp = System.currentTimeMillis() - 500000
                ),
                ChatMessage(
                    chatId = "group_design",
                    senderName = "Me",
                    messageText = "Agreed. I'll update the Figma tokens shortly. The ambient shadows are looking great though!",
                    isSentByMe = true,
                    timestamp = System.currentTimeMillis() - 400000
                ),
                ChatMessage(
                    chatId = "group_design",
                    senderName = "Marcus T.",
                    senderAvatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAQUm4lcy_pUxwxmUPQsgufDfecXbovJ_CKGhxG9P-D3KemLgyAW4pSVEhlkYKNshpG5eEo3KpNrw0cCqMD2dOgCRm29Vq1nVbtsixSaCIWnXCQXj7jw_iUKmTlmMj8QXm8M6TchZf3XbA5x-2Y1b24gAqrZaISuJl8p-7jjKXQ_bTIBLbVOXzjOi-NYQhluKIlVaP0NbvnzfOe9vxgYuGRicxERnXRgdA7GHYY9MtRfsVCvHlc0z5ntxwo7rbbf8GVdAko49_fSYg",
                    messageText = "I'm testing the atmospheric shaders now. The depth is incredible.",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAyMiLi2DlvhHOk-Fg_vl5HRmtTw5cDfpemrNSk3_CYOgVXULkmu-FXu7BAllmylZvz52fj0CgbTKCzvwnCdrgwwXwQ91pOVd1HtdDZUk9R8GCqi2NY1eZs_ADyRnSmchgMh72vHTqDMshfxIvhdQTmv2abP9ee17O_I0G1WFF1tUL_PlsTtFFOKxpV8lzMcKqT3QtwLe99-BSHwrvT8SGD1_8ptvt0an_YXJVuXTq977t1HPmI0XVK_SzmXGpCqTexisizMhb9FZc",
                    isSentByMe = false,
                    timestamp = System.currentTimeMillis() - 300000
                )
            )
            for (msg in designCollectiveMessages) {
                blinkDao.insertMessage(msg)
            }

            // 5. Insert initial private chat messages ("private_luna")
            val privateLunaMessages = listOf(
                ChatMessage(
                    chatId = "private_luna",
                    senderName = "Luna",
                    senderAvatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBtWrfn0JT8Bps7ePgEhM3ULsltVg3Mf_eNfF9US0KV4TDKfbY0MGgjqf6siOFeoICfypSJYlhGu8uXLTZi0IVvUBNxYcuj56FhDh0d2nFzwAHSTb-DFdZ0W0LU2bP0ADUG5KhytiHQjkj_RtZh76YwU1BEDmcGjpmgCuKc-gPdNej-j2yMeNoa5MDUH6H1Wb-cdokdVzhKOyT3cDNu8VLN53SlZBOrwzvIKyBMB0yi1SGIoaVqimUxBI_wc2Mnil1zQtoornDbH2g",
                    messageText = "The update is live. Have you seen the new node transitions yet? It feels like fluid light.",
                    isSentByMe = false,
                    timestamp = System.currentTimeMillis() - 600000
                ),
                ChatMessage(
                    chatId = "private_luna",
                    senderName = "Me",
                    messageText = "I'm testing the atmospheric shaders now. The depth is incredible.",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDhxJMyjNQnHH10PDoqWEwVjnwVD_hS-UUt56azkxGUwSmh3cqLw9ylGF3aHH2-eIKnQAHIuCZQj3w9F92ExiulZ8_X0j3UK7QCuqIZ4xU2DaufZUcT9VtEMNMLQqwzk6rgD1LahLVxYHiFXQzvRFsdLPDebvbLZ5R0PcJybeXhjXdWN3a2feVB2asAOJi-FH-hTzrHVgidfnPxkHpyEWoymyfvYfNuj08v910Vl1L2dZfuENmFP8Hnp0OgT3kK9f0hAQbT6hSR4dY",
                    isSentByMe = true,
                    timestamp = System.currentTimeMillis() - 500000
                ),
                ChatMessage(
                    chatId = "private_luna",
                    senderName = "Luna",
                    senderAvatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBtWrfn0JT8Bps7ePgEhM3ULsltVg3Mf_eNfF9US0KV4TDKfbY0MGgjqf6siOFeoICfypSJYlhGu8uXLTZi0IVvUBNxYcuj56FhDh0d2nFzwAHSTb-DFdZ0W0LU2bP0ADUG5KhytiHQjkj_RtZh76YwU1BEDmcGjpmgCuKc-gPdNej-j2yMeNoa5MDUH6H1Wb-cdokdVzhKOyT3cDNu8VLN53SlZBOrwzvIKyBMB0yi1SGIoaVqimUxBI_wc2Mnil1zQtoornDbH2g",
                    messageText = "It really is. BLINK feels different today. Serene.",
                    isSentByMe = false,
                    timestamp = System.currentTimeMillis() - 400000
                )
            )
            for (msg in privateLunaMessages) {
                blinkDao.insertMessage(msg)
            }
        }
    }
}
