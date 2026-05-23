package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChatInboxItem
import com.example.viewmodel.AppScreen
import com.example.data.MessageEntity
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenDark
import com.example.ui.theme.BrandGreenLight
import com.example.ui.theme.OffWhite
import com.example.viewmodel.MarketplaceViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatsScreen(viewModel: MarketplaceViewModel, modifier: Modifier = Modifier) {
    val inboxChats by viewModel.getInboxChatsFlow().collectAsState(initial = emptyList())
    val selectedPartner by viewModel.selectedChatPartner.collectAsState()
    val activeAdId by viewModel.selectedChatAdId.collectAsState()

    var messageText by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    // Observe active messaging loop
    val activeMessages by if (selectedPartner != null) {
        viewModel.getMessagesForPartnerFlow(selectedPartner!!).collectAsState(initial = emptyList())
    } else {
        remember { mutableStateOf(emptyList<MessageEntity>()) }
    }

    // Determine layout form: Dual-Pane on tablets/landscape, single stateful pane on compact
    Row(
        modifier = modifier
            .fillMaxSize()
            .background(OffWhite)
    ) {
        // Inbox pane (Visible if no current conversation opened, OR if wide viewport is active)
        val showInboxList = selectedPartner == null
        val isWideViewport = false // Simulating dual-pane if needed or screen is wide

        if (showInboxList || isWideViewport) {
            Column(
                modifier = Modifier
                    .weight(if (isWideViewport) 0.4f else 1f)
                    .fillMaxHeight()
                    .background(Color.White)
            ) {
                // Chats Title
                TopAppBar(
                    title = { Text("محادثاتي الفورية 💬", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                )

                if (inboxChats.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(Icons.Default.Forum, contentDescription = null, modifier = Modifier.size(60.dp), tint = Color.LightGray)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("صندوق الرسائل فارغ", fontWeight = FontWeight.Bold, color = Color.Gray)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("عند إرسالك رسائل للبائعين ستظهر محادثاتك وسجلات التداول مجتمعة هنا.", color = Color.LightGray, fontSize = 12.sp)
                        }
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(inboxChats) { item ->
                            val isSelected = selectedPartner == item.chatPartner
                            InboxItemRow(item = item, isSelected = isSelected) {
                                viewModel.openChatRoom(item.chatPartner, 0, item.adTitle)
                            }
                            Divider(color = Color(0xFFF3F4F6), thickness = 1.dp)
                        }
                    }
                }
            }
        }

        // Active conversation screen overlay
        if (selectedPartner != null) {
            Column(
                modifier = Modifier
                    .weight(if (isWideViewport) 0.6f else 1f)
                    .fillMaxHeight()
                    .background(OffWhite)
            ) {
                // Chat Header Bar
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(BrandGreen, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(selectedPartner!!.take(1), color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(selectedPartner!!, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("نشط الآن • وسيط بلاس الموثوق", color = BrandGreen, fontSize = 10.sp)
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { viewModel.openChatRoom("", 0, ""); viewModel.navigateTo(AppScreen.CHATS) }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "الرجوع للرسائل")
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.addNotification("إجراء اتصال المشتري", "جاري الاتصال بـ $selectedPartner") }) {
                            Icon(Icons.Default.Phone, contentDescription = "اتصال هاتفي")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                )

                // Current Related Classified Advertisement Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BrandGreenLight.copy(alpha = 0.5f))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Storefront, contentDescription = null, tint = BrandGreenDark, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "بخصوص الإعلان: " + (inboxChats.find { it.chatPartner == selectedPartner }?.adTitle ?: "الصنف المحدد"),
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = BrandGreenDark,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Chat bubble log scroll
                val listState = rememberLazyListState()
                val coroutineScope = rememberCoroutineScope()

                // Automatic scroll to last message on load/insert
                LaunchedEffect(activeMessages.size) {
                    if (activeMessages.isNotEmpty()) {
                        listState.animateScrollToItem(activeMessages.size - 1)
                    }
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                ) {
                    items(activeMessages) { msg ->
                        ChatBubble(message = msg)
                    }
                }

                // Quick reply shortcuts row to quick responses
                QuickRepliesRow { text ->
                    viewModel.sendUserMessage(selectedPartner!!, activeAdId ?: 0, "السلعة المحددة", text)
                }

                // Message Text inputs
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    tonalElevation = 6.dp,
                    color = Color.White
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = messageText,
                            onValueChange = { messageText = it },
                            placeholder = { Text("اكتب رسالة فورية ومباشرة...", fontSize = 13.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("chat_text_input"),
                            shape = RoundedCornerShape(24.dp),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedIndicatorColor = BrandGreen,
                                unfocusedIndicatorColor = Color.LightGray
                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = {
                                if (messageText.trim().isNotEmpty()) {
                                    viewModel.sendUserMessage(selectedPartner!!, activeAdId ?: 0, "السلعة المحددة", messageText)
                                    messageText = ""
                                    focusManager.clearFocus()
                                }
                            })
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        FilledIconButton(
                            onClick = {
                                if (messageText.trim().isNotEmpty()) {
                                    viewModel.sendUserMessage(selectedPartner!!, activeAdId ?: 0, "السلعة المحددة", messageText)
                                    messageText = ""
                                    focusManager.clearFocus()
                                }
                            },
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = BrandGreen),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("chat_send_button"),
                            shape = CircleShape
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "إرسال", tint = Color.White)
                        }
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
fun InboxItemRow(item: ChatInboxItem, isSelected: Boolean, onClick: () -> Unit) {
    val formatter = SimpleDateFormat("hh:mm a", Locale.getDefault())
    val formattedTime = formatter.format(Date(item.maxTime))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .background(if (isSelected) BrandGreenLight.copy(alpha = 0.3f) else Color.White)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .background(BrandGreenLight, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(item.chatPartner.take(1), color = BrandGreenDark, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.chatPartner, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(formattedTime, fontSize = 10.sp, color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = "بخصوص: ${item.adTitle}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = BrandGreenDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = item.text,
                fontSize = 12.sp,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ChatBubble(message: MessageEntity) {
    val isMe = message.isFromMe
    val bubbleColor = if (isMe) BrandGreen else Color.White
    val textColor = if (isMe) Color.White else Color.Black
    val alignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart
    val bubbleShape = if (isMe) {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp)
    } else {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 16.dp)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        contentAlignment = alignment
    ) {
        Column(
            horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
        ) {
            Card(
                shape = bubbleShape,
                colors = CardDefaults.cardColors(containerColor = bubbleColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.widthIn(max = 280.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = message.text, fontSize = 13.sp, color = textColor)
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(message.timestamp)),
                fontSize = 9.sp,
                color = Color.LightGray,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

@Composable
fun QuickRepliesRow(onQuickSend: (String) -> Unit) {
    val replies = listOf(
        "هل السعر نهائي؟",
        "هل السلعة متوفرة؟",
        "أرغب بالمعاينة اليوم",
        "اتصل بي سريعاً"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        replies.forEach { text ->
            Box(
                modifier = Modifier
                    .background(Color.White, RoundedCornerShape(16.dp))
                    .clickable { onQuickSend(text) }
                    .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(text, fontSize = 11.sp, color = BrandGreenDark, fontWeight = FontWeight.Bold)
            }
        }
    }
}
