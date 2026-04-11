package np.com.prabeshghimire.apps.tictactoe

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        super.onCreate(savedInstanceState)
        sharedPreferences = getSharedPreferences("settings", MODE_PRIVATE)
        
        if (sharedPreferences.getBoolean("initial_attempt", true)) {
            sharedPreferences.edit().apply {
                putBoolean("initial_attempt", false)
                putInt("player_1_img_with_friend", R.drawable.ic_boy_3)
                putInt("player_1_img_with_bot", R.drawable.ic_boy_3)
                putInt("player_2_img_with_friend", R.drawable.ic_girl_2)
                putInt("player_2_img_with_bot", R.drawable.ic_computer)
                putInt("player_1_flag", R.drawable.circle_blue)
                putInt("player_1_score_background", R.color.blue)
                putInt("player_2_flag", R.drawable.cross_lightgreen)
                putInt("player_2_score_background", R.color.lightgreen)
                apply()
            }
        }

        setContent {
            MainScreen()
        }
    }

    @Composable
    fun MainScreen() {
        var selectedTab by remember { mutableIntStateOf(0) }
        var showSettings by remember { mutableStateOf(false) }

        Scaffold(
            bottomBar = {
                CustomBottomNavigation(selectedTab) { 
                    if (it == 2) showSettings = true
                    else selectedTab = it 
                }
            },
            containerColor = Color(0xFFF8F9FA)
        ) { padding ->
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(24.dp))
                    GamePreviewGrid()
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    Text(
                        text = "Play the",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1A1A)
                    )
                    Text(
                        text = buildAnnotatedString {
                            withStyle(style = SpanStyle(color = Color(0xFF0052D4), fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)) {
                                append("Ultimate ")
                            }
                            append("Game")
                        },
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1A1A)
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = "Challenge friends or conquer the AI in\nthis kinetic playroom.",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        lineHeight = 20.sp
                    )
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    MenuCard(
                        title = "Single Player",
                        subtitle = "Battle against our advanced AI engine",
                        icon = painterResource(id = R.drawable.ic_computer),
                        backgroundColor = Color.White,
                        contentColor = Color.Black,
                        iconBackgroundColor = Color(0xFFE8EAF6),
                        iconColor = Color(0xFF3F51B5),
                        onClick = {
                            startActivity(Intent(this@MainActivity, ComputerActivity::class.java))
                        }
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    MenuCard(
                        title = "Multi-player",
                        subtitle = "Play locally with a friend nearby",
                        icon = painterResource(id = R.drawable.ic_boy_1), // Using boy icon as placeholder for group
                        backgroundColor = Color(0xFF0052D4),
                        contentColor = Color.White,
                        iconBackgroundColor = Color(0x33FFFFFF),
                        iconColor = Color.White,
                        onClick = {
                            startActivity(Intent(this@MainActivity, FriendActivity::class.java))
                        }
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    JoinRoomCard()
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        StatsCard(
                            modifier = Modifier.weight(1.5f),
                            label = "GLOBAL RANK",
                            value = "#1,402",
                            subValue = "Top 5%",
                            backgroundColor = Color(0xFFF9F1D0)
                        )
                        StatsCard(
                            modifier = Modifier.weight(1f),
                            label = "WINS",
                            value = "42",
                            subValue = "",
                            backgroundColor = Color(0xFFE9ECEF)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                }

                if (showSettings) {
                    SettingsBottomSheet(
                        onDismiss = { showSettings = false },
                        onAvatarSelected = { resId, isP1 ->
                            if (isP1) {
                                sharedPreferences.edit()
                                    .putInt("player_1_img_with_friend", resId)
                                    .putInt("player_1_img_with_bot", resId).apply()
                            } else {
                                sharedPreferences.edit().putInt("player_2_img_with_friend", resId).apply()
                            }
                        },
                        onFlagSelected = { flagRes, colorRes, isP1 ->
                            val keyFlag = if (isP1) "player_1_flag" else "player_2_flag"
                            val keyColor = if (isP1) "player_1_score_background" else "player_2_score_background"
                            sharedPreferences.edit().putInt(keyFlag, flagRes).putInt(keyColor, colorRes).apply()
                        }
                    )
                }
            }
        }
    }

    @Composable
    fun GamePreviewGrid() {
        Box(
            modifier = Modifier
                .size(140.dp)
                .background(Color(0xFFF1F3F5), RoundedCornerShape(24.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxSize()) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    GridCircle(Color(0xFF8E99F3), true) // X
                    GridCircle(Color.White, false)
                    GridCircle(Color(0xFFFF8A80), false, true) // O
                }
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    GridCircle(Color.White, false)
                    GridCircle(Color(0xFF8E99F3), true) // X
                    GridCircle(Color.White, false)
                }
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    GridCircle(Color(0xFFFF8A80), false, true) // O
                    GridCircle(Color.White, false)
                    GridCircle(Color(0xFF8E99F3), true) // X
                }
            }
        }
    }

    @Composable
    fun GridCircle(color: Color, isX: Boolean = false, isO: Boolean = false) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(color),
            contentAlignment = Alignment.Center
        ) {
            if (isX) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_cross),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color.White
                )
            } else if (isO) {
                Canvas(modifier = Modifier.size(12.dp)) {
                    drawCircle(color = Color(0xFFB71C1C), radius = size.minDimension / 2)
                }
            }
        }
    }

    @Composable
    fun MenuCard(
        title: String,
        subtitle: String,
        icon: androidx.compose.ui.graphics.painter.Painter,
        backgroundColor: Color,
        contentColor: Color,
        iconBackgroundColor: Color,
        iconColor: Color,
        onClick: () -> Unit
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() },
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = backgroundColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Background decorations (like the large X in the screenshot)
                if (backgroundColor == Color.White) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_cross),
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 10.dp, y = 10.dp)
                            .size(80.dp),
                        tint = Color(0xFFF1F3F5)
                    )
                } else {
                    Canvas(modifier = Modifier.align(Alignment.BottomEnd).offset(x = 20.dp, y = 20.dp).size(100.dp)) {
                        drawCircle(color = Color.White.copy(alpha = 0.1f), radius = size.minDimension / 1.5f)
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(iconBackgroundColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = iconColor)
                    }
                    Column {
                        Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = contentColor)
                        Text(subtitle, fontSize = 12.sp, color = contentColor.copy(alpha = 0.7f))
                    }
                }
            }
        }
    }

    @Composable
    fun JoinRoomCard() {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFCDD2)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFB71C1C).copy(alpha = 0.8f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_tic_tac_toe),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Join Room", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB71C1C))
                    Text("Connect online using a secret code", fontSize = 11.sp, color = Color(0xFFB71C1C).copy(alpha = 0.7f))
                }
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color(0xFFB71C1C))
            }
        }
    }

    @Composable
    fun StatsCard(modifier: Modifier, label: String, value: String, subValue: String, backgroundColor: Color) {
        Card(
            modifier = modifier.height(80.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = backgroundColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
                    if (subValue.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(subValue, fontSize = 10.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 4.dp))
                    }
                }
            }
        }
    }

    @Composable
    fun CustomBottomNavigation(selectedTab: Int, onTabSelected: (Int) -> Unit) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp, start = 24.dp, end = 24.dp)
                .height(72.dp)
                .shadow(8.dp, RoundedCornerShape(36.dp)),
            shape = RoundedCornerShape(36.dp),
            color = Color.White
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavItem(
                    icon = if (selectedTab == 0) Icons.Filled.Home else Icons.Outlined.Home,
                    label = "HOME",
                    isSelected = selectedTab == 0,
                    onClick = { onTabSelected(0) }
                )
                BottomNavItem(
                    icon = if (selectedTab == 1) Icons.Filled.History else Icons.Outlined.History,
                    label = "HISTORY",
                    isSelected = selectedTab == 1,
                    onClick = { onTabSelected(1) }
                )
                BottomNavItem(
                    icon = if (selectedTab == 2) Icons.Filled.Settings else Icons.Outlined.Settings,
                    label = "SETTINGS",
                    isSelected = selectedTab == 2,
                    onClick = { onTabSelected(2) }
                )
            }
        }
    }

    @Composable
    fun BottomNavItem(icon: ImageVector, label: String, isSelected: Boolean, onClick: () -> Unit) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .clickable { onClick() }
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 56.dp, height = 32.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) Color(0xFF4A7CFA) else Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = label,
                    tint = if (isSelected) Color.White else Color.Gray,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color(0xFF4A7CFA) else Color.Gray
            )
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun SettingsBottomSheet(
        onDismiss: () -> Unit,
        onAvatarSelected: (Int, Boolean) -> Unit,
        onFlagSelected: (Int, Int, Boolean) -> Unit
    ) {
        ModalBottomSheet(onDismissRequest = onDismiss) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text("Settings", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                
                Text("Select Avatar (Long press for Player 2)")
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    val avatars = listOf(R.drawable.ic_boy_1, R.drawable.ic_boy_2, R.drawable.ic_boy_3, R.drawable.ic_boy_4)
                    avatars.forEach { resId ->
                        AvatarItem(resId, onAvatarSelected)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    val avatars = listOf(R.drawable.ic_girl_1, R.drawable.ic_girl_2, R.drawable.ic_girl_3, R.drawable.ic_girl_4)
                    avatars.forEach { resId ->
                        AvatarItem(resId, onAvatarSelected)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("Select Flag Color (Long press for Player 2)")
                // Add color selections here similarly
                
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { startInfoActivity("privacy.html") }, modifier = Modifier.fillMaxWidth()) { Text("Privacy Policy") }
                Button(onClick = { startInfoActivity("terms.html") }, modifier = Modifier.fillMaxWidth()) { Text("Terms of Service") }
                Button(onClick = { startInfoActivity("credits.html") }, modifier = Modifier.fillMaxWidth()) { Text("Credits") }
                
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    @Composable
    fun AvatarItem(resId: Int, onAvatarSelected: (Int, Boolean) -> Unit) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = null,
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .clickable { onAvatarSelected(resId, true) }
        )
    }

    private fun startInfoActivity(fileName: String) {
        val intent = Intent(this, InfoActivity::class.java)
        intent.putExtra("info", fileName)
        startActivity(intent)
        overridePendingTransition(0, 0)
    }
}
