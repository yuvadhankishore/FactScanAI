package com.simats.factscanai.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Canvas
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

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    var isSignUp by remember { mutableStateOf(true) }

    var fullName by remember { mutableStateOf("Alex Morgan") }
    var email by remember { mutableStateOf("alex.morgan@example.com") }
    var password by remember { mutableStateOf("12345678") }
    var confirmPassword by remember { mutableStateOf("12345678") }

    var isPasswordVisible by remember { mutableStateOf(false) }
    var isConfirmPasswordVisible by remember { mutableStateOf(false) }
    var agreeToTerms by remember { mutableStateOf(true) }

    // Validation checks
    val passwordsMatch = !isSignUp || (password == confirmPassword)
    val showError = isSignUp && confirmPassword.isNotEmpty() && !passwordsMatch

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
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
                            color = Color(0xFF2563EB),
                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = if (isSignUp) "Create your account" else "Sign in to account",
                    color = Color(0xFF1E293B),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Tagline Label
            Text(
                text = "START WITH THE FACTS",
                color = Color(0xFF2563EB),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Headline
            Text(
                text = if (isSignUp) "Join a more informed\nworld." else "Welcome back to\nFactScan AI.",
                color = Color(0xFF0F172A),
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 34.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle
            Text(
                text = if (isSignUp) "Save your checks. Build better news habits." else "Access your saved fact-checks and history.",
                color = Color(0xFF64748B),
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Editable Input Fields
            if (isSignUp) {
                // Full name field
                Text(
                    text = "Full name",
                    color = Color(0xFF334155),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    placeholder = { Text("Enter your name", color = Color(0xFF94A3B8)) },
                    leadingIcon = { PersonIcon() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Color(0xFF2563EB),
                        unfocusedBorderColor = Color(0xFFE2E8F0),
                        focusedTextColor = Color(0xFF0F172A),
                        unfocusedTextColor = Color(0xFF0F172A)
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Email field
            Text(
                text = "Email",
                color = Color(0xFF334155),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = { Text("Enter your email", color = Color(0xFF94A3B8)) },
                leadingIcon = { MailIcon() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Color(0xFF2563EB),
                    unfocusedBorderColor = Color(0xFFE2E8F0),
                    focusedTextColor = Color(0xFF0F172A),
                    unfocusedTextColor = Color(0xFF0F172A)
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Password field
            Text(
                text = "Password",
                color = Color(0xFF334155),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = { Text("Enter password", color = Color(0xFF94A3B8)) },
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
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Color(0xFF2563EB),
                    unfocusedBorderColor = Color(0xFFE2E8F0),
                    focusedTextColor = Color(0xFF0F172A),
                    unfocusedTextColor = Color(0xFF0F172A)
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
                    color = Color(0xFF334155),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    placeholder = { Text("Re-enter password", color = Color(0xFF94A3B8)) },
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
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = if (showError) Color(0xFFEF4444) else Color(0xFF2563EB),
                        unfocusedBorderColor = if (showError) Color(0xFFEF4444) else Color(0xFFE2E8F0),
                        focusedTextColor = Color(0xFF0F172A),
                        unfocusedTextColor = Color(0xFF0F172A)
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
                        onCheckedChange = { agreeToTerms = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Color(0xFF2563EB),
                            uncheckedColor = Color(0xFF94A3B8)
                        )
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    Text(
                        text = "I agree to the Terms of Service and Privacy Policy.",
                        color = Color(0xFF475569),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Submit Button
            Button(
                onClick = {
                    if (!showError) {
                        onAuthSuccess()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2563EB)
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    // Right Arrow Icon
                    androidx.compose.foundation.Canvas(modifier = Modifier.size(16.dp)) {
                        val path = Path().apply {
                            moveTo(2.dp.toPx(), size.height / 2f)
                            lineTo(size.width - 4.dp.toPx(), size.height / 2f)
                            moveTo(size.width - 8.dp.toPx(), 2.dp.toPx())
                            lineTo(size.width - 3.dp.toPx(), size.height / 2f)
                            lineTo(size.width - 8.dp.toPx(), size.height - 2.dp.toPx())
                        }
                        drawPath(
                            path = path,
                            color = Color.White,
                            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = if (isSignUp) "Create Account" else "Sign In",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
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
                    color = Color(0xFF64748B),
                    fontSize = 14.sp
                )

                Text(
                    text = if (isSignUp) "Login" else "Sign Up",
                    color = Color(0xFF2563EB),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        isSignUp = !isSignUp
                    }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun PersonIcon() {
    androidx.compose.foundation.Canvas(modifier = Modifier.size(20.dp)) {
        val centerX = size.width / 2f
        // Head
        drawCircle(
            color = Color(0xFF94A3B8),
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
            color = Color(0xFF94A3B8),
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
            color = Color(0xFF94A3B8),
            topLeft = androidx.compose.ui.geometry.Offset(2.dp.toPx(), 4.dp.toPx()),
            size = Size(w - 4.dp.toPx(), h - 8.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            style = Stroke(width = 1.8.dp.toPx())
        )

        val envPath = Path().apply {
            moveTo(3.dp.toPx(), 5.dp.toPx())
            lineTo(w / 2f, h / 2f)
            lineTo(w - 3.dp.toPx(), 5.dp.toPx())
        }
        drawPath(
            path = envPath,
            color = Color(0xFF94A3B8),
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun LockIcon() {
    androidx.compose.foundation.Canvas(modifier = Modifier.size(20.dp)) {
        val w = size.width
        val h = size.height

        // Lock Body
        drawRoundRect(
            color = Color(0xFF94A3B8),
            topLeft = androidx.compose.ui.geometry.Offset(3.dp.toPx(), 9.dp.toPx()),
            size = androidx.compose.ui.geometry.Size(w - 6.dp.toPx(), h - 11.dp.toPx()),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            style = Stroke(width = 1.8.dp.toPx())
        )

        // Shackle
        val shacklePath = Path().apply {
            moveTo(6.dp.toPx(), 9.dp.toPx())
            lineTo(6.dp.toPx(), 5.dp.toPx())
            cubicTo(
                6.dp.toPx(), 2.dp.toPx(),
                w - 6.dp.toPx(), 2.dp.toPx(),
                w - 6.dp.toPx(), 5.dp.toPx()
            )
            lineTo(w - 6.dp.toPx(), 9.dp.toPx())
        }
        drawPath(
            path = shacklePath,
            color = Color(0xFF94A3B8),
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun EyeIcon(
    isVisible: Boolean,
    onClick: () -> Unit
) {
    IconButton(onClick = onClick, modifier = Modifier.size(24.dp)) {
        androidx.compose.foundation.Canvas(modifier = Modifier.size(20.dp)) {
            val w = size.width
            val h = size.height

            val eyePath = Path().apply {
                moveTo(2.dp.toPx(), h / 2f)
                cubicTo(
                    w * 0.3f, h * 0.1f,
                    w * 0.7f, h * 0.1f,
                    w - 2.dp.toPx(), h / 2f
                )
                cubicTo(
                    w * 0.7f, h * 0.9f,
                    w * 0.3f, h * 0.9f,
                    2.dp.toPx(), h / 2f
                )
            }
            drawPath(
                path = eyePath,
                color = Color(0xFF94A3B8),
                style = Stroke(width = 1.8.dp.toPx())
            )

            drawCircle(
                color = Color(0xFF94A3B8),
                radius = 3.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(w / 2f, h / 2f)
            )

            if (!isVisible) {
                // Slash line across eye
                drawLine(
                    color = Color(0xFF94A3B8),
                    start = androidx.compose.ui.geometry.Offset(3.dp.toPx(), 3.dp.toPx()),
                    end = androidx.compose.ui.geometry.Offset(w - 3.dp.toPx(), h - 3.dp.toPx()),
                    strokeWidth = 1.8.dp.toPx(),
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
