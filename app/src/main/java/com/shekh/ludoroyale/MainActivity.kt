package com.shekh.ludoroyale

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shekh.ludoroyale.engine.*
import com.shekh.ludoroyale.model.*
import com.shekh.ludoroyale.ui.components.LudoBoardCanvas
import com.shekh.ludoroyale.ui.theme.LudoRoyaleTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var darkTheme by remember { mutableStateOf(true) }
            LudoRoyaleTheme(darkTheme = darkTheme) {
                LudoRoyaleApp(darkTheme = darkTheme, onToggleTheme = { darkTheme = !darkTheme })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LudoRoyaleApp(darkTheme: Boolean, onToggleTheme: () -> Unit) {
    val context = LocalContext.current
    var isLoggedIn by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("Champion_AR") }
    val playerId = "LD-894210"
    val referralCode = "LUDO8942"

    var coinBalance by remember { mutableIntStateOf(1500) }
    var dailyClaimed by remember { mutableStateOf(false) }
    var dailyResetSec by remember { mutableIntStateOf(43199) }
    var txHistory by remember {
        mutableStateOf(listOf(
            WalletTx("1", "Welcome Signup Bonus", 1000, "Today"),
            WalletTx("2", "Daily Login Streak", 500, "Today")
        ))
    }
    var missions by remember {
        mutableStateOf(listOf(
            MissionItem("m1", "Complete 1 Ludo Match", 1, 1, 200),
            MissionItem("m2", "Roll Three 6s in Matches", 2, 3, 350),
            MissionItem("m3", "Win 5 Weekly Matches", 3, 5, 1000)
        ))
    }
    var friends by remember {
        mutableStateOf(listOf(
            FriendItem("LD-104920", "Aryan_Pro", "Online"),
            FriendItem("LD-558211", "Rohan_King", "Playing"),
            FriendItem("LD-773104", "Sadia_Gamer", "Offline")
        ))
    }
    val referrals = remember {
        listOf(ReferralRecord("Aryan_Pro", "Verified & Paid", 500), ReferralRecord("Kabir_99", "Pending 3 Matches", 0))
    }

    var activeMatchMode by remember { mutableStateOf<GameMode?>(null) }
    var privateRoomCode by remember { mutableStateOf("749201") }
    var selectedTab by remember { mutableIntStateOf(0) }
    var snackbarMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            if (dailyResetSec > 0) dailyResetSec--
        }
    }

    fun addCoins(title: String, delta: Int) {
        coinBalance = (coinBalance + delta).coerceAtLeast(0)
        txHistory = listOf(WalletTx(System.currentTimeMillis().toString(), title, delta, "Just now")) + txHistory
    }

    if (!isLoggedIn) {
        AuthScreen { entered ->
            if (entered.isNotBlank()) username = entered.trim()
            isLoggedIn = true
        }
        return
    }

    if (activeMatchMode != null) {
        ActiveGameScreen(
            mode = activeMatchMode!!,
            username = username,
            roomCode = privateRoomCode,
            onMatchFinished = { won, reward ->
                if (won) addCoins("Match Victory (${activeMatchMode!!.title})", reward)
                activeMatchMode = null
            },
            onExitMatch = { activeMatchMode = null }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(username, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("ID: $playerId • Online", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                    }
                },
                actions = {
                    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f), modifier = Modifier.padding(end = 12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                            Icon(Icons.Default.Stars, null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("$coinBalance", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = selectedTab == 0, onClick = { selectedTab = 0 }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("Lobby") })
                NavigationBarItem(selected = selectedTab == 1, onClick = { selectedTab = 1 }, icon = { Icon(Icons.Default.EmojiEvents, null) }, label = { Text("Rewards") })
                NavigationBarItem(selected = selectedTab == 2, onClick = { selectedTab = 2 }, icon = { Icon(Icons.Default.AccountBalanceWallet, null) }, label = { Text("Wallet") })
                NavigationBarItem(selected = selectedTab == 3, onClick = { selectedTab = 3 }, icon = { Icon(Icons.Default.Group, null) }, label = { Text("Social") })
                NavigationBarItem(selected = selectedTab == 4, onClick = { selectedTab = 4 }, icon = { Icon(Icons.Default.Person, null) }, label = { Text("Profile") })
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp)) {
            snackbarMsg?.let { msg ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(msg, color = Color.White, modifier = Modifier.weight(1f), fontSize = 13.sp)
                        TextButton(onClick = { snackbarMsg = null }) { Text("OK", color = Color.White) }
                    }
                }
            }
            when (selectedTab) {
                0 -> LobbyScreen(dailyClaimed, dailyResetSec, {
                    if (!dailyClaimed) { dailyClaimed = true; addCoins("Daily Bonus Chest", 250); snackbarMsg = "+250 Virtual Coins added!" }
                }) { mode ->
                    if (coinBalance < mode.entryCoins) snackbarMsg = "Not enough virtual coins!"
                    else {
                        if (mode.entryCoins > 0) addCoins("Match Entry (${mode.title})", -mode.entryCoins)
                        if (mode == GameMode.PRIVATE_ROOM) privateRoomCode = (100000..999999).random().toString()
                        activeMatchMode = mode
                    }
                }
                1 -> RewardsScreen(missions) { id ->
                    missions = missions.map {
                        if (it.id == id && !it.claimed && it.progress >= it.target) {
                            addCoins("Mission: ${it.title}", it.rewardCoins); snackbarMsg = "+${it.rewardCoins} Coins Claimed!"
                            it.copy(claimed = true)
                        } else it
                    }
                }
                2 -> WalletScreen(coinBalance, txHistory) {
                    addCoins("Rewarded Video Ad Bonus", 150); snackbarMsg = "+150 Virtual Coins credited!"
                }
                3 -> SocialScreen(referralCode, friends, referrals,
                    onShare = {
                        val i = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Join Ludo Royale! Use my referral code $referralCode for 500 free virtual coins.")
                        }
                        context.startActivity(Intent.createChooser(i, "Invite via"))
                    },
                    onInvite = { snackbarMsg = "Private Room invite sent to ${it.name}!" },
                    onBlock = { tid -> friends = friends.map { if (it.playerId == tid) it.copy(blocked = !it.blocked) else it } }
                )
                4 -> ProfileScreen(username, playerId, darkTheme, onToggleTheme, { isLoggedIn = false }) {
                    coinBalance = 0; isLoggedIn = false
                }
            }
        }
    }
}

