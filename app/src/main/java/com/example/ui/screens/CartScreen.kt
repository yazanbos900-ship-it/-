package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.window.Dialog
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
fun CartScreen(viewModel: MarketplaceViewModel, modifier: Modifier = Modifier) {
    val cartItems by viewModel.cartItems.collectAsState()
    val activeUser by viewModel.currentUser.collectAsState()

    var showCheckoutModal by remember { mutableStateOf(false) }

    // Checkout form keys
    var fullName by remember { mutableStateOf(activeUser.name) }
    var phoneNo by remember { mutableStateOf(activeUser.phone) }
    var deliveryAddr by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("الدفع عند الاستلام") }

    val totalCost = cartItems.sumOf { it.price }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OffWhite)
    ) {
        // App top header
        TopAppBar(
            title = { Text("سلة المشتريات الآمنة 🛒", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            actions = {
                if (cartItems.isNotEmpty()) {
                    IconButton(onClick = { viewModel.clearCart() }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "تفريغ السلة", tint = Color.Red)
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
        )

        if (cartItems.isEmpty()) {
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
                    Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(68.dp), tint = Color.LightGray)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("سلة الشراء خالية تماماً", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("ابدأ بتصفح السلع الرائعة في الصفحة الرئيسية واضغط 'إضافة للسلة' أو 'الشراء الآمن'.", color = Color.LightGray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.navigateTo(AppScreen.HOME) },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                    ) {
                        Text("اذهب للتسوق والتصفح", color = Color.White)
                    }
                }
            }
        } else {
            Column(modifier = Modifier.weight(1f)) {
                // List of items in cart
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(cartItems) { item ->
                        CartItemRow(ad = item, viewModel = viewModel, onRemove = { viewModel.removeFromCart(item) })
                    }
                }

                // Summary Cost Card
                Surface(
                    color = Color.White,
                    tonalElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("العدد الإجمالي:", fontSize = 13.sp, color = Color.Gray)
                            Text("${cartItems.size} سلع", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("حساب السلة الصافي:", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(viewModel.formatPrice(totalCost), fontSize = 16.sp, color = BrandGreenDark, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = { showCheckoutModal = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("checkout_cart_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("الذهاب لإنهاء الطلب والدفع الآمن", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Advanced checkout modal popup
    if (showCheckoutModal) {
        Dialog(onDismissRequest = { showCheckoutModal = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("إجراءات الشراء والدفع المضمون 🛡️", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("ستقوم خدمة وسيط بلاس بخصم القيمة وحجزها لحين تأكيد تسلم السلعة من شركة الشحن لضمان حقك بالكامل.", fontSize = 11.sp, color = Color.Gray)

                    Spacer(modifier = Modifier.height(14.dp))

                    Text("اسم المستلم", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("جوال المستلم للتنسيق", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = phoneNo,
                        onValueChange = { phoneNo = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("عنوان التوصيل السكني", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = deliveryAddr,
                        onValueChange = { deliveryAddr = it },
                        placeholder = { Text("مثال: جدة - حي الحمراء - شارع فلسطين منزل 4", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("بوابة الشحن والدفع الآمن", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf("الدفع عند الاستلام", "محفظة وسيط بلاس").forEach { m ->
                            val isSel = paymentMethod == m
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, if (isSel) BrandGreen else Color.LightGray, RoundedCornerShape(8.dp))
                                    .background(if (isSel) BrandGreenLight.copy(alpha = 0.5f) else Color.White)
                                    .clickable { paymentMethod = m }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(m, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSel) BrandGreenDark else Color.DarkGray)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F4F6)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("الحساب الكلي:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(viewModel.formatPrice(totalCost), fontSize = 12.sp, color = BrandGreenDark, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (fullName.isNotEmpty() && phoneNo.isNotEmpty() && deliveryAddr.isNotEmpty()) {
                                    viewModel.processCheckout(fullName, phoneNo, deliveryAddr, paymentMethod)
                                    showCheckoutModal = false
                                } else {
                                    viewModel.addNotification("خطأ في عملية الدفع ⚠️", "يرجى تعبئة كافة الحقول وكتابة عنوان السكن لتمرير الشحنة بشكل سليم.")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("تأكيد وشراء السلعة", color = Color.White, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { showCheckoutModal = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("تراجع الآن", color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CartItemRow(ad: AdEntity, viewModel: MarketplaceViewModel, onRemove: () -> Unit) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = ad.imageUrl,
                contentDescription = ad.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(8.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(ad.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(2.dp))
                Text(viewModel.formatPrice(ad.price), color = BrandGreenDark, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text("الموقع: ${ad.city} • بائع: ${ad.sellerName}", fontSize = 10.sp, color = Color.Gray)
            }

            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Delete, contentDescription = "حذف من السلة", tint = Color.Red)
            }
        }
    }
}
