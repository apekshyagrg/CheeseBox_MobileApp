package com.example.cheesebox_individual.view

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cheesebox_individual.R
import com.example.cheesebox_individual.model.UserModel
import com.example.cheesebox_individual.repo.UserRepoImpl
import com.example.cheesebox_individual.ui.theme.*
import com.example.cheesebox_individual.viewmodel.UserViewModel

class SignUpActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val vm = UserViewModel(UserRepoImpl())
        fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        setContent {
            SignUpScreen(
                onBack = {
                    startActivity(Intent(this@SignUpActivity, LoginActivity::class.java))
                    finish()
                },
                onCreateAccount = { name, email, password, confirm, agreed ->
                    if (name.isBlank()) toast("Enter your name")
                    else if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches())
                        toast("Enter a valid email address")
                    else if (password.length < 6) toast("Password needs 6+ characters")
                    else if (password != confirm) toast("Passwords do not match")
                    else if (!agreed) toast("Please accept the terms")
                    else vm.register(email.trim(), password) { ok, msg, id ->
                        if (!ok) toast(msg)
                        else {
                            val model = UserModel(id = id, email = email.trim(), firstName = name.trim())
                            vm.addUserToDatabase(id, model) { saved, message ->
                                toast(message)
                                if (saved) {
                                    vm.logout { _, _ -> }
                                    startActivity(Intent(this@SignUpActivity, LoginActivity::class.java))
                                    finish()
                                }
                            }
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun SignUpScreen(
    onBack: () -> Unit = {},
    onCreateAccount: (String, String, String, String, Boolean) -> Unit = { _, _, _, _, _ -> }
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var agreed by remember { mutableStateOf(false) }

    AuthPage(
        title = "Create your account",
        subtitle = "Join Cheesebox to save your strips.",
        footer = "Already have an account? ",
        link = "Sign in",
        onLink = onBack,
        onBack = onBack
    ) {
        CheeseTextField("Full name", name, { name = it })
        CheeseTextField("Email address", email, { email = it }, KeyboardType.Email)
        CheeseTextField("Password", password, { password = it }, KeyboardType.Password, true)
        CheeseTextField("Confirm password", confirm, { confirm = it }, KeyboardType.Password, true)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = agreed, onCheckedChange = { agreed = it },
                colors = CheckboxDefaults.colors(checkedColor = Wine, uncheckedColor = Ink)
            )
            Text("I agree to the Terms & Privacy Policy", fontSize = 12.sp, color = Ink)
        }
        WineButton("Create Account") { onCreateAccount(name, email, password, confirm, agreed) }
    }
}

// Shared by login and sign up
@Composable
fun AuthPage(
    title: String, subtitle: String, footer: String, link: String,
    onLink: () -> Unit, onBack: () -> Unit,
    form: @Composable ColumnScope.() -> Unit
) {
    Column(
        Modifier.fillMaxSize().background(Cream).safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            Modifier.fillMaxWidth().padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(36.dp).cheeseBox(CardPink, 8.dp), contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.ic_camera), "Logo", Modifier.size(20.dp), Ink)
            }
            Spacer(Modifier.width(8.dp))
            Text("Cheesebox", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink,
                modifier = Modifier.weight(1f))
            OutlinedButton(onClick = onBack, border = BorderStroke(1.5.dp, Ink)) {
                Text("← Back", color = Ink, fontSize = 12.sp)
            }
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().cheeseBox(CardPink, 8.dp).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(56.dp).cheeseBox(CardCream, 10.dp), contentAlignment = Alignment.Center) {
                    Image(painterResource(R.drawable.cheesebox), "Logo", Modifier.size(40.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Text(subtitle, fontSize = 12.sp, color = Ink)
                }
            }
            Column(
                Modifier.fillMaxWidth().cheeseBox(CardCream, 8.dp).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = form
            )
        }
        Row(Modifier.padding(top = 8.dp)) {
            Text(footer, color = Ink, fontSize = 13.sp)
            Text(link, color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                modifier = Modifier.clickable { onLink() })
        }
    }
}

@Composable
fun CheeseTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false
) {
    var visible by remember { mutableStateOf(false) }
    Column {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Ink)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            visualTransformation = if (isPassword && !visible) PasswordVisualTransformation()
            else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = { visible = !visible }) {
                        Icon(
                            if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            "Show or hide password", tint = Ink
                        )
                    }
                }
            } else null,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
                focusedBorderColor = Ink, unfocusedBorderColor = Ink,
                focusedTextColor = Ink, unfocusedTextColor = Ink
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun WineButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = Wine),
        border = BorderStroke(2.dp, Ink),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp).pillShadow()
    ) {
        Text(text, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Ink)
    }
}

@Preview(showBackground = true)
@Composable
fun SignUpScreenPreview() {
    SignUpScreen()
}