package com.shekh.ludoroyale.model

data class WalletTx(val id: String, val title: String, val amount: Int, val timestamp: String)
data class MissionItem(val id: String, val title: String, val progress: Int, val target: Int, val rewardCoins: Int, val claimed: Boolean = false)
data class FriendItem(val playerId: String, val name: String, val status: String, val blocked: Boolean = false)
data class ReferralRecord(val name: String, val status: String, val reward: Int)
