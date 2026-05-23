package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenDark
import com.example.ui.theme.BrandGreenLight
import com.example.ui.theme.OffWhite
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MarketplaceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(viewModel: MarketplaceViewModel, modifier: Modifier = Modifier) {
    val activeUser by viewModel.currentUser.collectAsState()

    var isLoginTab by remember { mutableStateOf(true) } // Toggle Login VS Register
    var showResetModal by remember { mutableStateOf(false) }

    // Form variable parameters
    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var phoneNo by remember { mutableStateOf("") }
    var loginAsAdmin by remember { mutableStateOf(false) }

    // Reset password variables
    var resetEmail by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OffWhite)
    ) {
        // App top header
        TopAppBar(
            title = { Text(if (activeUser.isLoggedIn) "حسابي الشخصي وهويتي 👤" else "بوابة تسجيل الدخول والأمان 🔒", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (activeUser.isLoggedIn) {
                // Already Authenticated view - displays profile and balance cards
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(BrandGreen, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(54.dp))
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(activeUser.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                Text(activeUser.email, fontSize = 13.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Text(activeUser.phone, fontSize = 13.sp, color = Color.Gray)

                Spacer(modifier = Modifier.height(16.dp))

                // Admin designation card
                if (activeUser.isAdmin) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFFEF3C7), RoundedCornerShape(20.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text("مدير ومراقب النظام الفني 🛡️", color = Color(0xFFD97706), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Balance wallet specifications
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("محفظة وسيط بلاس الإلكترونية", fontSize = 12.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(viewModel.formatPrice(activeUser.balance), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = BrandGreen)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.updateProfileBalance(5000.0) },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreenLight),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(38.dp)
                        ) {
                            Text("شحن رصيد المحفظة (+5000)", color = BrandGreenDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Profile Stats
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color.White, RoundedCornerShape(10.dp))
                            .clickable { viewModel.navigateTo(AppScreen.ORDERS) }
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.LocalShipping, contentDescription = null, tint = BrandGreen)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("مشترياتي وتتبعي", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color.White, RoundedCornerShape(10.dp))
                            .clickable { viewModel.navigateTo(AppScreen.SELLER_DASHBOARD) }
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Dashboard, contentDescription = null, tint = BrandGreen)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("لوحة الإعلانات", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { viewModel.logout() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("logout_button")
                ) {
                    Text("خروج آمن وسريع مغادرة", color = Color.White, fontWeight = FontWeight.Bold)
                }
            } else {
                // Login or Register Form
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(OffWhite, RoundedCornerShape(24.dp))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (isLoginTab) BrandGreen else Color.Transparent, RoundedCornerShape(24.dp))
                                    .clickable { isLoginTab = true }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("تسجيل الدخول", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (isLoginTab) Color.White else Color.DarkGray)
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (!isLoginTab) BrandGreen else Color.Transparent, RoundedCornerShape(24.dp))
                                    .clickable { isLoginTab = false }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("حساب جديد", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (!isLoginTab) Color.White else Color.DarkGray)
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        if (!isLoginTab) {
                            // Full Name
                            Text("الاسم المستعار", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                placeholder = { Text("مثال: يزن بوسيف") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            // Phone
                            Text("رقم جوال تواصل", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = phoneNo,
                                onValueChange = { phoneNo = it },
                                placeholder = { Text("مثال: +966500000000") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        // Email
                        Text("البريد الإلكتروني للإشعارات", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            placeholder = { Text("yourname@example.com") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_email_input"),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Password
                        Text("كلمة المرور", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            placeholder = { Text("**********") },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_password_input"),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp)
                        )

                        // Role check box switcher to simulate isAdmin
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable { loginAsAdmin = !loginAsAdmin }
                                .padding(vertical = 4.dp)
                        ) {
                            Checkbox(checked = loginAsAdmin, onCheckedChange = { loginAsAdmin = it })
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("الدخول كـ مشرف النظام العام (Admin Role)", fontSize = 12.sp, color = Color.DarkGray)
                        }

                        if (isLoginTab) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "نسيت كلمة المرور؟ استعادة حسابي 🔑",
                                color = BrandGreenDark,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { showResetModal = true }
                                    .padding(vertical = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Submit Button
                        Button(
                            onClick = {
                                if (email.isNotEmpty() && password.isNotEmpty()) {
                                    val finalName = if (isLoginTab) name.ifEmpty { email.substringBefore("@") } else name
                                    viewModel.login(email, finalName, loginAsAdmin)
                                } else {
                                    viewModel.addNotification("خطأ في البيانات ⚠️", "يرجى ملء خانه البريد الإلكتروني وكلمة المرور لتسجيل الجلسة.")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("auth_submit_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                if (isLoginTab) "سجل الدخول الآن" else "تأكيد وإنشاء الملامح",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }

    // Password Reset Modal dialog overlay
    if (showResetModal) {
        Dialog(onDismissRequest = { showResetModal = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("استرجاع كلمة المرور 🔑", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("أدخل البريد الإلكتروني المسجل وسيقوم نظام وسيط بلاس بإرسال رمز التمكين المؤقت فوراً بالمجان.", fontSize = 11.sp, color = Color.Gray)

                    Spacer(modifier = Modifier.height(14.dp))

                    Text("بريدك المعتمد للبحث", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = resetEmail,
                        onValueChange = { resetEmail = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (resetEmail.isNotEmpty()) {
                                    viewModel.addNotification(
                                        "رمز التمكين جاهز 📨",
                                        "تم إرسال بريد استعادة كلمة المرور لـ $resetEmail بنجاح. أوشكت المحاولة!"
                                    )
                                    showResetModal = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("طلب رمز الاستعادة", color = Color.White, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { showResetModal = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("رجوع للخلف", color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}
