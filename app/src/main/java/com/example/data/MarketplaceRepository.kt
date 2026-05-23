package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class MarketplaceRepository(private val dao: MarketplaceDao) {

    val allAds: Flow<List<AdEntity>> = dao.getAllAds()
    val activeAds: Flow<List<AdEntity>> = dao.getActiveAds()
    val featuredAds: Flow<List<AdEntity>> = dao.getFeaturedAds()
    val allOrders: Flow<List<OrderEntity>> = dao.getAllOrders()

    suspend fun getAdById(id: Int): AdEntity? = dao.getAdById(id)

    suspend fun insertAd(ad: AdEntity): Long = dao.insertAd(ad)

    suspend fun updateAd(ad: AdEntity) = dao.updateAd(ad)

    suspend fun deleteAd(ad: AdEntity) = dao.deleteAd(ad)

    suspend fun incrementViews(id: Int) = dao.incrementViews(id)

    // Chat / Messaging
    fun getMessagesForPartner(partner: String): Flow<List<MessageEntity>> = dao.getMessagesForPartner(partner)

    fun getInboxChats(): Flow<List<ChatInboxItem>> = dao.getInactiveChatsList()

    suspend fun sendMessage(chatPartner: String, adId: Int, adTitle: String, senderName: String, text: String, isFromMe: Boolean) {
        val msg = MessageEntity(
            chatPartner = chatPartner,
            adId = adId,
            adTitle = adTitle,
            senderName = senderName,
            text = text,
            isFromMe = isFromMe
        )
        dao.insertMessage(msg)
    }

    // Orders / Checkout
    suspend fun createOrder(order: OrderEntity): Long = dao.insertOrder(order)

    // Initialize mock database items if it's completely empty
    suspend fun seedMockDataIfEmpty() {
        val currentAds = activeAds.first()
        if (currentAds.isEmpty()) {
            val sampleAds = listOf(
                AdEntity(
                    title = "مرسيدس بنز C200 كاملة المواصفات | موديل 2024",
                    description = "سيارة مرسيدس بنز C200 الفئة الرياضية AMG حمراء اللون، ممشى قليل جداً 5,000 كم فقط. مواصفات خليجية، صيانة دورية في الوكالة، حماية تفصيلية كاملة بحالة المصنع. سقف بانوراما، كاميرا 360 درجة، أنظمة الأمان المتطورة ورادار تصادم.",
                    price = 245000.0,
                    category = "سيارات",
                    city = "الرياض",
                    imageUrl = "https://images.unsplash.com/photo-1618843479313-40f8afb4b4d8?w=800&auto=format&fit=crop",
                    sellerName = "المهندس أحمد الشهري",
                    sellerPhone = "+966501234567",
                    isFeatured = true,
                    status = "ACTIVE",
                    viewsCount = 142
                ),
                AdEntity(
                    title = "فيلا فاخرة مودرن للبيع في حي الياسمين الراقٍ",
                    description = "فيلا تصميم شخصي مودرن فاخرة بمساحة 450 متر مربع. واجهة شرقية شارع 20م. تحتوي على مسبح خارجي، شلال، حديقة مهيأة، تكييف مركزي بالكامل، 5 أجنحة نوم رئيسية، ومجلس رجال واسع وصالة عائلية مستقلة. الضمانات شاملة على السباكة والكهرباء والهيكل الإنشائي لمدة 25 سنة.",
                    price = 3750000.0,
                    category = "عقارات",
                    city = "الرياض",
                    imageUrl = "https://images.unsplash.com/photo-1613977257363-707ba9348227?w=800&auto=format&fit=crop",
                    sellerName = "شركة النخبة العقارية",
                    sellerPhone = "+966555987654",
                    isFeatured = true,
                    status = "ACTIVE",
                    viewsCount = 289
                ),
                AdEntity(
                    title = "آيفون 15 برو ماكس تيتانيوم طبيعي - 512 جيجا",
                    description = "آيفون 15 برو ماكس باللون التيتانيوم الطبيعي الجذاب، مساحة التخزين 512 جيجابايت. نسبة صحة البطارية 99٪، استخدام خفيف جداً، مع الكرتون وجميع الملحقات الأصلية غير المستخدمة. حماية للوجه وخلفية نانو سيراميك مجانية مع الجهاز. خالي تماماً من الخدوش.",
                    price = 4590.0,
                    category = "إلكترونيات",
                    city = "جدة",
                    imageUrl = "https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=800&auto=format&fit=crop",
                    sellerName = "أبو سعود للإلكترونيات",
                    sellerPhone = "+966547112233",
                    isFeatured = false,
                    status = "ACTIVE",
                    viewsCount = 98
                ),
                AdEntity(
                    title = "شقة استوديو أنيقة مؤثثة بالكامل للإيجار السنوي",
                    description = "شقة استوديو نظام ذكي بتشطيبات راقية جداً في مجمع واجهة الرياض. صالة واسعة مدمجة بسرير ذكي، مطبخ متكامل بجميع الأجهزة الكهربائية الجديدة، دورة مياه فخمة، وإطلالة مميزة على الممشى. موقف سيارة وتأمين دخول بالبصمة.",
                    price = 45000.0,
                    category = "عقارات",
                    city = "الدمام",
                    imageUrl = "https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?w=800&auto=format&fit=crop",
                    sellerName = "عقارات الوطن",
                    sellerPhone = "+966533889944",
                    isFeatured = false,
                    status = "ACTIVE",
                    viewsCount = 76
                ),
                AdEntity(
                    title = "جهاز لابتوب ماك بوك برو غراي M3 Max - 36GB Ram",
                    description = "جهاز MacBook Pro مقاس 16 إنش مع معالج M3 Max القوي جداً للمصممين والمبرمجين والمحترفين. ذاكرة وصول عشوائي (Ram) بحجم 36 جيجابايت وسعة تخزين SSD بحجم 1 تيرابايت. استخدام 3 أشهر للتجريب فقط، ضمان حاسبات العرب ساري المفعول لمدة سنتين. بحالة الجديد كلياً.",
                    price = 11200.0,
                    category = "إلكترونيات",
                    city = "الدمام",
                    imageUrl = "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=800&auto=format&fit=crop",
                    sellerName = "عالم الحاسوب",
                    sellerPhone = "+966567008899",
                    isFeatured = true,
                    status = "ACTIVE",
                    viewsCount = 115
                ),
                AdEntity(
                    title = "طقم كنب تركي ملكي فاخر - 9 أشخاص",
                    description = "طقم كنب صناعة تركية فاخرة يتسع لعدد 9 أشخاص بلون أوف وايت ومطرز بخيوط ذهبية كلاسيكية راقية مع وسائد فخمة محشوة بريش النعام الطبيعي. يشمل الطاولة الرئيسية الدائرية الفاخرة و2 طاولات جانبية صغيرة. ممتاز جداً وبحالة الجديد تماماً.",
                    price = 7200.0,
                    category = "أثاث وديكور",
                    city = "الرياض",
                    imageUrl = "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=800&auto=format&fit=crop",
                    sellerName = "مفروشات النخبة",
                    sellerPhone = "+966504433221",
                    isFeatured = false,
                    status = "ACTIVE",
                    viewsCount = 54
                ),
                AdEntity(
                    title = "ساعة رولكس صبمارينر إطار أخضر (إصدار خاص)",
                    description = "ساعة رولكس صبمارينر Rolex Submarine ديت إصدار خاص بإطار سيراميك أخضر رائع وميناء أسود. علبة ستيل شديدة التحمل. الساعة كاملة بمشتملاتها الفاخرة والضمان الدولي وبحالة ممتازة وخالية تماماً من الحكات أو آثار الاستعمال السابقة.",
                    price = 68000.0,
                    category = "أزياء وملابس",
                    city = "جدة",
                    imageUrl = "https://images.unsplash.com/photo-1547996160-81dfa63595aa?w=800&auto=format&fit=crop",
                    sellerName = "عبدالرحمن الماجد",
                    sellerPhone = "+966551239988",
                    isFeatured = true,
                    status = "ACTIVE",
                    viewsCount = 205
                ),
                AdEntity(
                    title = "دراجة نارية رياضية ياماها R6 موديل 2022",
                    description = "دراجة نارية رياضية فئة ياماها R6 بلون أسود لؤلؤي مميز جداً. المسافة المقطوعة 3,500 كم فقط. تم عمل صيانة دورية شاملة وتغيير الزيوت والفلاتر، إطارات رياضية محسنة، أصوات رياضية معتمدة. لم تتعرض لأي حوادث أو سقوط والكتلوجات متوفرة.",
                    price = 42000.0,
                    category = "سيارات",
                    city = "جدة",
                    imageUrl = "https://images.unsplash.com/photo-1568772585407-9361f9bf3a87?w=800&auto=format&fit=crop",
                    sellerName = "ساري للدراجات",
                    sellerPhone = "+966599110022",
                    isFeatured = false,
                    status = "ACTIVE",
                    viewsCount = 180
                )
            )

            for (ad in sampleAds) {
                dao.insertAd(ad)
            }

            // Seed initial welcome messages
            dao.insertMessage(MessageEntity(
                chatPartner = "المهندس أحمد الشهري",
                adId = 1,
                adTitle = "مرسيدس بنز C200 كاملة المواصفات | موديل 2024",
                senderName = "المهندس أحمد الشهري",
                text = "مرحباً بك! هل مهتم بالسيارة مرسيدس بنز؟ السيارة متوفرة للمعاينة في شمال الرياض.",
                isFromMe = false
            ))

            dao.insertMessage(MessageEntity(
                chatPartner = "المهندس أحمد الشهري",
                adId = 1,
                adTitle = "مرسيدس بنز C200 كاملة المواصفات | موديل 2024",
                senderName = "أنت",
                text = "أهلاً بك مهندس أحمد. نعم مهتم جداً، كم آخر حد للصيانة؟ وهل الفحص جاهز؟",
                isFromMe = true
            ))

            dao.insertMessage(MessageEntity(
                chatPartner = "المهندس أحمد الشهري",
                adId = 1,
                adTitle = "مرسيدس بنز C200 كاملة المواصفات | موديل 2024",
                senderName = "المهندس أحمد الشهري",
                text = "نعم الفحص الدوري ساري وتم عمله الأسبوع الماضي بمركز معتمد والتقرير خالي من الملاحظات. والحد قريب للصادق.",
                isFromMe = false
            ))
        }
    }
}
