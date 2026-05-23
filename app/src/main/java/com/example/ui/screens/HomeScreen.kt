package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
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
import com.example.viewmodel.MarketplaceViewModel
import com.example.viewmodel.AppCurrency

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: MarketplaceViewModel, modifier: Modifier = Modifier) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()
    val minPrice by viewModel.minPrice.collectAsState()
    val maxPrice by viewModel.maxPrice.collectAsState()
    val filteredAds by viewModel.filteredAds.collectAsState()
    val featuredAds by viewModel.featuredAds.collectAsState()

    var showFilterDialog by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OffWhite)
    ) {
        // 1. Search Bar and Filter Triggers
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                placeholder = { Text("بحث عن سيارات، عقارات، هواتف...", fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث", tint = Color.Gray) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "مسح")
                        }
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("home_search_input"),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedIndicatorColor = BrandGreen,
                    unfocusedIndicatorColor = Color.LightGray
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })
            )

            Spacer(modifier = Modifier.width(10.dp))

            // Filter button that pops up robust customization dialog
            FilledIconButton(
                onClick = { showFilterDialog = true },
                modifier = Modifier
                    .size(52.dp)
                    .testTag("filter_dialog_trigger"),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = if (selectedCategory != "الكل" || selectedCity != "الكل" || minPrice != null || maxPrice != null) BrandGreen else Color.White,
                    contentColor = if (selectedCategory != "الكل" || selectedCity != "الكل" || minPrice != null || maxPrice != null) Color.White else Color.Black
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = "تعديل التصفية",
                    tint = if (selectedCategory != "الكل" || selectedCity != "الكل" || minPrice != null || maxPrice != null) Color.White else BrandGreen
                )
            }
        }

        // Active filters row display
        if (selectedCategory != "الكل" || selectedCity != "الكل" || minPrice != null || maxPrice != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp)
                    .background(BrandGreenLight, RoundedCornerShape(8.dp))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Info, contentDescription = "مصفى", tint = BrandGreenDark, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "تم تطبيق التصفية: " +
                            (if (selectedCategory != "الكل") "$selectedCategory • " else "") +
                            (if (selectedCity != "الكل") "$selectedCity • " else "") +
                            (if (minPrice != null || maxPrice != null) "السعر محدد" else ""),
                    color = BrandGreenDark,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "إعادة ضبط",
                    color = Color.Red,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { viewModel.resetFilters() }
                        .padding(horizontal = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        // Horizontal Category Quick Bar
        CategoriesQuickBar(selectedCategory = selectedCategory, onSelect = { viewModel.selectCategory(it) })

        // Scrollable content area
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            // Dynamic Promotional Banner slider (Scroll list)
            if (featuredAds.isNotEmpty() && searchQuery.isEmpty() && selectedCategory == "الكل") {
                FeaturedAdsBanner(featuredAds = featuredAds, viewModel = viewModel) { adId ->
                    viewModel.viewAdDetails(adId)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main advertisements listings header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (searchQuery.isNotEmpty()) "نتائج البحث (${filteredAds.size})" else "آخر الإعلانات المضافة",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = "فرز: حديثاً",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            if (filteredAds.isEmpty()) {
                // Friendly Empty State layout matching visual expectations
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Category,
                            contentDescription = "لا توجد نتائج",
                            tint = Color.LightGray,
                            modifier = Modifier.size(80.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "عذراً، لم نجد أي إعلانات تطابق بحثك",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "جرب تغيير كلمات البحث، تصفية المكاتب أو تصفير حدود الأسعار.",
                            color = Color.Gray,
                            fontSize = 13.sp,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.resetFilters() },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                        ) {
                            Text("تصفير التصفية", color = Color.White)
                        }
                    }
                }
            } else {
                // Custom beautiful dynamic listing grid representation
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredAds, key = { it.id }) { ad ->
                        AdCard(ad = ad, viewModel = viewModel) {
                            viewModel.viewAdDetails(ad.id)
                        }
                    }
                }
            }
        }
    }

    // 6. Advanced Custom Filters Dialog Screen overlay
    if (showFilterDialog) {
        FilterConfigDialog(
            viewModel = viewModel,
            currentCategory = selectedCategory,
            currentCity = selectedCity,
            currentMin = minPrice,
            currentMax = maxPrice,
            onDismiss = { showFilterDialog = false },
            onApply = { cat, city, min, max ->
                viewModel.selectCategory(cat)
                viewModel.selectCity(city)
                viewModel.setPriceRange(min, max)
                showFilterDialog = false
            }
        )
    }
}

// ----------------------------------------------------------------
// Sub-Composables
// ----------------------------------------------------------------

