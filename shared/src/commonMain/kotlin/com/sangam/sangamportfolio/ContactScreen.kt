package com.sangam.sangamportfolio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sangam.sangamportfolio.assets.*
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.Font

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ContactScreen(back: () -> Unit, open: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    val client = remember { contactClient() }
    val service = remember(client) { ContactService(client) }
    DisposableEffect(client) { onDispose { client.close() } }
    val focus = LocalFocusManager.current
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }
    var sending by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var sent by rememberSaveable { mutableStateOf(false) }
    val form = ContactForm(name, email, message)
    val invalid = if (submitted) form.validate() else null
    val inputStyle = TextStyle(fontFamily = FontFamily(Font(Res.font.poppins)), fontSize = 15.sp)

    PageLayout("Send mail", back) {
        Column(
            Modifier.widthIn(max = 600.dp).fillMaxWidth().imePadding()
                .verticalScroll(rememberScrollState()).padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(CONTACT_EMAIL, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; error = null },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Your name") },
                singleLine = true,
                enabled = !sending,
                textStyle = inputStyle,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                isError = invalid == FormError.NAME,
                supportingText = if (invalid == FormError.NAME) ({ Text("Enter your name.") }) else null,
            )
            val emailError = invalid == FormError.EMAIL_MISSING || invalid == FormError.EMAIL_INVALID
            OutlinedTextField(
                value = email,
                onValueChange = { email = it; error = null },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Your email address") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                singleLine = true,
                enabled = !sending,
                textStyle = inputStyle,
                isError = emailError,
                supportingText = if (emailError) ({
                    Text(
                        if (invalid == FormError.EMAIL_MISSING) "Enter your email address."
                        else "Enter a supported address, such as Gmail or Outlook, or use your mail app."
                    )
                }) else null,
            )
            OutlinedTextField(
                value = message,
                onValueChange = { message = it; error = null },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Your message") },
                minLines = 5,
                maxLines = 10,
                enabled = !sending,
                textStyle = inputStyle,
                isError = invalid == FormError.MESSAGE,
                supportingText = if (invalid == FormError.MESSAGE) ({ Text("Enter your message.") }) else null,
            )
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                enabled = !sending && !sent,
                modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                onClick = {
                    submitted = true
                    if (!sending && !sent && form.validate() == null) {
                        focus.clearFocus()
                        sending = true
                        error = null
                        scope.launch {
                            try {
                                when (val result = service.send(form)) {
                                    is SendResult.Sent -> sent = true
                                    is SendResult.Failure -> error = result.reason
                                }
                            } finally {
                                sending = false
                            }
                        }
                    }
                },
            ) {
                if (sending) {
                    CircularProgressIndicator(Modifier.size(18.dp), color = MaterialTheme.colorScheme.onPrimary)
                    Spacer(Modifier.width(10.dp))
                }
                Text(if (sending) "Sending…" else "Send mail")
            }
            TextButton(
                enabled = !sending && !sent,
                onClick = { open("mailto:$CONTACT_EMAIL") },
            ) {
                Text("Open my mail app")
            }
        }
    }
    if (sent) {
        ModalBottomSheet(onDismissRequest = back, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
            Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Thank you for reaching out.", style = MaterialTheme.typography.titleLarge)
                Text("Your message was sent.", Modifier.padding(vertical = 10.dp))
                Button(onClick = back, modifier = Modifier.fillMaxWidth()) { Text("Okay") }
            }
        }
    }
}
