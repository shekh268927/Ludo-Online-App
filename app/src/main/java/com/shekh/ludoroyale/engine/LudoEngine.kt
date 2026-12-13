package com.shekh.ludoroyale.engine
import kotlin.random.Random

enum class PlayerColor(val displayName: String) { RED("Red"), GREEN("Green"), YELLOW("Yellow"), BLUE("Blue") }
enum class GameMode(val title: String, val entryCoins: Int, val winReward: Int) {
    ONLINE_2P("2 Player Online", 100, 190),
    ONLINE_4P("4 Player Online", 100, 380),
    PRIVATE_ROOM("Private Room", 50, 95),
    BOT_PRACTICE("vs Computer (Free)", 0, 50)
}
data class Token(val id: Int, val step: Int = -1)
data class Player(val id: String, val name: String, val color: PlayerColor, val isBot: Boolean = false, val tokens: List<Token> = List(4) { Token(it, -1) })
data class GridPos(val row: Int, val col: Int)

object LudoBoardMapper {
    val OUTER_PATH = listOf(
        GridPos(6,1),GridPos(6,2),GridPos(6,3),GridPos(6,4),GridPos(6,5),
        GridPos(5,6),GridPos(4,6),GridPos(3,6),GridPos(2,6),GridPos(1,6),GridPos(0,6),GridPos(0,7),GridPos(0,8),
        GridPos(1,8),GridPos(2,8),GridPos(3,8),GridPos(4,8),GridPos(5,8),
        GridPos(6,9),GridPos(6,10),GridPos(6,11),GridPos(6,12),GridPos(6,13),GridPos(6,14),GridPos(7,14),GridPos(8,14),
        GridPos(8,13),GridPos(8,12),GridPos(8,11),GridPos(8,10),GridPos(8,9),
        GridPos(9,8),GridPos(10,8),GridPos(11,8),GridPos(12,8),GridPos(13,8),GridPos(14,8),GridPos(14,7),GridPos(14,6),
        GridPos(13,6),GridPos(12,6),GridPos(11,6),GridPos(10,6),GridPos(9,6),
        GridPos(8,5),GridPos(8,4),GridPos(8,3),GridPos(8,2),GridPos(8,1),GridPos(8,0),GridPos(7,0),GridPos(6,0)
    )
    val START_OFFSETS = mapOf(PlayerColor.RED to 0, PlayerColor.GREEN to 13, PlayerColor.YELLOW to 26, PlayerColor.BLUE to 39)
    val SAFE_GLOBAL_INDICES = setOf(0, 8, 13, 21, 26, 34, 39, 47)
    private val HOME_STRETCH = mapOf(
        PlayerColor.RED to listOf(GridPos(7,1),GridPos(7,2),GridPos(7,3),GridPos(7,4),GridPos(7,5),GridPos(7,6)),
        PlayerColor.GREEN to listOf(GridPos(1,7),GridPos(2,7),GridPos(3,7),GridPos(4,7),GridPos(5,7),GridPos(6,7)),
        PlayerColor.YELLOW to listOf(GridPos(7,13),GridPos(7,12),GridPos(7,11),GridPos(7,10),GridPos(7,9),GridPos(7,8)),
        PlayerColor.BLUE to listOf(GridPos(13,7),GridPos(12,7),GridPos(11,7),GridPos(10,7),GridPos(9,7),GridPos(8,7))
    )
    private val YARD_SLOTS = mapOf(
        PlayerColor.RED to listOf(GridPos(2,2),GridPos(2,3),GridPos(3,2),GridPos(3,3)),
        PlayerColor.GREEN to listOf(GridPos(2,11),GridPos(2,12),GridPos(3,11),GridPos(3,12)),
        PlayerColor.YELLOW to listOf(GridPos(11,11),GridPos(11,12),GridPos(12,11),GridPos(12,12)),
        PlayerColor.BLUE to listOf(GridPos(11,2),GridPos(11,3),GridPos(12,2),GridPos(12,3))
    )
    fun toGlobalIndex(color: PlayerColor, step: Int): Int? = if (step in 0..50) ((START_OFFSETS[color] ?: 0) + step) % 52 else null
    fun getGridPosition(color: PlayerColor, tokenId: Int, step: Int): GridPos = when {
        step < 0 -> YARD_SLOTS[color]!![tokenId]
        step <= 50 -> OUTER_PATH[toGlobalIndex(color, step)!!]
        else -> HOME_STRETCH[color]!![(step - 51).coerceIn(0, 5)]
    }
}

object LudoRules {
    fun rollDice(): Int = Random.nextInt(1, 7)
    fun getValidTokenIds(player: Player, dice: Int): List<Int> = player.tokens.filter {
        when { it.step == 56 -> false; it.step == -1 -> dice == 6; else -> it.step + dice <= 56 }
    }.map { it.id }

    fun chooseBestBotMove(players: List<Player>, botIndex: Int, dice: Int): Int? {
        val bot = players[botIndex]
        val valid = getValidTokenIds(bot, dice)
        if (valid.isEmpty()) return null
        for (id in valid) {
            val t = bot.tokens[id]
            val next = if (t.step == -1) 0 else t.step + dice
            if (next == 56) return id
            val g = LudoBoardMapper.toGlobalIndex(bot.color, next)
            if (g != null && g !in LudoBoardMapper.SAFE_GLOBAL_INDICES) {
                val hit = players.filterIndexed { i, _ -> i != botIndex }.any { opp ->
                    opp.tokens.any { LudoBoardMapper.toGlobalIndex(opp.color, it.step) == g }
                }
                if (hit) return id
            }
        }
        return valid.maxByOrNull { bot.tokens[it].step }
    }
}
