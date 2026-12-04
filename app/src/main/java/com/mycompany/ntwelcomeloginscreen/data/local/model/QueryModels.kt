// NT42 prototype - read-only results of the join queries in MessageDao and CommunicationChannelDao.
package com.mycompany.ntwelcomeloginscreen.data.local.model

/** One chat message plus who sent it. */
data class MessageWithSender(
    val messageId: String,
    val channelId: String,
    val senderUserId: String,
    val messageText: String,
    val sentAt: Long,
    val senderName: String,
    val senderRole: String
)

/** A chat channel row for the Chats list. */
data class ChannelSummary(
    val channelId: String,
    val channelName: String,
    val latestMessage: String?
)
