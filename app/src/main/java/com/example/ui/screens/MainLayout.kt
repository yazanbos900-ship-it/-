package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenDark
import com.example.ui.theme.BrandGreenLight
import com.example.ui.theme.OffWhite
import com.example.ui.theme.SoftGray
import com.example.ui.utils.ArabicLocaleWrapper
import com.example.viewmodel.AppScreen
import com.example.viewmodel.AppCurrency
import com.example.viewmodel.MarketplaceViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainLayout(viewModel: MarketplaceViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()
    val isUpdateAvailable by viewModel.isUpdateAvailable.collectAsState()
    val unreadNotifications by viewModel.unreadNotificationsCount.collectAsState()
    val notificationsAll by viewModel.notifications.collectAsState()
    val selectedCurrency by viewModel.selectedCurrency.collectAsState()
    val exchangeRate by viewModel.usdToSypExchangeRate.collectAsState()

    var showNotificationsDrawer by remember { mutableStateOf(false) }

    val activeUser by viewModel.currentUser.collectAsState()

    // RTL configuration wrap for Arabic experience
    ArabicLocaleWrapper {
        if (!activeUser.isLoggedIn) {
            AuthScreen(viewModel = viewModel, modifier = Modifier.fillMaxSize())
        } else {
            Scaffold(
            topBar = {
                // Global top brand bar with notification badge count
                Surface(
                    color = Color.White,
                    tonalElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .windowInsetsPadding(WindowInsets.statusBars),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(BrandGreen, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("W", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("وسيط بلاس", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = BrandGreenDark)
                                Text("1$ = ${exchangeRate.toInt()} ل.س", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Network test toggle + Currency Toggle + Notification Badge
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Beautiful, compact dual-pill currency toggle
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(SoftGray)
                                    .padding(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(if (selectedCurrency == AppCurrency.SYP) BrandGreen else Color.Transparent)
                                        .clickable { viewModel.selectCurrency(AppCurrency.SYP) }
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "ل.س",
                                        color = if (selectedCurrency == AppCurrency.SYP) Color.White else Color.Gray,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(if (selectedCurrency == AppCurrency.USD) BrandGreen else Color.Transparent)
                                        .clickable { viewModel.selectCurrency(AppCurrency.USD) }
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$",
                                        color = if (selectedCurrency == AppCurrency.USD) Color.White else Color.Gray,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Signal trigger to simulate offline state
                            IconButton(onClick = { viewModel.simulateNetworkStatus(!isOnline) }) {
                                Icon(
                                    imageVector = if (isOnline) Icons.Default.Wifi else Icons.Default.WifiOff,
                                    contentDescription = "الاتصال",
                                    tint = if (isOnline) BrandGreen else Color.Red,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Box(modifier = Modifier.wrapContentSize()) {
                                IconButton(onClick = {
                                    showNotificationsDrawer = true
                                    viewModel.markAllNotificationsAsRead()
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.NotificationsNone,
                                        contentDescription = "الإشعارات",
                                        tint = Color.DarkGray,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                if (unreadNotifications > 0) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = (-2).dp, y = 2.dp)
                                            .size(16.dp)
                                            .background(Color.Red, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$unreadNotifications",
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            bottomBar = {
                // Bottom M3 Navigation Bar with proper insets padding
                NavigationBar(
                    containerColor = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    NavigationBarItem(
                        selected = currentScreen == AppScreen.HOME || currentScreen == AppScreen.AD_DETAILS,
                        onClick = { viewModel.navigateTo(AppScreen.HOME) },
                        icon = { Icon(Icons.Default.Storefront, contentDescription = "السوق") },
                        label = { Text("السوق العام", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = BrandGreenDark,
                            indicatorColor = BrandGreen
                        )
                    )

                    NavigationBarItem(
                        selected = currentScreen == AppScreen.SELLER_DASHBOARD,
                        onClick = { viewModel.navigateTo(AppScreen.SELLER_DASHBOARD) },
                        icon = { Icon(Icons.Default.Dashboard, contentDescription = "إعلاناتي") },
                        label = { Text("إعلاناتي", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = BrandGreenDark,
                            indicatorColor = BrandGreen
                        )
                    )

                    NavigationBarItem(
                        selected = currentScreen == AppScreen.POST_AD,
                        onClick = { viewModel.navigateTo(AppScreen.POST_AD) },
                        icon = { Icon(Icons.Default.AddBox, contentDescription = "أضف بلاس") },
                        label = { Text("أضف إعلان", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = BrandGreenDark,
                            indicatorColor = BrandGreen
                        )
                    )

                    NavigationBarItem(
                        selected = currentScreen == AppScreen.CHATS,
                        onClick = { viewModel.navigateTo(AppScreen.CHATS) },
                        icon = {
                            Icon(Icons.Default.Forum, contentDescription = "الرسائل")
                        },
                        label = { Text("الدردشة", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = BrandGreenDark,
                            indicatorColor = BrandGreen
                        )
                    )

                    NavigationBarItem(
                        selected = currentScreen == AppScreen.CART,
                        onClick = { viewModel.navigateTo(AppScreen.CART) },
                        icon = {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "السلة")
                        },
                        label = { Text("السلة", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = BrandGreenDark,
                            indicatorColor = BrandGreen
                        )
                    )

                    val activeUser by viewModel.currentUser.collectAsState()
                    if (activeUser.isLoggedIn && activeUser.isAdmin) {
                        NavigationBarItem(
                            selected = currentScreen == AppScreen.ADMIN_DASHBOARD,
                            onClick = { viewModel.navigateTo(AppScreen.ADMIN_DASHBOARD) },
                            icon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = "الإدارة") },
                            label = { Text("الإدارة", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = BrandGreenDark,
                                indicatorColor = BrandGreen
                            )
                        )
                    }

                    NavigationBarItem(
                        selected = currentScreen == AppScreen.LOGIN,
                        onClick = { viewModel.navigateTo(AppScreen.LOGIN) },
                        icon = { Icon(Icons.Default.Person, contentDescription = "حسابي") },
                        label = { Text("الملف الشخصي", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = BrandGreenDark,
                            indicatorColor = BrandGreen
                        )
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Page routing selection
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                    },
                    label = "page_transition"
                ) { screen ->
                    when (screen) {
                        AppScreen.HOME -> HomeScreen(viewModel = viewModel)
                        AppScreen.AD_DETAILS -> AdDetailsScreen(viewModel = viewModel)
                        AppScreen.CHATS -> ChatsScreen(viewModel = viewModel)
                        AppScreen.POST_AD -> PostAdScreen(viewModel = viewModel)
                        AppScreen.SELLER_DASHBOARD -> SellerDashboardScreen(viewModel = viewModel)
                        AppScreen.ADMIN_DASHBOARD -> AdminDashboardScreen(viewModel = viewModel)
                        AppScreen.ORDERS -> OrdersScreen(viewModel = viewModel)
                        AppScreen.CART -> CartScreen(viewModel = viewModel)
                        AppScreen.LOGIN -> AuthScreen(viewModel = viewModel)
                    }
                }

                // 1. Offline Visual Block Overlay indicating when network is dropped
                AnimatedVisibility(
                    visible = !isOnline,
                    enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Red.copy(alpha = 0.95f))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.CloudOff, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("أنت تعمل حالياً في وضع عدم الاتصال", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("تم تحميل السلع وبيانات المحادثات من التخزين المحلي الآمن لـ وسيط بلاس.", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp)
                                }
                            }
                            
                            Button(
                                onClick = { viewModel.simulateNetworkStatus(true) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text("مزامنة الآن", color = Color.Red, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // 2. App Update Overlay triggers fresh asset notification alerts
                AnimatedVisibility(
                    visible = isUpdateAvailable,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2937)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BrandGreen, RoundedCornerShape(12.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = BrandGreen)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("تحديث متوفر لتطبيق وسيط بلاس!", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("يتوفر إصدار جديد مسرّع ومغلف (PWA Capacitor v2.4) يضم حلول دردشة أفضل وإجراءات سداد أسرع.", color = Color.LightGray, fontSize = 11.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { viewModel.dismissUpdate(); viewModel.addNotification("تم التحديث!", "يقوم وسيط بلاس بتشغيل الإصدار الأحدث من مخدم السيرفر الموحد.") },
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Text("تحديث وتحديث الملفات", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = { viewModel.dismissUpdate() },
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Text("لاحقاً", color = Color.LightGray, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }

                // Snack message alert popup for instant notifications
                val latestNotification = notificationsAll.firstOrNull { !it.isRead }
                if (latestNotification != null) {
                    var showToast by remember(latestNotification.id) { mutableStateOf(true) }

                    LaunchedEffect(latestNotification.id) {
                        delay(6000)
                        showToast = false
                    }

                    AnimatedVisibility(
                        visible = showToast,
                        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 100.dp)
                            .padding(horizontal = 16.dp)
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF10B981)),
                            shape = RoundedCornerShape(10.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showToast = false }
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(Color.White.copy(alpha = 0.2f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(latestNotification.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(latestNotification.message, color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp, maxLines = 1)
                                }
                                Icon(Icons.Default.Close, contentDescription = "غلق", tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

    // Full Notifications Tray Modal dialog description
    if (showNotificationsDrawer) {
        Dialog(onDismissRequest = { showNotificationsDrawer = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(450.dp)
                    .padding(8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("مركز الإشعارات والتنبيهات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { showNotificationsDrawer = false }) {
                            Icon(Icons.Default.Close, contentDescription = "غلق")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = Color(0xFFF3F4F6))
                    Spacer(modifier = Modifier.height(10.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(notificationsAll) { item ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = if (item.isRead) OffWhite else BrandGreenLight.copy(alpha = 0.3f)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(if (item.isRead) Color.Gray else BrandGreen, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(item.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Black)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(item.message, fontSize = 11.sp, color = Color.DarkGray)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
