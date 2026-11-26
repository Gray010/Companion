package com.gray010.companion

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gray010.companion.brain.Rules
import kotlinx.coroutines.delay

private val Paper = Color(0xFFFEF8EE) // matches the background of his Boo art

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val actions = Actions(applicationContext)
        val prefs = getSharedPreferences("boo", Context.MODE_PRIVATE)
        setContent {
            MaterialTheme(lightColorScheme(primary = SkyDeep, background = Paper, surface = Paper)) {
                PetScreen(
                    actions = actions,
                    initialName = prefs.getString("name", "Boo") ?: "Boo",
                    onRename = { prefs.edit().putString("name", it).apply() },
                )
            }
        }
    }
}

@Composable
private fun PetScreen(actions: Actions, initialName: String, onRename: (String) -> Unit) {
    var name by remember { mutableStateOf(initialName) }
    var reply by remember { mutableStateOf(Reply("Hey. What do you need?")) }
    var input by remember { mutableStateOf("") }
    var lastCommand by remember { mutableStateOf("") }
    var renaming by remember { mutableStateOf(false) }

    fun ask(text: String) {
        lastCommand = text
        reply = actions.run(Rules.parse(text))
    }

    // Ask for a permission the action needs, then retry the same command once.
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        reply = if (ok) actions.run(Rules.parse(lastCommand)) else Reply("Fine. Can't do it without that though.", Mood.Sassy)
    }
    LaunchedEffect(reply) { reply.needs?.let { permission.launch(it) } }

    // Confirm card: cancels itself after 10 s of silence.
    LaunchedEffect(reply) {
        if (reply.confirm.isNotEmpty()) {
            delay(10_000)
            reply = Reply("Cancelled. Nothing happened.")
        }
    }

    Column(
        Modifier.fillMaxSize().background(Paper).safeDrawingPadding().imePadding().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            name, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Ink,
            modifier = Modifier.clickable(onClickLabel = "Rename") { renaming = true }.padding(8.dp),
        )
        TextButton(onClick = { ask("what did i miss") }) { Text("Catch up", color = SkyDeep) }
        Spacer(Modifier.weight(1f))
        SpeechBubble(reply.text)
        Boo(reply.mood, name, Modifier.size(280.dp))
        Spacer(Modifier.weight(1f))

        if (reply.confirm.isNotEmpty()) {
            ConfirmCard(reply.confirm, onPick = { reply = Reply(it.run(), Mood.Happy) }, onCancel = { reply = Reply("Cancelled.") })
        } else {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Tell $name…") },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { if (input.isNotBlank()) { ask(input); input = "" } }),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    if (renaming) RenameDialog(name, onDone = { new ->
        renaming = false
        if (new.isNotBlank()) { name = new.trim(); onRename(name); reply = Reply("$name. I like it.", Mood.Happy) }
    })
}

@Composable
private fun SpeechBubble(text: String) {
    Text(
        text, color = Ink, fontSize = 18.sp,
        modifier = Modifier
            .padding(bottom = 12.dp)
            .background(Color.White, RoundedCornerShape(20.dp))
            .padding(horizontal = 18.dp, vertical = 12.dp),
    )
}

@Composable
private fun ConfirmCard(options: List<Option>, onPick: (Option) -> Unit, onCancel: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(20.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { opt ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(opt.label, fontWeight = FontWeight.Bold, color = Ink, fontSize = 17.sp)
                    Text(opt.detail, color = Ink.copy(alpha = 0.7f), fontSize = 14.sp)
                }
                Button(onClick = { onPick(opt) }, colors = ButtonDefaults.buttonColors(containerColor = SkyDeep), modifier = Modifier.height(48.dp)) {
                    Text("Do it")
                }
            }
        }
        OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) { Text("Cancel") }
    }
}

@Composable
private fun RenameDialog(current: String, onDone: (String) -> Unit) {
    var text by remember { mutableStateOf(current) }
    AlertDialog(
        onDismissRequest = { onDone("") },
        title = { Text("Rename your cat") },
        text = { OutlinedTextField(text, { text = it.take(20) }, singleLine = true) },
        confirmButton = { TextButton(onClick = { onDone(text) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = { onDone("") }) { Text("Cancel") } },
    )
}