@Composable
fun CategoriesQuickBar(selectedCategory: String, onSelect: (String) -> Unit) {
    val categories = listOf(
        "الكل" to Icons.Default.GridOn,
        "عقارات" to Icons.Default.Home,
        "سيارات" to Icons.Default.DirectionsCar,
        "إلكترونيات" to Icons.Default.PhoneAndroid,
        "وظائف" to Icons.Default.Work,
        "خدمات" to Icons.Default.Build,
        "أخرى" to Icons.Default.MoreHoriz
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        categories.forEach { (name, icon) ->
            val isSelected = selectedCategory == name
            val containerColor = if (isSelected) BrandGreen else Color.White
            val contentColor = if (isSelected) Color.White else Color.DarkGray

            Card(
                onClick = { onSelect(name) },
                colors = CardDefaults.cardColors(containerColor = containerColor),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp),
                modifier = Modifier.padding(1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(icon, contentDescription = name, modifier = Modifier.size(18.dp), tint = contentColor)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = contentColor)
                }
            }
        }
    }
}

@Composable
fun FeaturedAdsBanner(featuredAds: List<AdEntity>, viewModel: MarketplaceViewModel, onAdClick: (Int) -> Unit) {
    var currentIndex by remember { mutableStateOf(0) }

    // Auto loop effect every 5s
    LaunchedEffect(featuredAds) {
        while (true) {
            delay(5000)
            currentIndex = (currentIndex + 1) % featuredAds.size
        }
    }

    val activeAd = featuredAds.getOrNull(currentIndex) ?: return

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onAdClick(activeAd.id) },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = activeAd.imageUrl,
                contentDescription = activeAd.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Dark premium gradient for readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.82f))
                        )
                    )
            )

            // Text info on top of featured banner
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFF59E0B), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("إعلان مميز 🔥", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = activeAd.title,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = viewModel.formatPrice(activeAd.price),
                        color = Color(0xFFD1FAE5),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(Icons.Default.Place, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(11.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(text = activeAd.city, color = Color.LightGray, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun AdCard(ad: AdEntity, viewModel: MarketplaceViewModel, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("ad_card_${ad.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(115.dp)
            ) {
                AsyncImage(
                    model = ad.imageUrl,
                    contentDescription = ad.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // High contrast pricing overlay
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .background(BrandGreen, RoundedCornerShape(6.dp))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = viewModel.formatPrice(ad.price),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Featured highlight or localized tags
                if (ad.isFeatured) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .background(Color(0xFFF59E0B), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("مميز", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                Text(
                    text = ad.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Category badge
                    Box(
                        modifier = Modifier
                            .background(BrandGreenLight, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(text = ad.category, color = BrandGreenDark, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    // Location tag
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Place, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(text = ad.city, color = Color.Gray, fontSize = 11.sp)
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Extra metrics
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ad.sellerName, 
                        color = Color.DarkGray, 
                        fontSize = 10.sp, 
                        maxLines = 1, 
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Visibility, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(11.dp))
                        Spacer(modifier = Modifier.width(1.dp))
                        Text(text = "${ad.viewsCount}", color = Color.LightGray, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterConfigDialog(
    viewModel: MarketplaceViewModel,
    currentCategory: String,
    currentCity: String,
    currentMin: Double?,
    currentMax: Double?,
    onDismiss: () -> Unit,
    onApply: (cat: String, city: String, min: Double?, max: Double?) -> Unit
) {
    var selectedCat by remember { mutableStateOf(currentCategory) }
    var selectedCity by remember { mutableStateOf(currentCity) }
    var minPriceStr by remember { mutableStateOf(currentMin?.toString() ?: "") }
    var maxPriceStr by remember { mutableStateOf(currentMax?.toString() ?: "") }

    val categories = listOf("الكل", "عقارات", "سيارات", "إلكترونيات", "وظائف", "خدمات", "أخرى")
    val cities = listOf("الكل", "دمشق", "حلب", "حمص", "اللاذقية", "طرطوس")

    val activeCurrency by viewModel.selectedCurrency.collectAsState()
    val currencyLabelText = if (activeCurrency == AppCurrency.USD) "دولار أمريكي" else "ليرة سورية"

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "خيارات البحث والتصفية المتقدمة",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Category Selection
                Text("التصنيف الرئيسي", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { name ->
                        FilterChip(
                            selected = selectedCat == name,
                            onClick = { selectedCat = name },
                            label = { Text(name, fontSize = 12.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // City Selection
                Text("المدينة والمنطقة", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    cities.forEach { name ->
                        FilterChip(
                            selected = selectedCity == name,
                            onClick = { selectedCity = name },
                            label = { Text(name, fontSize = 12.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Price limit fields
                Text("نطاق السعر المطلوب ($currencyLabelText)", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = minPriceStr,
                        onValueChange = { minPriceStr = it },
                        placeholder = { Text("الحد الأدنى", fontSize = 12.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )

                    OutlinedTextField(
                        value = maxPriceStr,
                        onValueChange = { maxPriceStr = it },
                        placeholder = { Text("الحد الأقصى", fontSize = 12.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Action buttons inside the modal dialog
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val minVal = minPriceStr.toDoubleOrNull()
                            val maxVal = maxPriceStr.toDoubleOrNull()
                            onApply(selectedCat, selectedCity, minVal, maxVal)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("تطبيق المصفاة", color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("إلغاء وتراجع", color = Color.Gray)
                    }
                }
            }
        }
    }
}
