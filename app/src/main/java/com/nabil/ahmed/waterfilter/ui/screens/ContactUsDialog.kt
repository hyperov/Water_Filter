package com.nabil.ahmed.waterfilter.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nabil.ahmed.waterfilter.R
import com.nabil.ahmed.waterfilter.ui.theme.WaterFilterTheme
import com.nabil.ahmed.waterfilter.ui.theme.Zain

enum class FeedbackCategory {
    BUG, FEATURE, GENERAL
}

@Composable
fun ContactUsDialog(
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ContactUsDialogContent(onDismiss = onDismiss)
    }
}

@Composable
fun ContactUsDialogContent(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf(FeedbackCategory.GENERAL) }
    var userMessage by remember { mutableStateOf("") }
    var userEmail by remember { mutableStateOf("") }

    val isEmailValid = remember(userEmail) {
        userEmail.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(userEmail.trim()).matches()
    }
    val isFormValid = userMessage.isNotBlank() && isEmailValid

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFFF4F7FF) // Soft bluish background matching screenshot
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header: Top row with Icon on Right and Close Button on Left (RTL)
            Box(modifier = Modifier.fillMaxWidth()) {
                // Right Blue Mail Icon Container (RTL)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color(0xFF1E5AE6), RoundedCornerShape(12.dp))
                        .align(Alignment.CenterStart),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Email,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Left Close Button (RTL)
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(36.dp)
                        .align(Alignment.CenterEnd)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cancel),
                        tint = Color(0xFF64748B)
                    )
                }
            }

            // Centered Title and Subtitle
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.feedback_dialog_title),
                    style = TextStyle(
                        fontFamily = Zain,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = Color(0xFF0F172A)
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.feedback_dialog_subtitle),
                    style = TextStyle(
                        fontFamily = Zain,
                        fontWeight = FontWeight.Normal,
                        fontSize = 15.sp,
                        color = Color(0xFF64748B)
                    )
                )
            }

            // Section 1: Feedback Category
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.feedback_type),
                    style = TextStyle(
                        fontFamily = Zain,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF0F172A)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // General Inquiry Card (استفسار عام)
                    CategoryCard(
                        title = stringResource(R.string.category_general),
                        icon = Icons.AutoMirrored.Rounded.HelpOutline,
                        isSelected = selectedCategory == FeedbackCategory.GENERAL,
                        onClick = { selectedCategory = FeedbackCategory.GENERAL },
                        modifier = Modifier.weight(1f)
                    )
                    // Feature Suggestion Card (اقترح ميزة)
                    CategoryCard(
                        title = stringResource(R.string.category_feature),
                        icon = Icons.Rounded.Lightbulb,
                        isSelected = selectedCategory == FeedbackCategory.FEATURE,
                        onClick = { selectedCategory = FeedbackCategory.FEATURE },
                        modifier = Modifier.weight(1f)
                    )
                    // Bug Report Card (بلاغ عن مشكلة)
                    CategoryCard(
                        title = stringResource(R.string.category_bug),
                        icon = Icons.Rounded.BugReport,
                        isSelected = selectedCategory == FeedbackCategory.BUG,
                        onClick = { selectedCategory = FeedbackCategory.BUG },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Section 2: User Email (Required & Validated)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.user_email_title),
                    style = TextStyle(
                        fontFamily = Zain,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF0F172A)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = userEmail,
                    onValueChange = { userEmail = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.user_email_hint),
                            style = TextStyle(
                                fontFamily = Zain,
                                fontSize = 14.sp,
                                color = Color(0xFF94A3B8)
                            )
                        )
                    },
                    textStyle = TextStyle(
                        fontFamily = Zain,
                        fontSize = 15.sp,
                        color = Color(0xFF0F172A)
                    ),
                    singleLine = true,
                    isError = userEmail.isNotBlank() && !isEmailValid,
                    supportingText = if (userEmail.isNotBlank() && !isEmailValid) {
                        {
                            Text(
                                text = stringResource(R.string.invalid_email_error),
                                style = TextStyle(
                                    fontFamily = Zain,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.error
                                )
                            )
                        }
                    } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Color(0xFF1E5AE6),
                        unfocusedBorderColor = Color(0xFFE2E8F0)
                    )
                )
            }

            // Section 3: Feedback Message Details
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.feedback_details),
                    style = TextStyle(
                        fontFamily = Zain,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF0F172A)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = userMessage,
                    onValueChange = { if (it.length <= 500) userMessage = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.feedback_message_hint),
                            style = TextStyle(
                                fontFamily = Zain,
                                fontSize = 14.sp,
                                color = Color(0xFF94A3B8)
                            )
                        )
                    },
                    textStyle = TextStyle(
                        fontFamily = Zain,
                        fontSize = 15.sp,
                        color = Color(0xFF0F172A)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(115.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Color(0xFF1E5AE6),
                        unfocusedBorderColor = Color(0xFFE2E8F0)
                    )
                )

                // Text Field Sub-info: Character count & Email helper label
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.sent_via_email_app),
                        style = TextStyle(
                            fontFamily = Zain,
                            fontSize = 13.sp,
                            color = Color(0xFF64748B)
                        )
                    )
                    Text(
                        text = "${userMessage.length} / 500",
                        style = TextStyle(
                            fontFamily = Zain,
                            fontSize = 13.sp,
                            color = Color(0xFF64748B)
                        )
                    )
                }
            }

            // Section 4: Action Buttons (Submit & Cancel)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    enabled = isFormValid,
                    onClick = {
                        sendFeedbackEmail(
                            context = context,
                            category = selectedCategory,
                            userMessage = userMessage,
                            userEmail = userEmail
                        )
                        onDismiss()
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E5AE6),
                        disabledContainerColor = Color(0xFFE2E8F0),
                        contentColor = Color.White,
                        disabledContentColor = Color(0xFF94A3B8)
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.send_email),
                        style = TextStyle(
                            fontFamily = Zain,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }

                TextButton(onClick = onDismiss) {
                    Text(
                        text = stringResource(R.string.cancel),
                        style = TextStyle(
                            fontFamily = Zain,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color(0xFF1E5AE6)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryCard(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(95.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFFEEF4FF) else Color.White
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) Color(0xFF1E5AE6) else Color(0xFFE2E8F0)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(
                        color = if (isSelected) Color(0xFF1E5AE6) else Color.Transparent,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) Color.White else Color(0xFF475569),
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = Zain,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 13.sp,
                    color = if (isSelected) Color(0xFF1E5AE6) else Color(0xFF475569)
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

fun sendFeedbackEmail(
    context: Context,
    category: FeedbackCategory,
    userMessage: String,
    userEmail: String = "",
    includeDiagnostics: Boolean = true
) {
    val categoryTitle = when (category) {
        FeedbackCategory.BUG -> context.getString(R.string.category_bug)
        FeedbackCategory.FEATURE -> context.getString(R.string.category_feature)
        FeedbackCategory.GENERAL -> context.getString(R.string.category_general)
    }

    val subject = "[${context.getString(R.string.app_name)}] - $categoryTitle"

    val bodyBuilder = StringBuilder()
    bodyBuilder.append(userMessage.trim())
    bodyBuilder.append("\n\n")

    if (userEmail.isNotBlank()) {
        bodyBuilder.append("• بريد التواصل للرد (Reply Email): ").append(userEmail.trim()).append("\n\n")
    }

    if (includeDiagnostics) {
        bodyBuilder.append("----------------------------------\n")
        bodyBuilder.append("معلومات التشخيص / Diagnostics:\n")
        try {
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            val versionName = packageInfo.versionName ?: "1.0"
            val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                packageInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                packageInfo.versionCode.toLong()
            }
            bodyBuilder.append("• التطبيق (App): $versionName ($versionCode)\n")
        } catch (_: Exception) {
            bodyBuilder.append("• التطبيق (App): v1.0\n")
        }
        bodyBuilder.append("• النظام (Android OS): ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n")
        bodyBuilder.append("• الجهاز (Device): ${Build.MANUFACTURER} ${Build.MODEL}\n")
        bodyBuilder.append("----------------------------------\n")
    }

    val emailAddress = context.getString(R.string.support_email_address)
    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:$emailAddress")
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, bodyBuilder.toString())
    }

    try {
        context.startActivity(Intent.createChooser(intent, context.getString(R.string.send_email)))
    } catch (_: Exception) {
        Toast.makeText(
            context,
            context.getString(R.string.no_email_app_found),
            Toast.LENGTH_LONG
        ).show()
    }
}

@Preview(showBackground = true)
@Composable
fun ContactUsDialogPreview() {
    WaterFilterTheme {
        ContactUsDialogContent(onDismiss = {})
    }
}
