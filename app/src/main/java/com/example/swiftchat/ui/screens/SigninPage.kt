
package com.example.swiftchat.ui.screens

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.ui.tooling.preview.Preview

// -----------------------------------------
// SWIFTCHAT COLOURS
// -----------------------------------------

private val Purple = Color(0xFF7754D8)
private val DeepPurple = Color(0xFF4F32A1)
private val Ink = Color(0xFF25213B)
private val Muted = Color(0xFF777188)

private val BackgroundGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFFF1EBFF),
        Color(0xFFF6F3FF),
        Color.White,
    )
)

// -----------------------------------------
// SIGN IN PAGE
// -----------------------------------------

@Composable
fun SigninPage(
    onSignInSuccess: () -> Unit
) {
    val auth by remember {
        lazy(LazyThreadSafetyMode.NONE) {
            FirebaseAuth.getInstance()
        }
    }

    var email by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var confirmPassword by remember {
        mutableStateOf("")
    }

    var showPassword by remember {
        mutableStateOf(false)
    }

    var isRegistering by remember {
        mutableStateOf(false)
    }

    var isLoading by remember {
        mutableStateOf(false)
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    var successMessage by remember {
        mutableStateOf("")
    }

    fun submit() {

        errorMessage = ""
        successMessage = ""

        val cleanEmail = email.trim()

        // Validate email
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            errorMessage = "Please enter a valid email address."
            return
        }

        // Validate password
        if (password.length < 6) {
            errorMessage = "Password must contain at least 6 characters."
            return
        }

        // Confirm password for new accounts
        if (isRegistering && (password != confirmPassword)) {
            errorMessage = "Passwords do not match."
            return
        }

        if (isLoading) return

        isLoading = true

        if (isRegistering) {

            // Register a new account using Firebase
            auth.createUserWithEmailAndPassword(
                cleanEmail,
                password
            ).addOnCompleteListener { task ->

                isLoading = false

                if (task.isSuccessful) {
                    password = ""
                    confirmPassword = ""
                    onSignInSuccess()
                } else {
                    errorMessage =
                        "Could not create account. Check your details and try again."
                }
            }

        } else {

            // Sign in using Firebase
            auth.signInWithEmailAndPassword(
                cleanEmail,
                password
            ).addOnCompleteListener { task ->

                isLoading = false

                if (task.isSuccessful) {
                    password = ""
                    onSignInSuccess()
                } else {
                    errorMessage =
                        "Sign in failed. Check your email and password."
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundGradient)
            .safeDrawingPadding()
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),

            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Spacer(Modifier.height(28.dp))

            // ---------------------------------
            // APP LOGO
            // ---------------------------------

            Box(
                modifier = Modifier
                    .size(94.dp)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Purple,
                                DeepPurple
                            )
                        ),
                        shape = RoundedCornerShape(28.dp)
                    ),

                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "💬",
                    fontSize = 46.sp
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = "SwiftChat",
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DeepPurple
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Connect. Chat. Share.",
                fontSize = 15.sp,
                color = Muted
            )

            Spacer(Modifier.height(32.dp))

            // ---------------------------------
            // SIGN IN CARD
            // ---------------------------------

            Card(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(26.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),

                elevation = CardDefaults.cardElevation(
                    defaultElevation = 4.dp
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp)
                ) {

                    Text(
                        text = if (isRegistering) {
                            "Create Account"
                        } else {
                            "Welcome Back!"
                        },

                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Ink
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = if (isRegistering) {
                            "Create your SwiftChat account"
                        } else {
                            "Sign in to continue chatting"
                        },

                        color = Muted,
                        fontSize = 14.sp
                    )

                    Spacer(Modifier.height(26.dp))

                    // EMAIL FIELD

                    OutlinedTextField(
                        value = email,

                        onValueChange = {
                            email = it
                            errorMessage = ""
                        },

                        modifier = Modifier.fillMaxWidth(),

                        label = {
                            Text("Email Address")
                        },

                        placeholder = {
                            Text("Enter your email")
                        },

                        singleLine = true,

                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email
                        ),

                        shape = RoundedCornerShape(16.dp)
                    )

                    Spacer(Modifier.height(16.dp))

                    // PASSWORD FIELD

                    OutlinedTextField(
                        value = password,

                        onValueChange = {
                            password = it
                            errorMessage = ""
                        },

                        modifier = Modifier.fillMaxWidth(),

                        label = {
                            Text("Password")
                        },

                        placeholder = {
                            Text("Enter your password")
                        },

                        singleLine = true,

                        visualTransformation =
                            if (showPassword) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },

                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        ),

                        trailingIcon = {

                            TextButton(
                                onClick = {
                                    showPassword = !showPassword
                                }
                            ) {
                                Text(
                                    text = if (showPassword) {
                                        "Hide"
                                    } else {
                                        "Show"
                                    },
                                    color = Purple
                                )
                            }
                        },

                        shape = RoundedCornerShape(16.dp)
                    )

                    // CONFIRM PASSWORD WHEN REGISTERING

                    if (isRegistering) {

                        Spacer(Modifier.height(16.dp))

                        OutlinedTextField(
                            value = confirmPassword,

                            onValueChange = {
                                confirmPassword = it
                                errorMessage = ""
                            },

                            modifier = Modifier.fillMaxWidth(),

                            label = {
                                Text("Confirm Password")
                            },

                            singleLine = true,

                            visualTransformation =
                                PasswordVisualTransformation(),

                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password
                            ),

                            shape = RoundedCornerShape(16.dp)
                        )
                    }

                    // FORGOT PASSWORD

                    if (!isRegistering) {

                        Spacer(Modifier.height(8.dp))

                        TextButton(
                            onClick = {

                                val cleanEmail = email.trim()

                                if (!Patterns.EMAIL_ADDRESS
                                        .matcher(cleanEmail)
                                        .matches()
                                ) {
                                    errorMessage =
                                        "Enter your email address first."
                                } else {

                                    isLoading = true
                                    errorMessage = ""

                                    auth.sendPasswordResetEmail(
                                        cleanEmail
                                    ).addOnCompleteListener { task ->

                                        isLoading = false

                                        if (task.isSuccessful) {
                                            successMessage =
                                                "If this account is eligible, a password reset email will be sent."
                                        } else {
                                            errorMessage =
                                                "Unable to send reset request. Try again."
                                        }
                                    }
                                }
                            },

                            modifier = Modifier.align(
                                Alignment.End
                            ),

                            enabled = !isLoading
                        ) {
                            Text(
                                text = "Forgot Password?",
                                color = Purple
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // ERROR MESSAGE

                    if (errorMessage.isNotEmpty()) {

                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp
                        )

                        Spacer(Modifier.height(10.dp))
                    }

                    // SUCCESS MESSAGE

                    if (successMessage.isNotEmpty()) {

                        Text(
                            text = successMessage,
                            color = DeepPurple,
                            fontSize = 13.sp
                        )

                        Spacer(Modifier.height(10.dp))
                    }

                    // ---------------------------------
                    // SIGN IN / REGISTER BUTTON
                    // ---------------------------------

                    Button(
                        onClick = {
                            submit()
                        },

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),

                        enabled = !isLoading,

                        shape = RoundedCornerShape(16.dp),

                        colors = ButtonDefaults.buttonColors(
                            containerColor = Purple
                        )
                    ) {

                        if (isLoading) {

                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )

                        } else {

                            Text(
                                text = if (isRegistering) {
                                    "Create Account"
                                } else {
                                    "Sign In"
                                },

                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    // ---------------------------------
                    // SWITCH BETWEEN SIGN IN / SIGN UP
                    // ---------------------------------

                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.Center,

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            text = if (isRegistering) {
                                "Already have an account?"
                            } else {
                                "Don't have an account?"
                            },

                            fontSize = 13.sp,
                            color = Muted
                        )

                        TextButton(
                            onClick = {
                                isRegistering = !isRegistering
                                password = ""
                                confirmPassword = ""
                                errorMessage = ""
                                successMessage = ""
                                showPassword = false
                            },

                            enabled = !isLoading
                        ) {

                            Text(
                                text = if (isRegistering) {
                                    "Sign In"
                                } else {
                                    "Sign Up"
                                },

                                color = Purple,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(30.dp))

            Text(
                text = "Your conversations, one place.",
                fontSize = 13.sp,
                color = Muted,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}


@Preview(
    name = "SwiftChat Sign In",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun SigninPagePreview() {
    MaterialTheme {
        SigninPage(
            onSignInSuccess = {}
        )
    }
}