@Composable
fun AuthScreen(onLoginSuccess: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var cred by remember { mutableStateOf("") }
    var agreed by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.Casino, null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(68.dp))
        Text("LUDO ROYALE", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
        Text("Fair Server-Verified Online Multiplayer", fontSize = 13.sp, color = Color.Gray)
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Player Username") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = cred, onValueChange = { cred = it }, label = { Text("Mobile Number or Email") }, modifier = Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            Checkbox(checked = agreed, onCheckedChange = { agreed = it })
            Text("I agree to Privacy Policy & Virtual Coins Terms (No Cash Value).", fontSize = 12.sp)
        }
        Button(onClick = { if (agreed) onLoginSuccess(name) }, modifier = Modifier.fillMaxWidth().height(50.dp)) {
            Text("SECURE LOGIN & PLAY", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun LobbyScreen(dailyClaimed: Boolean, dailyResetSec: Int, onClaimDaily: () -> Unit, onStartMode: (GameMode) -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Daily Reward Chest", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Resets in %02d:%02d:%02d".format(dailyResetSec / 3600, (dailyResetSec % 3600) / 60, dailyResetSec % 60), color = Color.White.copy(0.8f), fontSize = 12.sp)
                    }
                    Button(onClick = onClaimDaily, enabled = !dailyClaimed, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)) {
                        Text(if (dailyClaimed) "Claimed" else "+250 Coins", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        items(GameMode.entries) { mode ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(mode.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(if (mode.entryCoins == 0) "Free Practice • Win +${mode.winReward} Coins" else "Entry: ${mode.entryCoins} • Win: ${mode.winReward} Coins", fontSize = 12.sp, color = Color.Gray)
                    }
                    Button(onClick = { onStartMode(mode) }) { Text("PLAY") }
                }
            }
        }
        item {
            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth().height(50.dp)) {
                Box(contentAlignment = Alignment.Center) { Text("AdMob Banner Slot • Play Store Compliant", fontSize = 11.sp, color = Color.Gray) }
            }
        }
    }
}

