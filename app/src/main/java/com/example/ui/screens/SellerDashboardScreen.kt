package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.AdEntity
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenDark
import com.example.ui.theme.BrandGreenLight
import com.example.ui.theme.OffWhite
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MarketplaceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerDashboardScreen(viewModel: MarketplaceViewModel, modifier: Modifier = Modifier) {
    val sellerAds by viewModel.sellerAds.collectAsState()
    var selectedTab by remember { mutableStateOf(0) } // 0 = Analytics, 1 = Active Ads, 2 = Pending Ads, 3 = Sold Ads

    // Calculate seller metrics dynamically
    val totalViews = sellerAds.sumOf { it.viewsCount }
    val totalEstimatedRevenue = sellerAds.sumOf { it.price }
    val activeAdsCount = sellerAds.count { it.status == "ACTIVE" }
    val pendingAdsCount = sellerAds.count { it.status == "PENDING" }
    val soldAdsCount = sellerAds.count { it.status == "SOLD" }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OffWhite)
    ) {
        // App Bar
        TopAppBar(
            title = { Text("لوحة تحكم البائع 📈", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
        )

        // Tab Navigation Headers
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            contentColor = BrandGreen,
            edgePadding = 12.dp
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                Text("إحصائيات البيع", modifier = Modifier.padding(14.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("نشط ($activeAdsCount)", modifier = Modifier.padding(14.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("قيد المراجعة ($pendingAdsCount)", modifier = Modifier.padding(14.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("مباع ($soldAdsCount)", modifier = Modifier.padding(14.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Subcontents depending on selected tab
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    // Analytics Panel
                    Column(modifier = Modifier.fillMaxSize()) {
                        Text("إحصائيات تداول ومبيعات السلع", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.Black)
                        Spacer(modifier = Modifier.height(10.dp))

                        // Score Boards
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AnalyticsCard(
                                title = "إجمالي المشاهدات",
                                value = "$totalViews زائر",
                                icon = Icons.Default.TrendingUp,
                                containerColor = BrandGreenLight,
                                contentColor = BrandGreenDark,
                                modifier = Modifier.weight(1f)
                            )

                            AnalyticsCard(
                                title = "العائد المتوقع",
                                value = viewModel.formatPrice(totalEstimatedRevenue),
                                icon = Icons.Default.Payments,
                                containerColor = Color(0xFFFEF3C7),
                                contentColor = Color(0xFFD97706),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AnalyticsCard(
                                title = "سلع نشطة",
                                value = "$activeAdsCount إعلان",
                                icon = Icons.Default.Storefront,
                                containerColor = Color(0xFFE0F2FE),
                                contentColor = Color(0xFF0369A1),
                                modifier = Modifier.weight(1f)
                            )

                            AnalyticsCard(
                                title = "تم بيعه",
                                value = "$soldAdsCount سلع",
                                icon = Icons.Default.Handshake,
                                containerColor = Color(0xFFD1FAE5),
                                contentColor = BrandGreenDark,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Dynamic tip
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("نصيحة تسويقية ⚡", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("الإعلانات التي تحتوي على صور واضحة وتفاصيل دقيقة في الوصف تحظى بنسبة تفاعل ومشاهدات أعلى بـ 75٪ مقارنة بالإعلانات الأخرى. احرص على تزويد المشتري بكافة التوضيحات لتقليل المحادثات الطويلة واستكمال البيع سريعاً.", fontSize = 11.sp, color = Color.DarkGray)
                            }
                        }
                    }
                }

                1 -> {
                    // Active Ads Tabs
                    val activeList = sellerAds.filter { it.status == "ACTIVE" }
                    SellerListingManager(activeList, viewModel, isActionable = true)
                }

                2 -> {
                    // Pending review Ads Tabs
                    val pendingList = sellerAds.filter { it.status == "PENDING" }
                    SellerListingManager(pendingList, viewModel, isActionable = false)
                }

                3 -> {
                    // Sold Ads Tabs
                    val soldList = sellerAds.filter { it.status == "SOLD" }
                    SellerListingManager(soldList, viewModel, isActionable = false)
                }
            }
        }
    }
}

// ----------------------------------------------------------------
// Sub-Composables
// ----------------------------------------------------------------

@Composable
fun AnalyticsCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = contentColor)
                Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = contentColor)
        }
    }
}

@Composable
fun SellerListingManager(ads: List<AdEntity>, viewModel: MarketplaceViewModel, isActionable: Boolean) {
    if (ads.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Inbox, contentDescription = null, modifier = Modifier.size(50.dp), tint = Color.LightGray)
                Spacer(modifier = Modifier.height(10.dp))
                Text("لا توجد إعلانات مطابقة حالياً", color = Color.Gray, fontSize = 13.sp)
            }
        }
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(ads) { ad ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        AsyncImage(
                            model = ad.imageUrl,
                            contentDescription = ad.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(75.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(ad.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(viewModel.formatPrice(ad.price), color = BrandGreenDark, fontWeight = FontWeight.Bold, fontSize = 12.sp)

                            Spacer(modifier = Modifier.height(4.dp))

                            Row {
                                Box(
                                    modifier = Modifier
                                        .background(BrandGreenLight, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(ad.category, color = BrandGreenDark, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Visibility, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("${ad.viewsCount} مشاهدة", color = Color.Gray, fontSize = 10.sp)
                                }
                            }

                            // Control buttons for sellers
                            if (isActionable) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Mark as sold trigger
                                    OutlinedButton(
                                        onClick = { viewModel.markAdAsSold(ad) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp),
                                        shape = RoundedCornerShape(6.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandGreen)
                                    ) {
                                        Text("تم البيع 🤝", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }

                                    // Delete listing trigger
                                    Button(
                                        onClick = { viewModel.deleteAd(ad) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp),
                                        shape = RoundedCornerShape(6.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                                    ) {
                                        Text("حذف 🗑️", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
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
