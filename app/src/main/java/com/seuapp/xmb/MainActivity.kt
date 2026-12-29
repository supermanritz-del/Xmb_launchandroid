package com.seuapp.xmb

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class GameItem(val title: String, val uriPath: String, val system: String)
data class Category(val name: String, val games: List<GameItem>)

class MainActivity : ComponentActivity() {

    private val categories = listOf(
        Category(
            "Configurações",
            listOf(GameItem("Escolher Pasta de ROMs (SAF)", "", "SYS"))
        ),
        Category(
            "PS1 (DuckStation)",
            listOf(
                GameItem("Crash Bandicoot", "content://...", "PS1"),
                GameItem("Castlevania: Symphony of the Night", "content://...", "PS1")
            )
        ),
        Category(
            "PSP (PPSSPP)",
            listOf(
                GameItem("God of War: Chains of Olympus", "content://...", "PSP"),
                GameItem("Crisis Core: Final Fantasy VII", "content://...", "PSP")
            )
        )
    )

    private var selectedCategoryIndex by mutableIntStateOf(1)
    private var selectedGameIndex by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            XmbScreen(
                categories = categories,
                selectedCat = selectedCategoryIndex,
                selectedGame = selectedGameIndex,
                onSelectCat = { index ->
                    selectedCategoryIndex = index
                    selectedGameIndex = 0
                },
                onLaunch = { index, game ->
                    selectedGameIndex = index
                    launchGame(this, game)
                }
            )
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        val currentGames = categories[selectedCategoryIndex].games
        when (keyCode) {
            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                if (selectedCategoryIndex < categories.size - 1) {
                    selectedCategoryIndex++
                    selectedGameIndex = 0
                }
                return true
            }
            KeyEvent.KEYCODE_DPAD_LEFT -> {
                if (selectedCategoryIndex > 0) {
                    selectedCategoryIndex--
                    selectedGameIndex = 0
                }
                return true
            }
            KeyEvent.KEYCODE_DPAD_DOWN -> {
                if (selectedGameIndex < currentGames.size - 1) {
                    selectedGameIndex++
                }
                return true
            }
            KeyEvent.KEYCODE_DPAD_UP -> {
                if (selectedGameIndex > 0) {
                    selectedGameIndex--
                }
                return true
            }
            KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_ENTER -> {
                if (currentGames.isNotEmpty()) {
                    launchGame(this, currentGames[selectedGameIndex])
                }
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun launchGame(context: Context, game: GameItem) {
        if (game.system == "SYS") {
            Toast.makeText(context, "Em breve: seletor de pastas SAF", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                when (game.system) {
                    "PS1" -> component = ComponentName(
                        "com.github.stenzek.duckstation",
                        "com.github.stenzek.duckstation.EmulationActivity"
                    )
                    "PSP" -> component = ComponentName(
                        "org.ppsspp.ppsspp",
                        "org.ppsspp.ppsspp.PpssppActivity"
                    )
                    else -> return
                }
                data = Uri.parse(game.uriPath)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Emulador não encontrado ou caminho inválido (${game.system})",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}

@Composable
fun XmbScreen(
    categories: List<Category>,
    selectedCat: Int,
    selectedGame: Int,
    onSelectCat: (Int) -> Unit,
    onLaunch: (Int, GameItem) -> Unit
) {
    val bgBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF0A192F), Color(0xFF020C1B))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
            .padding(start = 64.dp, top = 80.dp, end = 48.dp)
    ) {
        // Barra Horizontal (Categorias)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            itemsIndexed(categories) { index, category ->
                val isSelected = index == selectedCat
                val scale by animateFloatAsState(if (isSelected) 1.25f else 0.9f, label = "scale")
                val alpha by animateFloatAsState(if (isSelected) 1f else 0.45f, label = "alpha")

                Text(
                    text = category.name,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier
                        .scale(scale)
                        .alpha(alpha)
                        .clickable { onSelectCat(index) }
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Lista Vertical (Jogos da Categoria Selecionada)
        val currentGames = categories[selectedCat].games
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            itemsIndexed(currentGames) { index, game ->
                val isSelected = index == selectedGame
                Text(
                    text = game.title,
                    color = if (isSelected) Color(0xFF64FFDA) else Color.White.copy(alpha = 0.7f),
                    fontSize = if (isSelected) 20.sp else 16.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.clickable { onLaunch(index, game) }
                )
            }
        }
    }
}