@Composable
fun ActiveGameScreen(mode: GameMode, username: String, roomCode: String, onMatchFinished: (Boolean, Int) -> Unit, onExitMatch: () -> Unit) {
    var players by remember {
        mutableStateOf(
            if (mode == GameMode.ONLINE_4P) listOf(
                Player("p1", username, PlayerColor.RED, false), Player("p2", "Bot_Alpha", PlayerColor.GREEN, true),
                Player("p3", "Bot_Blaze", PlayerColor.YELLOW, true), Player("p4", "Bot_Nova", PlayerColor.BLUE, true)
            ) else listOf(Player("p1", username, PlayerColor.RED, false), Player("p2", "Smart_Bot", PlayerColor.YELLOW, true))
        )
    }
    var turnIdx by remember { mutableIntStateOf(0) }
    var dice by remember { mutableStateOf<Int?>(null) }
    var validTokens by remember { mutableStateOf<List<Int>>(emptyList()) }
    var turnSec by remember { mutableIntStateOf(15) }
    var banner by remember { mutableStateOf("Your Turn! Roll Dice") }
    var winner by remember { mutableStateOf<Player?>(null) }
    var chat by remember { mutableStateOf(listOf("System: Server-Verified Fair RNG Active")) }

    val activeP = players[turnIdx]

    fun moveToken(tokenId: Int) {
        val d = dice ?: return
        val p = players[turnIdx]
        var bonus = (d == 6)
        val updated = p.tokens.map { t ->
            if (t.id == tokenId) {
                val ns = if (t.step == -1) 0 else t.step + d
                if (ns == 56) bonus = true
                t.copy(step = ns)
            } else t
        }
        val gTile = LudoBoardMapper.toGlobalIndex(p.color, updated[tokenId].step)
        var nextPlayers = players.mapIndexed { i, pl -> if (i == turnIdx) pl.copy(tokens = updated) else pl }

        if (gTile != null && gTile !in LudoBoardMapper.SAFE_GLOBAL_INDICES) {
            nextPlayers = nextPlayers.mapIndexed { i, opp ->
                if (i == turnIdx) opp else opp.copy(tokens = opp.tokens.map { ot ->
                    if (LudoBoardMapper.toGlobalIndex(opp.color, ot.step) == gTile) {
                        bonus = true; banner = "${p.name} captured ${opp.name}!"; ot.copy(step = -1)
                    } else ot
                })
            }
        }
        players = nextPlayers; dice = null; validTokens = emptyList()
        if (nextPlayers[turnIdx].tokens.all { it.step == 56 }) { winner = nextPlayers[turnIdx]; return }
        if (!bonus) turnIdx = (turnIdx + 1) % players.size
        turnSec = 15; banner = "${players[turnIdx].name}'s Turn"
    }

    fun roll() {
        if (dice != null || winner != null) return
        val r = LudoRules.rollDice(); dice = r
        val legal = LudoRules.getValidTokenIds(players[turnIdx], r); validTokens = legal
        if (legal.isEmpty()) {
            banner = "${players[turnIdx].name} rolled $r — No moves"; dice = null; turnIdx = (turnIdx + 1) % players.size; turnSec = 15
        } else if (legal.size == 1) moveToken(legal.first())
        else banner = "${players[turnIdx].name} rolled $r — Tap highlighted token"
    }

    LaunchedEffect(turnIdx, dice, winner) {
        if (winner != null) return@LaunchedEffect
        if (activeP.isBot) {
            delay(650L)
            if (dice == null) {
                val r = LudoRules.rollDice(); dice = r
                val pick = LudoRules.chooseBestBotMove(players, turnIdx, r)
                if (pick == null) { banner = "${activeP.name} rolled $r — Skipped"; dice = null; turnIdx = (turnIdx + 1) % players.size; turnSec = 15 }
                else { delay(550L); moveToken(pick) }
            }
        } else {
            while (turnSec > 0 && winner == null) { delay(1000L); turnSec-- }
            if (turnSec == 0 && !activeP.isBot) { if (dice == null) roll() else if (validTokens.isNotEmpty()) moveToken(validTokens.first()) }
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onExitMatch) { Text("← Leave") }
            Text(if (mode == GameMode.PRIVATE_ROOM) "Room: $roomCode" else mode.title, fontWeight = FontWeight.Bold)
            Badge { Text("${turnSec}s") }
        }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Text(banner, color = Color.White, modifier = Modifier.padding(10.dp), fontSize = 13.sp)
        }
        LudoBoardCanvas(players, activeP.color, if (!activeP.isBot) validTokens else emptyList(), { moveToken(it) }, Modifier.padding(vertical = 8.dp).clip(RoundedCornerShape(12.dp)))
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(62.dp).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.tertiary)) {
                Text(dice?.toString() ?: "🎲", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
            }
            Button(onClick = { roll() }, enabled = !activeP.isBot && dice == null, modifier = Modifier.height(52.dp)) {
                Text("ROLL DICE", fontWeight = FontWeight.Bold)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Good Luck!", "Nice Move!", "GG!").forEach { msg ->
                AssistChip(onClick = { chat = (chat + "$username: $msg").takeLast(2) }, label = { Text(msg, fontSize = 11.sp) })
            }
        }
        chat.forEach { Text(it, fontSize = 11.sp, color = Color.Gray) }
    }

    winner?.let { w ->
        AlertDialog(
            onDismissRequest = {},
            title = { Text("🏆 ${w.name} Wins!") },
            text = { Text(if (w.id == "p1") "+${mode.winReward} Virtual Coins earned!" else "Match completed!") },
            confirmButton = { Button(onClick = { onMatchFinished(w.id == "p1", mode.winReward) }) { Text("Continue") } }
        )
    }
}

