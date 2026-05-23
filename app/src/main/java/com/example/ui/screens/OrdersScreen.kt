package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.OrderEntity
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenDark
import com.example.ui.theme.BrandGreenLight
import com.example.ui.theme.OffWhite
import com.example.viewmodel.MarketplaceViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(viewModel: MarketplaceViewModel, modifier: Modifier = Modifier) {
    val ordersList by viewModel.ordersList.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OffWhite)
    ) {
        // App header
        TopAppBar(
            title = { Text("مشترياتي وطلبات الشحن 📦", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
        )

        if (ordersList.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(68.dp), tint = Color.LightGray)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("لا توجد فواتير أو مشتريات حالياً", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("عند شرائك أي سلعة من بوابات الدفع أو خدمة الضمان لوسيط بلاس ستظهر هنا بالتفصيل للمتابعة والتتبع السريع.", color = Color.LightGray, fontSize = 12.sp)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(ordersList) { order ->
                    OrderTrackingCard(order = order, viewModel = viewModel)
                }
            }
        }
    }
}

// ----------------------------------------------------------------
// Sub-Composables
// ----------------------------------------------------------------

@Composable
fun OrderTrackingCard(order: OrderEntity, viewModel: MarketplaceViewModel) {
    val formatter = SimpleDateFormat("dd MMMM yyyy - hh:mm a", Locale("ar"))
    val formattedDate = formatter.format(Date(order.orderDate))

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("طلب رقم: #${10000 + order.id}", fontSize = 12.sp, color = Color.Gray)
                    Text(formattedDate, fontSize = 11.sp, color = Color.Gray)
                }

                // Delivery current status
                Box(
                    modifier = Modifier
                        .background(BrandGreenLight, RoundedCornerShape(20.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = when (order.status) {
                            "PROCESSING" -> "جاري تجهيز الشحنة 🕒"
                            "SHIPPED" -> "تم التوصيل وسريان الضمان البنكي ✅"
                            else -> "قيد التوصيل 🚚"
                        },
                        color = BrandGreenDark,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = Color(0xFFF3F4F6))
            Spacer(modifier = Modifier.height(12.dp))

            // Item brief info
            Row(modifier = Modifier.fillMaxWidth()) {
                AsyncImage(
                    model = order.imageUrl,
                    contentDescription = order.adTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(65.dp)
                        .clip(RoundedCornerShape(8.dp))
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.adTitle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "القيمة الإجمالية المدفوعة: ${viewModel.formatPrice(order.adPrice)}",
                        fontSize = 12.sp,
                        color = BrandGreenDark,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Customer detail specs
            Card(
                colors = CardDefaults.cardColors(containerColor = OffWhite),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("الاسم والمستلم: ${order.buyerName}", fontSize = 11.sp, color = Color.DarkGray)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Place, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("طريق التسليم: ${order.deliveryAddress}", fontSize = 11.sp, color = Color.DarkGray)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Payment, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("بوابة السداد: ${order.paymentMethod}", fontSize = 11.sp, color = Color.DarkGray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Steps Progress flow
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShippingStepIndicator(label = "تم الطلب", completed = true)
                ShippingDivider(active = true)
                ShippingStepIndicator(label = "التوجيه والدفع", completed = true)
                ShippingDivider(active = order.status != "PROCESSING")
                ShippingStepIndicator(label = "توصيل آمن", completed = order.status != "PROCESSING")
            }
        }
    }
}

@Composable
fun ShippingStepIndicator(label: String, completed: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .background(if (completed) BrandGreen else Color.LightGray, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (completed) {
                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if (completed) BrandGreenDark else Color.Gray)
    }
}

@Composable
fun ShippingDivider(active: Boolean) {
    Box(
        modifier = Modifier
            .width(50.dp)
            .height(2.dp)
            .background(if (active) BrandGreen else Color.LightGray)
    )
}
