package com.simats.factscanai.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import com.simats.factscanai.data.local.SessionManager

@Composable
fun AuthScreen(
    viewModel: AuthViewModel = viewModel(),
    onAuthSuccess: () -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    var isSignUp by remember { mutableStateOf(true) }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            uiState.user?.let { user ->
                val storage = com.simats.factscanai.data.local.VerificationStorage(context)
                val prevUid = sessionManager.getUserId()
                if (isSignUp || (prevUid > 0 && prevUid != user.id)) {
                    storage.clearAllAccountsData()
                } else {
                    storage.invalidateCache()
                }
                sessionManager.saveSession(user)
            }
            onAuthSuccess()
            viewModel.resetState()
        }
    }

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var isPasswordVisible by remember { mutableStateOf(false) }
    var isConfirmPasswordVisible by remember { mutableStateOf(false) }
    var agreeToTerms by remember { mutableStateOf(true) }

    // Validation checks
    val passwordsMatch = !isSignUp || (password == confirmPassword)
    val showError = isSignUp && confirmPassword.isNotEmpty() && !passwordsMatch

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070A11))
    ) {
        // Ambient Radial Blue Glows matching Splash Screen
        AuthAmbientGlows()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Top Bar: Back Button + Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.size(36.dp)
                ) {
                    androidx.compose.foundation.Canvas(modifier = Modifier.size(18.dp)) {
                        val path = Path().apply {
                            moveTo(size.width, size.height / 2f)
                            lineTo(2.dp.toPx(), size.height / 2f)
                            moveTo(8.dp.toPx(), 2.dp.toPx())
                            lineTo(2.dp.toPx(), size.height / 2f)
                            lineTo(8.dp.toPx(), size.height - 2.dp.toPx())
                        }
                        drawPath(
                            path = path,
                            color = Color(0xFF38BDF8),
                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = if (isSignUp) "Create your account" else "Sign in to account",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Tagline Label
            Text(
                text = "START WITH THE FACTS",
                color = Color(0xFF38BDF8),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Headline
            Text(
                text = if (isSignUp) "Join a more informed\nworld." else "Welcome back to\nFactScan AI.",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 34.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle
            Text(
                text = if (isSignUp) "Save your checks. Build better news habits." else "Access your saved fact-checks and history.",
                color = Color(0xFF94A3B8),
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Backend / Validation Error Banner
            AnimatedVisibility(visible = uiState.errorMessage != null) {
                uiState.errorMessage?.let { error ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF7F1D1D).copy(alpha = 0.5f))
                            .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "⚠ $error",
                            color = Color(0xFFFCA5A5),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Editable Input Fields
            if (isSignUp) {
                // Full name field
                Text(
                    text = "Full name",
                    color = Color(0xFFE2E8F0),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { 
                        fullName = it 
                        if (uiState.errorMessage != null) viewModel.clearError()
                    },
                    placeholder = { Text("Enter your name", color = Color(0xFF64748B)) },
                    leadingIcon = { PersonIcon() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF0F172A),
                        unfocusedContainerColor = Color(0xFF0F172A),
                        focusedBorderColor = Color(0xFF38BDF8),
                        unfocusedBorderColor = Color(0xFF1E293B),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Email field
            val blockedDomains = remember { setOf("example.com", "example.org", "example.net", "test.com", "invalid.com", "sample.com") }
            val isEmailValid = remember(email) {
                val trimmed = email.trim()
                val domain = trimmed.substringAfter("@", "").lowercase()
                trimmed.isNotEmpty() &&
                    android.util.Patterns.EMAIL_ADDRESS.matcher(trimmed).matches() &&
                    !blockedDomains.contains(domain)
            }
            val showInlineEmailError = email.isNotEmpty() && !isEmailValid

            Text(
                text = "Email",
                color = Color(0xFFE2E8F0),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { 
                    email = it 
                    if (uiState.errorMessage != null) viewModel.clearError()
                },
                placeholder = { Text("Enter your email", color = Color(0xFF64748B)) },
                leadingIcon = { MailIcon() },
                isError = showInlineEmailError,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF0F172A),
                    unfocusedContainerColor = Color(0xFF0F172A),
                    focusedBorderColor = if (showInlineEmailError) Color(0xFFEF4444) else Color(0xFF38BDF8),
                    unfocusedBorderColor = if (showInlineEmailError) Color(0xFFEF4444) else Color(0xFF1E293B),
                    errorBorderColor = Color(0xFFEF4444),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                )
            )
            if (showInlineEmailError) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Please enter a valid email address",
                    color = Color(0xFFF87171),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Password field
            Text(
                text = "Password",
                color = Color(0xFFE2E8F0),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { 
                    password = it 
                    if (uiState.errorMessage != null) viewModel.clearError()
                },
                placeholder = { Text("Enter password (min 8 characters)", color = Color(0xFF64748B)) },
                leadingIcon = { LockIcon() },
                trailingIcon = {
                    EyeIcon(
                        isVisible = isPasswordVisible,
                        onClick = { isPasswordVisible = !isPasswordVisible }
                    )
                },
                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF0F172A),
                    unfocusedContainerColor = Color(0xFF0F172A),
                    focusedBorderColor = Color(0xFF38BDF8),
                    unfocusedBorderColor = Color(0xFF1E293B),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = if (isSignUp) ImeAction.Next else ImeAction.Done
                )
            )

            if (isSignUp) {
                Spacer(modifier = Modifier.height(16.dp))

                // Confirm password field
                Text(
                    text = "Confirm password",
                    color = Color(0xFFE2E8F0),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { 
                        confirmPassword = it 
                        if (uiState.errorMessage != null) viewModel.clearError()
                    },
                    placeholder = { Text("Re-enter password", color = Color(0xFF64748B)) },
                    leadingIcon = { LockIcon() },
                    trailingIcon = {
                        EyeIcon(
                            isVisible = isConfirmPasswordVisible,
                            onClick = { isConfirmPasswordVisible = !isConfirmPasswordVisible }
                        )
                    },
                    visualTransformation = if (isConfirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF0F172A),
                        unfocusedContainerColor = Color(0xFF0F172A),
                        focusedBorderColor = if (showError) Color(0xFFEF4444) else Color(0xFF38BDF8),
                        unfocusedBorderColor = if (showError) Color(0xFFEF4444) else Color(0xFF1E293B),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    )
                )

                // Error message if passwords don't match
                AnimatedVisibility(visible = showError) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        Text(
                            text = "⚠ Passwords don't match. Please try again.",
                            color = Color(0xFFEF4444),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Terms & Privacy Agreement Checkbox
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = agreeToTerms,
                        onCheckedChange = { 
                            agreeToTerms = it 
                            if (uiState.errorMessage != null) viewModel.clearError()
                        },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Color(0xFF38BDF8),
                            uncheckedColor = Color(0xFF64748B)
                        )
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    Text(
                        text = "I agree to the Terms of Service and Privacy Policy.",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Submit Button
            Button(
                onClick = {
                    if (isSignUp) {
                        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
                            viewModel.onSignup(fullName, email, password, confirmPassword, agreeToTerms)
                            return@Button
                        }
                        viewModel.onSignup(fullName, email, password, confirmPassword, agreeToTerms)
                    } else {
                        viewModel.onLogin(email, password)
                    }
                },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(27.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(27.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF2563EB),
                                    Color(0xFF0284C7),
                                    Color(0xFF38BDF8)
                                )
                            )
                        )
                        .border(1.dp, Color(0xFF7DD3FC).copy(alpha = 0.5f), RoundedCornerShape(27.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (isSignUp) "Create Account" else "Sign In",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "→", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Bottom Switch Option (Login / Sign Up toggle)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isSignUp) "Already have an account? " else "Don't have an account? ",
                    color = Color(0xFF94A3B8),
                    fontSize = 14.sp
                )

                Text(
                    text = if (isSignUp) "Login" else "Sign Up",
                    color = Color(0xFF38BDF8),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        isSignUp = !isSignUp
                        if (isSignUp) {
                            fullName = ""
                            email = ""
                            password = ""
                            confirmPassword = ""
                        }
                        viewModel.clearError()
                    }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun AuthAmbientGlows() {
    androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF0369A1).copy(alpha = 0.22f),
                    Color(0xFF0284C7).copy(alpha = 0.10f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.15f, size.height * 0.2f),
                radius = size.width * 0.85f
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF0EA5E9).copy(alpha = 0.25f),
                    Color(0xFF0369A1).copy(alpha = 0.10f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.85f, size.height * 0.8f),
                radius = size.width * 0.85f
            )
        )
    }
}

