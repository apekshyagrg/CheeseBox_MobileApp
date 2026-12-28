package com.example.cheesebox_individual.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.example.cheesebox_individual.repo.UserRepoImpl
import com.example.cheesebox_individual.ui.theme.*
import com.example.cheesebox_individual.viewmodel.UserViewModel
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val vm = UserViewModel(UserRepoImpl())
        fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        vm.users.observe(this) { user ->
            if (user != null) toast("Signed in as ${user.role}") // open the next screen here
        }
        setContent {
            LoginScreen(
                onBack = { finish() },
                onCreateAccount = { startActivity(Intent(this, SignUpActivity::class.java)) },
                onForgotPassword = { email ->
                    if (email.isBlank()) toast("Enter your email first")
                    else vm.forgetPassword(email.trim()) { _, msg -> toast(msg) }
                },
                onSignIn = { email, password ->
                    if (email.isBlank() || password.isBlank()) toast("Enter email and password")
                    else vm.login(email.trim(), password) { ok, msg ->
                        if (ok) vm.getUserById(FirebaseAuth.getInstance().currentUser!!.uid)
                        else toast(msg)
                    }
                }
            )
        }
    }
}

@Composable
fun LoginScreen(
    onBack: () -> Unit = {},
    onCreateAccount: () -> Unit = {},
    onForgotPassword: (String) -> Unit = {},
    onSignIn: (String, String) -> Unit = { _, _ -> }
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    AuthPage(
        title = "Welcome back",
        subtitle = "Sign in to access your saved strips.",
        footer = "New to Cheesebox? ",
        link = "Create an account",
        onLink = onCreateAccount,
        onBack = onBack
    ) {
        CheeseTextField("Email address", email, { email = it }, KeyboardType.Email)
        CheeseTextField("Password", password, { password = it }, KeyboardType.Password, true)
        Text(
            "Forgot password?", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Ink,
            modifier = Modifier.align(Alignment.End).clickable { onForgotPassword(email) }
        )
        WineButton("Sign In") { onSignIn(email, password) }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    LoginScreen()
}