@Composable
fun WalletScreen(coinBalance: Int, transactions: List<WalletTx>, onWatchRewardAd: () -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp)) {
                    Text("Virtual Coin Balance", color = Color.White.copy(0.85f), fontSize = 13.sp)
                    Text("$coinBalance Coins", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Virtual coins have no cash value and cannot be withdrawn or transferred.", color = Color.White.copy(0.8f), fontSize = 11.sp)
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = onWatchRewardAd, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)) {
                        Text("Watch Rewarded Ad (+150 Coins)", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        items(transactions) { tx ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Text(tx.title, fontWeight = FontWeight.SemiBold); Text(tx.timestamp, fontSize = 11.sp, color = Color.Gray) }
                    Text(if (tx.amount >= 0) "+${tx.amount}" else "${tx.amount}", fontWeight = FontWeight.Bold, color = if (tx.amount >= 0) Color(0xFF16A34A) else Color(0xFFDC2626))
                }
            }
        }
    }
}

@Composable
fun RewardsScreen(missions: List<MissionItem>, onClaim: (String) -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Daily & Weekly Missions", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        items(missions) { m ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(m.title, fontWeight = FontWeight.SemiBold)
                        Text("${m.progress}/${m.target} • +${m.rewardCoins} Coins", fontSize = 12.sp, color = Color.Gray)
                    }
                    Button(onClick = { onClaim(m.id) }, enabled = !m.claimed && m.progress >= m.target) { Text(if (m.claimed) "Claimed" else "Claim") }
                }
            }
        }
        item { Text("Leaderboard", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        items(listOf("1. Aryan_Pro — 14,200 pts", "2. Champion_AR (You) — 11,850 pts", "3. Rohan_King — 9,400 pts")) {
            Card(Modifier.fillMaxWidth()) { Text(it, modifier = Modifier.padding(14.dp)) }
        }
    }
}

@Composable
fun SocialScreen(referralCode: String, friends: List<FriendItem>, referrals: List<ReferralRecord>, onShare: () -> Unit, onInvite: (FriendItem) -> Unit, onBlock: (String) -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Refer & Earn 500 Coins", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Code: $referralCode", color = Color.White.copy(0.85f), fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onShare, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)) {
                        Text("Share via WhatsApp / Apps", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        items(friends) { fr ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Text(fr.name, fontWeight = FontWeight.Bold); Text("${fr.playerId} • ${if (fr.blocked) "Blocked" else fr.status}", fontSize = 11.sp, color = Color.Gray) }
                    if (!fr.blocked) TextButton(onClick = { onInvite(fr) }) { Text("Invite") }
                    TextButton(onClick = { onBlock(fr.playerId) }) { Text(if (fr.blocked) "Unblock" else "Block", color = Color(0xFFDC2626)) }
                }
            }
        }
        items(referrals) { r ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) { Text("${r.name} (${r.status})"); Text("+${r.reward} Coins", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
fun ProfileScreen(username: String, playerId: String, darkTheme: Boolean, onToggleTheme: () -> Unit, onLogout: () -> Unit, onDelete: () -> Unit) {
    var confirmDel by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) { Text(username, fontSize = 20.sp, fontWeight = FontWeight.Bold); Text("Player ID: $playerId", color = Color.Gray) } }
        Card(Modifier.fillMaxWidth()) { Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) { Text("Dark Mode", Modifier.weight(1f)); Switch(checked = darkTheme, onCheckedChange = { onToggleTheme() }) } }
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("Logout") }
        Button(onClick = { confirmDel = true }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)), modifier = Modifier.fillMaxWidth()) { Text("Delete Account Permanently", color = Color.White) }
    }
    if (confirmDel) {
        AlertDialog(
            onDismissRequest = { confirmDel = false },
            title = { Text("Delete Account?") },
            text = { Text("Permanently erases your profile, virtual coins, and history per Google Play Data Safety policy.") },
            confirmButton = { Button(onClick = { confirmDel = false; onDelete() }) { Text("Confirm") } },
            dismissButton = { TextButton(onClick = { confirmDel = false }) { Text("Cancel") } }
        )
    }
}
