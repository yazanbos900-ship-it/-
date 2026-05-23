package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.example.viewmodel.AppCurrency
import com.example.data.AdEntity
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenDark
import com.example.ui.theme.BrandGreenLight
import com.example.ui.theme.OffWhite
import com.example.viewmodel.MarketplaceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(viewModel: MarketplaceViewModel, modifier: Modifier = Modifier) {
    val advertisements by viewModel.advertisements.collectAsState()
    val ordersList by viewModel.ordersList.collectAsState()

    val currentExchangeRate by viewModel.usdToSypExchangeRate.collectAsState()
    var exchangeRateStr by remember { mutableStateOf("") }
    LaunchedEffect(currentExchangeRate) {
        exchangeRateStr = currentExchangeRate.toInt().toString()
    }

    // Filter pending ads
    val pendingAdsList = advertisements.filter { it.status == "PENDING" }

    // Hardcoded stats representation
    val totalUsersCount = 1450
    val totalReportsCount = 12
    val totalAdsCount = advertisements.size
    val totalSalesCompleted = ordersList.size

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OffWhite)
    ) {
        // Top App Bar
        TopAppBar(
            title = { Text("لوحة تحكم المشرف 🛡️ (الرصد المستمر)", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
        )

        // Admin Stats Row Grid
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Text("إحصائيات النظام الفنية", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminStatCard(title = "أعضاء النشاط", value = "$totalUsersCount عضو", icon = Icons.Default.People, modifier = Modifier.weight(1f))
                AdminStatCard(title = "البلاغات المودعة", value = "$totalReportsCount شكوى", icon = Icons.Default.Flag, modifier = Modifier.weight(1f), iconColor = Color.Red)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminStatCard(title = "إجمالي السلع", value = "$totalAdsCount إعلان", icon = Icons.Default.FormatListBulleted, modifier = Modifier.weight(1f))
                AdminStatCard(title = "طلبات الشراء", value = "$totalSalesCompleted صفقة", icon = Icons.Default.Handshake, modifier = Modifier.weight(1f), iconColor = BrandGreen)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Section: Admin Exchange Rate management
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("إدارة سعر الصرف للعملة في وسيط بلاس", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = BrandGreenDark)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("تحديد قيمة 1 دولار أمريكي ($) مقابل الليرة السورية (ل.س)", fontSize = 11.sp, color = Color.Gray)
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = exchangeRateStr,
                            onValueChange = { exchangeRateStr = it },
                            placeholder = { Text("مثال: 13600") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            label = { Text("سعر الصرف (ل.س)", fontSize = 11.sp) }
                        )
                        
                        Button(
                            onClick = {
                                val rateVal = exchangeRateStr.toDoubleOrNull()
                                if (rateVal != null && rateVal > 0.0) {
                                    viewModel.updateExchangeRate(rateVal)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(52.dp)
                        ) {
                            Text("تحديث العملة", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Section: Pending Ads List
            Text(
                text = "الإعلانات المضافة حديثاً قيد المراجعة والتدقيق (${pendingAdsList.size})",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (pendingAdsList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.TaskAlt, contentDescription = null, modifier = Modifier.size(50.dp), tint = BrandGreen)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("تمت مراجعة كافة الإعلانات وموافقة عليها!", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("السيستم آمن ومستقر بالكامل.", color = Color.LightGray, fontSize = 11.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(pendingAdsList) { ad ->
                        AdminApprovalRow(ad = ad, viewModel = viewModel)
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------------------
// Sub-Composables
// ----------------------------------------------------------------

@Composable
fun AdminStatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    iconColor: Color = Color.Gray
) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(OffWhite, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(title, fontSize = 10.sp, color = Color.Gray)
                Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            }
        }
    }
}

@Composable
fun AdminApprovalRow(ad: AdEntity, viewModel: MarketplaceViewModel) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                AsyncImage(
                    model = ad.imageUrl,
                    contentDescription = ad.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(70.dp)
                        .clip(RoundedCornerShape(8.dp))
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ad.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "السعر المدخل: ${viewModel.formatPrice(ad.price)} • المدينة: ${ad.city}",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "بواسطة المعلم: '${ad.sellerName}'",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandGreenDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "تفاصيل الوصف: ${ad.description}",
                fontSize = 11.sp,
                color = Color.DarkGray,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 16.sp,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            Divider(color = Color(0xFFF3F4F6))

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.adminApproveAd(ad.id) },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .testTag("admin_approve_${ad.id}")
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("قبول ونشر", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                OutlinedButton(
                    onClick = { viewModel.adminRejectAd(ad.id) },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .testTag("admin_reject_${ad.id}")
                ) {
                    Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Red)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("رفض وحظر", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Red)
                }
            }
        }
    }
}