@Composable
private fun PersonIcon() {
    androidx.compose.foundation.Canvas(modifier = Modifier.size(20.dp)) {
        val centerX = size.width / 2f
        // Head
        drawCircle(
            color = Color(0xFF38BDF8),
            radius = 5.dp.toPx(),
            center = Offset(centerX, 6.dp.toPx()),
            style = Stroke(width = 1.8.dp.toPx())
        )
        // Body Arc
        val bodyPath = Path().apply {
            moveTo(2.dp.toPx(), size.height - 2.dp.toPx())
            cubicTo(
                2.dp.toPx(), 13.dp.toPx(),
                size.width - 2.dp.toPx(), 13.dp.toPx(),
                size.width - 2.dp.toPx(), size.height - 2.dp.toPx()
            )
        }
        drawPath(
            path = bodyPath,
            color = Color(0xFF38BDF8),
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun MailIcon() {
    androidx.compose.foundation.Canvas(modifier = Modifier.size(20.dp)) {
        val w = size.width
        val h = size.height

        drawRoundRect(
            color = Color(0xFF38BDF8),
            topLeft = Offset(2.dp.toPx(), 3.dp.toPx()),
            size = Size(w - 4.dp.toPx(), h - 6.dp.toPx()),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = Stroke(width = 1.8.dp.toPx())
        )

        val envPath = Path().apply {
            moveTo(2.dp.toPx(), 4.dp.toPx())
            lineTo(w / 2f, h / 2f)
            lineTo(w - 2.dp.toPx(), 4.dp.toPx())
        }

        drawPath(
            path = envPath,
            color = Color(0xFF38BDF8),
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun LockIcon() {
    androidx.compose.foundation.Canvas(modifier = Modifier.size(20.dp)) {
        val w = size.width
        val h = size.height

        drawRoundRect(
            color = Color(0xFF38BDF8),
            topLeft = Offset(3.dp.toPx(), 9.dp.toPx()),
            size = Size(w - 6.dp.toPx(), h - 11.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            style = Stroke(width = 1.8.dp.toPx())
        )

        val shacklePath = Path().apply {
            moveTo(6.dp.toPx(), 9.dp.toPx())
            lineTo(6.dp.toPx(), 5.dp.toPx())
            cubicTo(
                6.dp.toPx(), 2.dp.toPx(),
                w - 6.dp.toPx(), 2.dp.toPx(),
                w - 6.dp.toPx(), 9.dp.toPx()
            )
            lineTo(w - 6.dp.toPx(), 9.dp.toPx())
        }
        drawPath(
            path = shacklePath,
            color = Color(0xFF38BDF8),
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun EyeIcon(isVisible: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.size(18.dp)) {
            val w = size.width
            val h = size.height

            val eyePath = Path().apply {
                moveTo(1.dp.toPx(), h / 2f)
                quadraticTo(w / 2f, 1.dp.toPx(), w - 1.dp.toPx(), h / 2f)
                quadraticTo(w / 2f, h - 1.dp.toPx(), 1.dp.toPx(), h / 2f)
            }

            drawPath(
                path = eyePath,
                color = Color(0xFF38BDF8),
                style = Stroke(width = 1.8.dp.toPx())
            )

            drawCircle(
                color = Color(0xFF38BDF8),
                radius = 3.dp.toPx(),
                center = Offset(w / 2f, h / 2f)
            )

            if (!isVisible) {
                drawLine(
                    color = Color(0xFFEF4444),
                    start = Offset(2.dp.toPx(), h - 2.dp.toPx()),
                    end = Offset(w - 2.dp.toPx(), 2.dp.toPx()),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AuthScreenPreview() {
    AuthScreen()
}
