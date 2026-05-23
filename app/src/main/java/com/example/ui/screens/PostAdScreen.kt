package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenDark
import com.example.ui.theme.BrandGreenLight
import com.example.ui.theme.OffWhite
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MarketplaceViewModel
import com.example.viewmodel.AppCurrency

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostAdScreen(viewModel: MarketplaceViewModel, modifier: Modifier = Modifier) {
    // Current wizard step: 1 = Basic/Category, 2 = Description & Location, 3 = Photo & Confirmation
    var currentStep by remember { mutableStateOf(1) }

    val activeCurrency by viewModel.selectedCurrency.collectAsState()
    val currencySuffixText = if (activeCurrency == AppCurrency.USD) "دولار أمريكي" else "ليرة سورية"

    // Form states
    var title by remember { mutableStateOf("") }
    var priceStr by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("عقارات") }
    var description by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("دمشق") }
    var imageUrl by remember { mutableStateOf("") }
    var productCondition by remember { mutableStateOf("جديد") }

    // Error states for dynamic client-side field validation before submission
    var titleError by remember { mutableStateOf<String?>(null) }
    var priceError by remember { mutableStateOf<String?>(null) }
    var descError by remember { mutableStateOf<String?>(null) }

    val categories = listOf("عقارات", "سيارات", "إلكترونيات", "وظائف", "خدمات", "أخرى")
    val cities = listOf("دمشق", "حلب", "حمص", "اللاذقية", "طرطوس")

    fun validateStep1(): Boolean {
        var isValid = true
        if (title.trim().length < 5) {
            titleError = "يجب أن يكون عنوان الإعلان 5 أحرف على الأقل"
            isValid = false
        } else {
            titleError = null
        }

        val parsedPrice = priceStr.toDoubleOrNull()
        if (parsedPrice == null || parsedPrice <= 0.0) {
            priceError = "يرجى تحديد سعر بيع حقيقي أكبر من صفر"
            isValid = false
        } else {
            priceError = null
        }
        return isValid
    }

    fun validateStep2(): Boolean {
        var isValid = true
        if (description.trim().length < 10) {
            descError = "الوصف قصير جداً، يرجى كتابة تفاصيل السلعة بحد أدنى 10 أحرف"
            isValid = false
        } else {
            descError = null
        }
        return isValid
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OffWhite)
    ) {
        // App Header
        TopAppBar(
            title = { Text("أضف إعلان جديد للبيع 📢", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
        )

        // Wizard Steps Progress Indicator
        WizardProgressBar(currentStep = currentStep)

        // Form Area
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            when (currentStep) {
                1 -> {
                    // Step 1: Basics
                    Text("الخطوة 1: الأساسيات والتسعير", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; if(titleError != null) validateStep1() },
                        label = { Text("عنوان الإعلان") },
                        placeholder = { Text("مثال: آيفون 15 برو جديد للبيع بسعر ممتاز") },
                        isError = titleError != null,
                        supportingText = titleError?.let { { Text(it, color = Color.Red) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("post_ad_title_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = priceStr,
                        onValueChange = { priceStr = it; if(priceError != null) validateStep1() },
                        label = { Text("السعر المالي ($currencySuffixText)") },
                        placeholder = { Text(if (activeCurrency == AppCurrency.USD) "مثال: 100" else "مثال: 1360000") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = priceError != null,
                        supportingText = priceError?.let { { Text(it, color = Color.Red) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("post_ad_price_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("التصنيف الرئيسي للسلعة", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                    Spacer(modifier = Modifier.height(6.dp))
                    categories.forEach { cat ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { category = cat }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(selected = category == cat, onClick = { category = cat })
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(cat)
                        }
                    }
                }

                2 -> {
                    // Step 2: Description & Properties
                    Text("الخطوة 2: الوصف وقرية العرض", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it; if(descError != null) validateStep2() },
                        label = { Text("الوصف والشرح المفصل") },
                        placeholder = { Text("اكتب تفاصيل حالة السلعة، الملحقات، العيوب إن وجدت، وشروط البيع بوضوح") },
                        isError = descError != null,
                        supportingText = descError?.let { { Text(it, color = Color.Red) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .testTag("post_ad_desc_input"),
                        maxLines = 5,
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text("حالة السلعة المذكورة", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf("جديد", "مستعمل بحالة ممتازة", "مستعمل بحالة متوسطة").forEach { cond ->
                            val isSel = productCondition == cond
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, if (isSel) BrandGreen else Color.LightGray, RoundedCornerShape(8.dp))
                                    .background(if (isSel) BrandGreenLight.copy(alpha = 0.5f) else Color.White)
                                    .clickable { productCondition = cond }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(cond, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSel) BrandGreenDark else Color.DarkGray)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text("مدينة البيع والتسليم", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        cities.forEach { name ->
                            val isSel = city == name
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, if (isSel) BrandGreen else Color.LightGray, RoundedCornerShape(24.dp))
                                    .background(if (isSel) BrandGreen else Color.White)
                                    .clickable { city = name }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(name, color = if (isSel) Color.White else Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                3 -> {
                    // Step 3: Photos and final submits
                    Text("الخطوة 3: الصور والمراجعة النهائية", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = imageUrl,
                        onValueChange = { imageUrl = it },
                        label = { Text("رابط صورة السلعة (URL)") },
                        placeholder = { Text("أدخل رابط صورة (يمكن تركه فارغاً لاستخدام صور تلقائية)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (imageUrl.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = imageUrl,
                                contentDescription = "معاينة الصورة المرفقة",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        // Helpful suggestion
                        Card(
                            colors = CardDefaults.cardColors(containerColor = BrandGreenLight.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = BrandGreenDark)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("في حالة تركت رابط الصورة فارغاً، سيقوم وسيط بلاس باختيار صورة تصنيفية فاخرة تعبر عن قسم ($category) لتمثيل سلعتك.", fontSize = 11.sp, color = BrandGreenDark)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Final Check Box specifications review
                    Text("معاينة تفاصيل الإعلان", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("العنوان: $title", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("القسم: $category • المدينة: $city", fontSize = 11.sp, color = Color.Gray)
                            Text("السعر للتداول: $priceStr $currencySuffixText", fontSize = 12.sp, color = BrandGreenDark, fontWeight = FontWeight.Bold)
                            Text("الحالة المحددة: $productCondition", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }

        // Action Buttons Row (Navigating steps)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            tonalElevation = 8.dp,
            color = Color.White
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (currentStep > 1) {
                    OutlinedButton(
                        onClick = { currentStep -= 1 },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("السابق", color = Color.Gray)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                }

                Button(
                    onClick = {
                        if (currentStep == 1 && validateStep1()) {
                            currentStep = 2
                        } else if (currentStep == 2 && validateStep2()) {
                            currentStep = 3
                        } else if (currentStep == 3) {
                            // Submitting!
                            val priceDouble = priceStr.toDoubleOrNull() ?: 0.0
                            val exchangeRate = viewModel.usdToSypExchangeRate.value
                            val finalPrice = if (viewModel.selectedCurrency.value == AppCurrency.SYP) {
                                priceDouble / exchangeRate
                            } else {
                                priceDouble
                            }
                            viewModel.createAd(title, description, finalPrice, category, city, imageUrl)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("post_ad_wizard_action"),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                ) {
                    Text(
                        if (currentStep == 3) "انشر الإعلان للمراجعة 🚀" else "التالي",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun WizardProgressBar(currentStep: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        WizardStepBadge(label = "الأساسيات", active = currentStep >= 1, completed = currentStep > 1, stepNum = "1")
        Divider(color = if (currentStep > 1) BrandGreen else Color.LightGray, modifier = Modifier.weight(1f).height(2.dp).padding(horizontal = 8.dp))
        WizardStepBadge(label = "التفاصيل", active = currentStep >= 2, completed = currentStep > 2, stepNum = "2")
        Divider(color = if (currentStep > 2) BrandGreen else Color.LightGray, modifier = Modifier.weight(1f).height(2.dp).padding(horizontal = 8.dp))
        WizardStepBadge(label = "الصور والنشر", active = currentStep >= 3, completed = currentStep > 3, stepNum = "3")
    }
}

@Composable
fun WizardStepBadge(label: String, active: Boolean, completed: Boolean, stepNum: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .background(
                    if (completed) BrandGreen else if (active) BrandGreenLight else Color(0xFFE5E7EB),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (completed) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
            } else {
                Text(
                    text = stepNum,
                    color = if (active) BrandGreenDark else Color.Gray,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (active) BrandGreenDark else Color.Gray
        )
    }
}
