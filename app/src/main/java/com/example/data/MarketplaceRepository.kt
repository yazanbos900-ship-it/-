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

    // User Operations
    val allUsers: Flow<List<UserEntity>> = dao.getAllUsers()
    suspend fun getUserByUsername(username: String): UserEntity? = dao.getUserByUsername(username)
    suspend fun insertUser(user: UserEntity): Long = dao.insertUser(user)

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
                    description = "سيارة مرسيدس بنز C200 الفئة الرياضية AMG حمراء اللون، ممشى قليل جداً 5,000 كم فقط. مواصفات رائعة، صيانة دورية شاملة، حماية تفصيلية كاملة بحالة المصنع. سقف بانوراما، كاميرا 360 درجة، أنظمة الأمان المتطورة ورادار تصادم.",
                    price = 45000.0,
                    category = "سيارات",
                    city = "دمشق",
                    imageUrl = "https://images.unsplash.com/photo-1618843479313-40f8afb4b4d8?w=800&auto=format&fit=crop",
                    sellerName = "المهندس أحمد الحمصي",
                    sellerPhone = "+963933123456",
                    isFeatured = true,
                    status = "ACTIVE",
                    viewsCount = 142
                ),
                AdEntity(
                    title = "فيلا فاخرة مودرن للبيع في حي أبو رمانة الراقي",
                    description = "فيلا تصميم شخصي مودرن فاخرة بمساحة 450 متر مربع. واجهة مميزة، تحتوي على مسبح خارجي، شلال، حديقة مهيأة، تكييف مركزي بالكامل، 5 أجنحة نوم رئيسية، ومجلس رجال واسع وصالة عائلية مستقلة. الضمانات شاملة على السباكة والكهرباء والهيكل الإنشائي.",
                    price = 850000.0,
                    category = "عقارات",
                    city = "دمشق",
                    imageUrl = "https://images.unsplash.com/photo-1613977257363-707ba9348227?w=800&auto=format&fit=crop",
                    sellerName = "شركة النخبة العقارية",
                    sellerPhone = "+963955987654",
                    isFeatured = true,
                    status = "ACTIVE",
                    viewsCount = 289
                ),
                AdEntity(
                    title = "آيفون 15 برو ماكس تيتانيوم طبيعي - 512 جيجا",
                    description = "آيفون 15 برو ماكس باللون التيتانيوم الطبيعي الجذاب، مساحة التخزين 512 جيجابايت. نسبة صحة البطارية 99٪، استخدام خفيف جداً، مع الكرتون وجميع الملحقات الأصلية غير المستخدمة. حماية للوجه وخلفية نانو سيراميك مجانية مع الجهاز. خالي تماماً من الخدوش.",
                    price = 1100.0,
                    category = "إلكترونيات",
                    city = "حلب",
                    imageUrl = "https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=800&auto=format&fit=crop",
                    sellerName = "أبو علي للإلكترونيات",
                    sellerPhone = "+963947112233",
                    isFeatured = false,
                    status = "ACTIVE",
                    viewsCount = 98
                ),
                AdEntity(
                    title = "شقة استوديو أنيقة مؤثثة بالكامل للإيجار السنوي",
                    description = "شقة استوديو نظام ذكي بتشطيبات راقية جداً في مشروع دمر السكني بدمشق. صالة واسعة مدمجة بسرير ذكي، مطبخ متكامل بجميع الأجهزة الكهربائية الجديدة، دورة مياه فخمة، وإطلالة مميزة على الممشى. موقف سيارة وتأمين دخول بالبصمة.",
                    price = 12000.0,
                    category = "عقارات",
                    city = "دمشق",
                    imageUrl = "https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?w=800&auto=format&fit=crop",
                    sellerName = "عقارات الميدان",
                    sellerPhone = "+963933889944",
                    isFeatured = false,
                    status = "ACTIVE",
                    viewsCount = 76
                ),
                AdEntity(
                    title = "جهاز لابتوب ماك بوك برو غراي M3 Max - 36GB Ram",
                    description = "جهاز MacBook Pro مقاس 16 إنش مع معالج M3 Max القوي جداً للمصممين والمبرمجين والمحترفين. ذاكرة وصول عشوائي (Ram) بحجم 36 جيجابايت وسعة تخزين SSD بحجم 1 تيرابايت. استخدام خفيف، كفالة سارية المفعول من الوكيل المعتمد بدمشق. بحالة الجديد كلياً.",
                    price = 3200.0,
                    category = "إلكترونيات",
                    city = "حمص",
                    imageUrl = "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=800&auto=format&fit=crop",
                    sellerName = "عالم الحاسوب",
                    sellerPhone = "+963967008899",
                    isFeatured = true,
                    status = "ACTIVE",
                    viewsCount = 115
                ),
                AdEntity(
                    title = "طقم كنب تركي ملكي فاخر - 9 أشخاص",
                    description = "طقم كنب صناعة تركية فاخرة يتسع لعدد 9 أشخاص بلون أوف وايت ومطرز بخيوط ذهبية كلاسيكية راقية مع وسائد فخمة محشوة بريش النعام الطبيعي. يشمل الطاولة الرئيسية الدائرية الفاخرة و2 طاولات جانبية صغيرة. ممتاز جداً وبحالة الجديد تماماً.",
                    price = 1500.0,
                    category = "أثاث وديكور",
                    city = "طرطوس",
                    imageUrl = "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=800&auto=format&fit=crop",
                    sellerName = "مفروشات النخبة",
                    sellerPhone = "+963904433221",
                    isFeatured = false,
                    status = "ACTIVE",
                    viewsCount = 54
                ),
                AdEntity(
                    title = "ساعة رولكس صبمارينر إطار أخضر (إصدار خاص)",
                    description = "ساعة رولكس صبمارينر Rolex Submarine ديت إصدار خاص بإطار سيراميك أخضر رائع وميناء أسود. علبة ستيل شديدة التحمل. الساعة كاملة بمشتملاتها الفاخرة والضمان الدولي وبحالة ممتازة وخالية تماماً من الحكات أو آثار الاستعمال السابقة.",
                    price = 34000.0,
                    category = "أزياء وملابس",
                    city = "اللاذقية",
                    imageUrl = "https://images.unsplash.com/photo-1547996160-81dfa63595aa?w=800&auto=format&fit=crop",
                    sellerName = "عبدالرحمن الشامي",
                    sellerPhone = "+963955123998",
                    isFeatured = true,
                    status = "ACTIVE",
                    viewsCount = 205
                ),
                AdEntity(
                    title = "دراجة نارية رياضية ياماها R6 موديل 2022",
                    description = "دراجة نارية رياضية فئة ياماها R6 بلون أسود لؤلؤي مميز جداً. المسافة المقطوعة 3,500 كم فقط. تم عمل صيانة دورية شاملة وتغيير الزيوت والفلاتر، إطارات رياضية محسنة، أصوات رياضية معتمدة. لم تتعرض لأي حوادث وهي بحالة ممتازة.",
                    price = 12000.0,
                    category = "سيارات",
                    city = "اللاذقية",
                    imageUrl = "https://images.unsplash.com/photo-1568772585407-9361f9bf3a87?w=800&auto=format&fit=crop",
                    sellerName = "ساري للدراجات",
                    sellerPhone = "+963999110022",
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
                chatPartner = "المهندس أحمد الحمصي",
                adId = 1,
                adTitle = "مرسيدس بنز C200 كاملة المواصفات | موديل 2024",
                senderName = "المهندس أحمد الحمصي",
                text = "مرحباً بك! هل مهتم بالسيارة مرسيدس بنز؟ السيارة متوفرة للمعاينة في وسط دمشق.",
                isFromMe = false
            ))

            dao.insertMessage(MessageEntity(
                chatPartner = "المهندس أحمد الحمصي",
                adId = 1,
                adTitle = "مرسيدس بنز C200 كاملة المواصفات | موديل 2024",
                senderName = "أنت",
                text = "أهلاً بك مهندس أحمد. نعم مهتم جداً، كم آخر حد للصيانة؟ وهل الفحص جاهز؟",
                isFromMe = true
            ))

            dao.insertMessage(MessageEntity(
                chatPartner = "المهندس أحمد الحمصي",
                adId = 1,
                adTitle = "مرسيدس بنز C200 كاملة المواصفات | موديل 2024",
                senderName = "المهندس أحمد الحمصي",
                text = "نعم الفحص الدوري ساري وتم عمله الأسبوع الماضي بمركز معتمد والتقرير خالي من الملاحظات. والحد قريب للصادق.",
                isFromMe = false
            ))
        }
    }
}
