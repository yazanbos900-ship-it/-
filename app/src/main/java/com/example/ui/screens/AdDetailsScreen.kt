package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenDark
import com.example.ui.theme.BrandGreenLight
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MarketplaceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdDetailsScreen(viewModel: MarketplaceViewModel, modifier: Modifier = Modifier) {
    val selectedId by viewModel.selectedAdId.collectAsState()
    val advertisements by viewModel.advertisements.collectAsState()
    val activeUser by viewModel.currentUser.collectAsState()

    val ad = advertisements.find { it.id == selectedId }

    var showReportDialog by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("") }
    var showBuyModal by remember { mutableStateOf(false) }

    // Checkout modal variables
    var clientName by remember { mutableStateOf(activeUser.name) }
    var clientPhone by remember { mutableStateOf(activeUser.phone) }
    var clientAddress by remember { mutableStateOf("") }
    var selectedPayment by remember { mutableStateOf("الدفع عند الاستلام") }

    if (ad == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("عذراً، لم يتم العثور على الإعلان المطلق", color = Color.Gray, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(10.dp))
                Button(onClick = { viewModel.navigateTo(AppScreen.HOME) }) {
                    Text("العودة للرئيسية")
                }
            }
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFB))
    ) {
        // Top App Bar
        TopAppBar(
            title = { Text(ad.category, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = { viewModel.navigateTo(AppScreen.HOME) }) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "تراجع")
                }
            },
            actions = {
                IconButton(onClick = { viewModel.addToCart(ad) }) {
                    Icon(imageVector = Icons.Default.AddShoppingCart, contentDescription = "إضافة للسلة", tint = BrandGreen)
                }
                IconButton(onClick = { showReportDialog = true }) {
                    Icon(imageVector = Icons.Default.Flag, contentDescription = "إبلاغ عن محتوى", tint = Color.Red)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
        )

        // Contents
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            // High-quality image representation
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
            ) {
                AsyncImage(
                    model = ad.imageUrl,
                    contentDescription = ad.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // High status flag indicator
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .background(
                            color = when (ad.status) {
                                "SOLD" -> Color.Red
                                "PENDING" -> Color(0xFFF59E0B)
                                else -> BrandGreen
                            },
                            shape = RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    val statusText = when (ad.status) {
                        "SOLD" -> "مباع 🔴"
                        "PENDING" -> "قيد المراجعة 🕒"
                        else -> "نشط ومتاح ✅"
                    }
                    Text(statusText, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Core Ad Information Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = ad.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = viewModel.formatPrice(ad.price),
                            color = BrandGreenDark,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Visibility, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${ad.viewsCount} مشاهدة", color = Color.Gray, fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = Color(0xFFE5E7EB))
                    Spacer(modifier = Modifier.height(10.dp))

                    // Location / City & Date info
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Place, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(ad.city, color = Color.DarkGray, fontSize = 13.sp)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Category, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(ad.category, color = Color.DarkGray, fontSize = 13.sp)
                        }
                    }
                }
            }

            // Description Body Group
            Text(
                text = "التفاصيل والوصف الكامل",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Text(
                    text = ad.description,
                    fontSize = 14.sp,
                    color = Color.DarkGray,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Justify,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Seller Card and communication
            Text(
                text = "معلومات البائع وصاحب الإعلان",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = BrandGreenLight.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(BrandGreen, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ad.sellerName.take(1),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(ad.sellerName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("عضو موثق وممتاز • اتصال متاح", color = Color.Gray, fontSize = 11.sp)
                    }

                    // Contact phone pill click action
                    IconButton(
                        onClick = { viewModel.addNotification("نسخ الرقم", "تم نسخ رقم البائع ${ad.sellerPhone} بنجاح.") },
                        modifier = Modifier.background(Color.White, CircleShape)
                    ) {
                        Icon(Icons.Default.Phone, contentDescription = "اتصال", tint = BrandGreen)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // Action Toolbar: Chat with Seller & Purchase Checkout Modal
        Surface(
            modifier = Modifier.fillMaxWidth(),
            tonalElevation = 8.dp,
            color = Color.White
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Buy Now Action
                Button(
                    onClick = { showBuyModal = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("buy_now_ad_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                    shape = RoundedCornerShape(10.dp),
                    enabled = ad.status == "ACTIVE"
                ) {
                    Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("شراء السلعة فوراً", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                }

                // Chat with Seller
                OutlinedButton(
                    onClick = {
                        viewModel.openChatRoom(ad.sellerName, ad.id, ad.title)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("chat_seller_ad_button"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandGreenDark)
                ) {
                    Icon(Icons.Default.Forum, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("دردشة مع البائع", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }

    // Report Dialog Sheet Overlay representation
    if (showReportDialog) {
        Dialog(onDismissRequest = { showReportDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("الإبلاغ عن محتوى مخالف أو احتيالي 🛡️", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("يرجى اختيار أو كتابة سبب اعتراضك وسيقوم مراقبو الجودة بالتحقيق فيه وتجميد الحساب إذا تعين.", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(14.dp))

                    val options = listOf("معلومات وصور مضللة وكاذبة", "سعر مبالغ فيه بهدف الاحتيال والوهم", "سلعة ممنوعة أو مخلة بالآداب والأمن", "صاحب الإعلان مريب ولا يستجيب بشكل قانوني")
                    options.forEach { opt ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { reportReason = opt }
                                .padding(vertical = 8.dp)
                        ) {
                            RadioButton(selected = reportReason == opt, onClick = { reportReason = opt })
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(opt, fontSize = 12.sp)
                        }
                    }

                    OutlinedTextField(
                        value = reportReason,
                        onValueChange = { reportReason = it },
                        placeholder = { Text("أو اكتب سبباً مخصصاً...", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2,
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (reportReason.isNotEmpty()) {
                                    viewModel.reportAd(ad.id, reportReason)
                                    showReportDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("إرسال البلاغ الآن", color = Color.White)
                        }

                        OutlinedButton(
                            onClick = { showReportDialog = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("إلغاء الأمر", color = Color.Gray)
                        }
                    }
                }
            }
        }
    }

    // Purchase Dialog (Local checkout modal processing)
    if (showBuyModal) {
        Dialog(onDismissRequest = { showBuyModal = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("إجراءات الشراء الآمن والطلب الجديد 📦", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("سيتم تحييد وحفظ قيمة السلعة لخدمة الضمان والوسيط الآمن لمنع المنازعات الإلكترونية.", fontSize = 12.sp, color = Color.Gray)

                    Spacer(modifier = Modifier.height(14.dp))

                    Text("اسم المشتري المستلم", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = clientName,
                        onValueChange = { clientName = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("رقم الجوال لتأكيد الشحن", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = clientPhone,
                        onValueChange = { clientPhone = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("عنوان التوصيل والإرسال بالكامل", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = clientAddress,
                        onValueChange = { clientAddress = it },
                        placeholder = { Text("مثال: دمشق - حي الشعلان - شارع الميسات", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("طريقة السداد المفضلة", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("الدفع عند الاستلام", "محفظة وسيط بلاس").forEach { p ->
                            val isSel = selectedPayment == p
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, if (isSel) BrandGreen else Color.LightGray, RoundedCornerShape(8.dp))
                                    .background(if (isSel) BrandGreenLight.copy(alpha = 0.5f) else Color.White)
                                    .clickable { selectedPayment = p }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(p, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSel) BrandGreenDark else Color.DarkGray)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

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
                            Text("السعر الإجمالي للسلعة:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(viewModel.formatPrice(ad.price), fontSize = 13.sp, color = BrandGreenDark, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (clientName.isNotEmpty() && clientPhone.isNotEmpty() && clientAddress.isNotEmpty()) {
                                    viewModel.addToCart(ad)
                                    viewModel.processCheckout(clientName, clientPhone, clientAddress, selectedPayment)
                                    showBuyModal = false
                                } else {
                                    viewModel.addNotification("خطأ في الطلب ⚠️", "يرجى تعبئة كافة الحقول والعناوين لإرسال وتوصيل المنتج بنجاح.")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("تأكيد وحفظ الشراء", color = Color.White, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { showBuyModal = false },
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
