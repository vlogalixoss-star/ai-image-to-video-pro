package com.example.localization

import com.example.domain.model.AppLanguage
import com.example.domain.model.CameraMovement
import com.example.domain.model.VideoProviderType
import com.example.domain.model.VideoStyle

data class AppStrings(
    val appTitle: String,
    val splashTagline: String,
    val navHome: String,
    val navStudio: String,
    val navHistory: String,
    val navCredits: String,
    val navSettings: String,
    val heroTitle: String,
    val heroSubtitle: String,
    val createNewVideo: String,
    val resumeDraft: String,
    val creditsLabel: String,
    val recentVideos: String,
    val viewAll: String,
    val noVideosYet: String,
    val noVideosTip: String,
    val stepImageTitle: String,
    val stepImageSubtitle: String,
    val pickFromGallery: String,
    val replaceImage: String,
    val clearImage: String,
    val continueToScenario: String,
    val noImageSelected: String,
    val imageReady: String,
    val stepScenarioTitle: String,
    val scenarioHint: String,
    val scenarioExampleLabel: String,
    val scenarioExampleText: String,
    val aiEnhanceBtn: String,
    val aiAutoGenerateBtn: String,
    val clearTextBtn: String,
    val saveScriptBtn: String,
    val savedScriptsBtn: String,
    val directingCuesTitle: String,
    val motionCueLabel: String,
    val cameraCueLabel: String,
    val lightingCueLabel: String,
    val backgroundCueLabel: String,
    val negativePromptLabel: String,
    val negativePromptHint: String,
    val continueToSettings: String,
    val scriptSavedMsg: String,
    val enterScriptTitle: String,
    val stepVideoSettingsTitle: String,
    val activeProviderLabel: String,
    val durationTitle: String,
    val secondsShort: String,
    val defaultBadge: String,
    val unsupportedBadge: String,
    val scenesStitchBadge: (Int) -> String,
    val aspectRatioTitle: String,
    val ratioVerticalSub: String,
    val ratioLandscapeSub: String,
    val ratioSquareSub: String,
    val qualityTitle: String,
    val styleTitle: String,
    val cameraMovementTitle: String,
    val estimatedCostLabel: String,
    val creditsUnit: String,
    val generateVideoBtn: String,
    val insufficientCreditsError: String,
    val stepGeneratingTitle: String,
    val cancelGenerationBtn: String,
    val generationCancelledTitle: String,
    val generationFailedTitle: String,
    val retryBtn: String,
    val openSettingsBtn: String,
    val backendNotConfiguredMsg: String,
    val noInternetMsg: String,
    val creditsProtectedNote: String,
    val jobIdLabel: String,
    val statusPlanningScenes: String,
    val statusMergingScenes: String,
    val statusCompleted: String,
    val statusQueued: String,
    val statusGeneratingScene: (Int, Int) -> String,
    val stepPreviewTitle: String,
    val saveToGalleryBtn: String,
    val shareVideoBtn: String,
    val regenerateBtn: String,
    val deleteVideoBtn: String,
    val savedToGalleryMsg: String,
    val confirmDeleteTitle: String,
    val confirmDeleteMsg: String,
    val confirmBtn: String,
    val cancelBtn: String,
    val fileSizeLabel: String,
    val stepHistoryTitle: String,
    val tabVideos: String,
    val tabSavedScripts: String,
    val loadScriptBtn: String,
    val noSavedScriptsTip: String,
    val previewBtn: String,
    val stepSettingsTitle: String,
    val languageSectionTitle: String,
    val providerSectionTitle: String,
    val backendUrlTitle: String,
    val backendUrlHint: String,
    val backendSecurityNote: String,
    val saveEndpointBtn: String,
    val testConnectionBtn: String,
    val connectionSuccessPrefix: String,
    val defaultsSectionTitle: String,
    val stepCreditsTitle: String,
    val currentBalanceLabel: String,
    val plansSectionTitle: String,
    val billingNoticeTitle: String,
    val billingNoticeBody: String,
    val ledgerSectionTitle: String,
    val noTransactionsYet: String,
    val planStarterName: String,
    val planProName: String,
    val planUltraName: String,
    val selectPlanBtn: String,
    val backLabel: String,
    val styleName: (VideoStyle) -> String,
    val cameraName: (CameraMovement) -> String,
    val providerName: (VideoProviderType) -> String,
    val providerDesc: (VideoProviderType) -> String
)

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.AR -> ArabicStrings
    AppLanguage.FR -> FrenchStrings
    AppLanguage.EN -> EnglishStrings
}

private val ArabicStrings = AppStrings(
    appTitle = "AI Image to Video Pro",
    splashTagline = "استوديو تحويل الصور إلى فيديوهات سينمائية بالذكاء الاصطناعي",
    navHome = "الرئيسية",
    navStudio = "الاستوديو",
    navHistory = "السجل",
    navCredits = "الرصيد",
    navSettings = "الإعدادات",
    heroTitle = "حوّل صورك الثابتة إلى مشاهد سينمائية",
    heroSubtitle = "اكتب السيناريو أسفل الصورة، واضبط الحركة والكاميرا والمدة من 15 إلى 90 ثانية.",
    createNewVideo = "إنشاء فيديو جديد",
    resumeDraft = "متابعة المشروع الحالي",
    creditsLabel = "رصيدك",
    recentVideos = "أحدث الفيديوهات",
    viewAll = "عرض الكل",
    noVideosYet = "لا توجد فيديوهات منشأة بعد",
    noVideosTip = "اختر صورة من المعرض واكتب سيناريو مذهلاً لبدء أول فيديو احترافي.",
    stepImageTitle = "1. اختيار الصورة",
    stepImageSubtitle = "اختر صورة واضحة من معرض هاتفك ليتم تحويلها إلى فيديو متحرك",
    pickFromGallery = "اختيار صورة من المعرض",
    replaceImage = "تغيير الصورة",
    clearImage = "إزالة الصورة",
    continueToScenario = "التالي: كتابة السيناريو",
    noImageSelected = "لم يتم اختيار صورة بعد",
    imageReady = "الصورة جاهزة ومحفوظة تلقائياً",
    stepScenarioTitle = "2. كتابة السيناريو",
    scenarioHint = "اكتب تفاصيل حركة الشخص والأشياء والكاميرا والإضاءة...",
    scenarioExampleLabel = "مثال تطبيقي:",
    scenarioExampleText = "اجعل الشخص يفتح باب السيارة ويدخل إليها، ثم يبدأ تشغيل السيارة والتحرك ببطء، مع حركة كاميرا سينمائية واقعية وإضاءة طبيعية.",
    aiEnhanceBtn = "تحسين بالذكاء الاصطناعي",
    aiAutoGenerateBtn = "إنشاء تلقائي من الصورة",
    clearTextBtn = "مسح النص",
    saveScriptBtn = "حفظ السيناريو",
    savedScriptsBtn = "السيناريوهات المحفوظة",
    directingCuesTitle = "توجيهات الإخراج الإضافية",
    motionCueLabel = "حركة الأشخاص والأشياء",
    cameraCueLabel = "توجيه الكاميرا",
    lightingCueLabel = "الإضاءة والأجواء",
    backgroundCueLabel = "تفاعل الخلفية",
    negativePromptLabel = "Negative Prompt (أشياء غير مرغوبة)",
    negativePromptHint = "مثال: تشويش، أيدٍ مشوهة، اهتزاز مفرط، نصوص عشوائية",
    continueToSettings = "التالي: إعدادات الفيديو",
    scriptSavedMsg = "تم حفظ السيناريو في مكتبتك",
    enterScriptTitle = "اسم السيناريو",
    stepVideoSettingsTitle = "3. إعدادات الفيديو",
    activeProviderLabel = "مزوّد التوليد النشط",
    durationTitle = "مدة الفيديو",
    secondsShort = "ث",
    defaultBadge = "افتراضي",
    unsupportedBadge = "غير مدعوم",
    scenesStitchBadge = { count -> "تقسيم ذكي إلى $count مشاهد + دمج" },
    aspectRatioTitle = "نسبة العرض",
    ratioVerticalSub = "Reels / TikTok",
    ratioLandscapeSub = "YouTube",
    ratioSquareSub = "مربع",
    qualityTitle = "الجودة",
    styleTitle = "أسلوب الفيديو",
    cameraMovementTitle = "حركة الكاميرا",
    estimatedCostLabel = "التكلفة المتوقعة (تُخصم عند النجاح فقط)",
    creditsUnit = "نقطة",
    generateVideoBtn = "بدء توليد الفيديو",
    insufficientCreditsError = "رصيد النقاط غير كافٍ لهذه المدة والجودة.",
    stepGeneratingTitle = "جاري توليد الفيديو",
    cancelGenerationBtn = "إلغاء التوليد",
    generationCancelledTitle = "تم إلغاء عملية التوليد",
    generationFailedTitle = "تعذّر إكمال التوليد",
    retryBtn = "إعادة المحاولة",
    openSettingsBtn = "فتح الإعدادات",
    backendNotConfiguredMsg = "لم يتم ضبط رابط الخادم الآمن (HTTPS Backend URL). يُرجى إدخال رابط الخادم في الإعدادات لإرسال الطلبات وحماية مفاتيح API.",
    noInternetMsg = "انقطع الاتصال بالإنترنت. تحقق من الشبكة وحاول مجدداً.",
    creditsProtectedNote = "لم يتم خصم أي نقاط لأن العملية لم تكتمل بنجاح.",
    jobIdLabel = "معرف المهمة:",
    statusPlanningScenes = "تخطيط المشاهد المتصلة بالذكاء الاصطناعي...",
    statusMergingScenes = "دمج المشاهد في فيديو واحد متناسق...",
    statusCompleted = "اكتمل الفيديو بنجاح!",
    statusQueued = "في قائمة الانتظار...",
    statusGeneratingScene = { i, total -> "توليد المشهد $i من $total عبر الخادم..." },
    stepPreviewTitle = "معاينة الفيديو",
    saveToGalleryBtn = "حفظ في المعرض",
    shareVideoBtn = "مشاركة",
    regenerateBtn = "إعادة توليد",
    deleteVideoBtn = "حذف",
    savedToGalleryMsg = "تم حفظ الفيديو في معرض الهاتف بنجاح",
    confirmDeleteTitle = "تأكيد الحذف",
    confirmDeleteMsg = "هل تريد حذف هذا الفيديو نهائياً من السجل والجهاز؟",
    confirmBtn = "تأكيد",
    cancelBtn = "إلغاء",
    fileSizeLabel = "الحجم",
    stepHistoryTitle = "سجل الفيديوهات والسيناريوهات",
    tabVideos = "الفيديوهات",
    tabSavedScripts = "السيناريوهات المحفوظة",
    loadScriptBtn = "استخدام في الاستوديو",
    noSavedScriptsTip = "احفظ سيناريوهاتك المفضلة من صفحة كتابة السيناريو لتصل إليها بسرعة.",
    previewBtn = "معاينة",
    stepSettingsTitle = "الإعدادات والمزوّد",
    languageSectionTitle = "لغة التطبيق",
    providerSectionTitle = "مزوّد توليد الفيديو (بنية مرنة)",
    backendUrlTitle = "رابط الخادم الآمن (Backend Proxy HTTPS)",
    backendUrlHint = "https://your-secure-video-gateway.example.com",
    backendSecurityNote = "لا يتم تخزين أي مفاتيح API سرية داخل التطبيق أو APK؛ تتم المصادقة والربط مع مزوّد الفيديو عبر خادمك الآمن فقط.",
    saveEndpointBtn = "حفظ الرابط",
    testConnectionBtn = "فحص الاتصال",
    connectionSuccessPrefix = "الخادم متصل:",
    defaultsSectionTitle = "الإعدادات الافتراضية",
    stepCreditsTitle = "الاشتراك والرصيد",
    currentBalanceLabel = "الرصيد المتاح",
    plansSectionTitle = "باقات النقاط الاختيارية",
    billingNoticeTitle = "تنبيه نظام الدفع",
    billingNoticeBody = "لا يتم تنفيذ عمليات دفع حقيقية قبل ربط نظام الدفع المعتمد (Google Play Billing). يتم خصم النقاط تلقائياً عند نجاح التوليد فقط مع حماية كاملة من الخصم المكرر.",
    ledgerSectionTitle = "سجل العمليات والرصيد",
    noTransactionsYet = "لا توجد عمليات مسجلة بعد.",
    planStarterName = "باقة البداية • 250 نقطة",
    planProName = "باقة الاستوديو • 800 نقطة",
    planUltraName = "باقة السينما • 2500 نقطة",
    selectPlanBtn = "تفاصيل الباقة",
    backLabel = "رجوع",
    styleName = { style ->
        when (style) {
            VideoStyle.REALISTIC -> "واقعي"
            VideoStyle.CINEMATIC -> "سينمائي"
            VideoStyle.THREE_D -> "ثلاثي الأبعاد"
            VideoStyle.ANIME -> "أنمي"
            VideoStyle.CARTOON -> "كرتوني"
            VideoStyle.COMMERCIAL -> "إعلاني"
            VideoStyle.FANTASY -> "خيالي"
            VideoStyle.DOCUMENTARY -> "وثائقي"
        }
    },
    cameraName = { cam ->
        when (cam) {
            CameraMovement.ZOOM_IN -> "Zoom In (تقريب)"
            CameraMovement.ZOOM_OUT -> "Zoom Out (تبعيد)"
            CameraMovement.PAN_LEFT -> "Pan Left (يسار)"
            CameraMovement.PAN_RIGHT -> "Pan Right (يمين)"
            CameraMovement.CAMERA_TRACKING -> "Camera Tracking (تتبع)"
            CameraMovement.CINEMATIC_MOVEMENT -> "حركة سينمائية"
            CameraMovement.STATIC -> "ثابتة"
        }
    },
    providerName = { provider ->
        when (provider) {
            VideoProviderType.UNIFIED_CINEMA_GATEWAY -> "بوابة الاستوديو الموحدة (حتى 90ث بالدمج)"
            VideoProviderType.VEO_CLOUD_PROXY -> "بوابة Veo السحابية (720p/1080p + دمج)"
            VideoProviderType.FAST_DRAFT_SINGLE_CLIP -> "مقطع سريع منفرد (حد أقصى 15ث)"
        }
    },
    providerDesc = { provider ->
        when (provider) {
            VideoProviderType.UNIFIED_CINEMA_GATEWAY -> "مقاطع حتى 10ث مع تقسيم ذكي بالذكاء الاصطناعي ودمج تلقائي حتى 90ث • 480p/720p/1080p"
            VideoProviderType.VEO_CLOUD_PROXY -> "مقاطع حتى 15ث مع تقسيم ودمج حتى 90ث • دقة عالية 720p و1080p"
            VideoProviderType.FAST_DRAFT_SINGLE_CLIP -> "بدون دمج مشاهد • يدعم 15ث فقط بدقة 480p و720p"
        }
    }
)

private val FrenchStrings = AppStrings(
    appTitle = "AI Image to Video Pro",
    splashTagline = "Studio cinématographique IA d'image en vidéo",
    navHome = "Accueil",
    navStudio = "Studio",
    navHistory = "Historique",
    navCredits = "Crédits",
    navSettings = "Paramètres",
    heroTitle = "Transformez vos images en scènes cinématographiques",
    heroSubtitle = "Rédigez votre scénario sous l'image et choisissez de 15 à 90 secondes.",
    createNewVideo = "Créer une vidéo",
    resumeDraft = "Reprendre le brouillon",
    creditsLabel = "Crédits",
    recentVideos = "Vidéos récentes",
    viewAll = "Tout voir",
    noVideosYet = "Aucune vidéo générée",
    noVideosTip = "Importez une image et rédigez un scénario pour lancer votre première création.",
    stepImageTitle = "1. Choisir une image",
    stepImageSubtitle = "Sélectionnez une photo depuis votre galerie pour l'animer par IA",
    pickFromGallery = "Choisir dans la galerie",
    replaceImage = "Changer d'image",
    clearImage = "Effacer",
    continueToScenario = "Suivant : Scénario",
    noImageSelected = "Aucune image sélectionnée",
    imageReady = "Image optimisée et sauvegardée",
    stepScenarioTitle = "2. Écrire le scénario",
    scenarioHint = "Décrivez le mouvement des personnes, objets, caméra et lumière...",
    scenarioExampleLabel = "Exemple :",
    scenarioExampleText = "La personne ouvre la portière de la voiture, s'installe au volant et démarre lentement avec un travelling cinématographique et une lumière naturelle.",
    aiEnhanceBtn = "Améliorer par IA",
    aiAutoGenerateBtn = "Générer depuis l'image",
    clearTextBtn = "Effacer",
    saveScriptBtn = "Enregistrer",
    savedScriptsBtn = "Scripts sauvegardés",
    directingCuesTitle = "Indications de réalisation",
    motionCueLabel = "Mouvement des sujets",
    cameraCueLabel = "Direction caméra",
    lightingCueLabel = "Éclairage",
    backgroundCueLabel = "Arrière-plan",
    negativePromptLabel = "Prompt négatif",
    negativePromptHint = "Ex : flou, mains déformées, tremblements, texte parasite",
    continueToSettings = "Suivant : Paramètres vidéo",
    scriptSavedMsg = "Scénario sauvegardé",
    enterScriptTitle = "Titre du scénario",
    stepVideoSettingsTitle = "3. Paramètres vidéo",
    activeProviderLabel = "Fournisseur actif",
    durationTitle = "Durée de la vidéo",
    secondsShort = "s",
    defaultBadge = "Défaut",
    unsupportedBadge = "Indisponible",
    scenesStitchBadge = { count -> "Découpage $count scènes + assemblage" },
    aspectRatioTitle = "Format d'image",
    ratioVerticalSub = "Reels / TikTok",
    ratioLandscapeSub = "YouTube",
    ratioSquareSub = "Carré",
    qualityTitle = "Qualité",
    styleTitle = "Style vidéo",
    cameraMovementTitle = "Mouvement caméra",
    estimatedCostLabel = "Coût estimé (débité uniquement en cas de succès)",
    creditsUnit = "crédits",
    generateVideoBtn = "Générer la vidéo",
    insufficientCreditsError = "Solde de crédits insuffisant pour cette configuration.",
    stepGeneratingTitle = "Génération en cours",
    cancelGenerationBtn = "Annuler",
    generationCancelledTitle = "Génération annulée",
    generationFailedTitle = "Échec de la génération",
    retryBtn = "Réessayer",
    openSettingsBtn = "Paramètres",
    backendNotConfiguredMsg = "URL du serveur sécurisé (HTTPS Backend URL) non configurée. Configurez-la dans Paramètres.",
    noInternetMsg = "Connexion Internet indisponible. Vérifiez votre réseau.",
    creditsProtectedNote = "Aucun crédit n'a été débité suite à cet échec.",
    jobIdLabel = "ID tâche :",
    statusPlanningScenes = "Découpage intelligent des scènes...",
    statusMergingScenes = "Assemblage des scènes en vidéo unique...",
    statusCompleted = "Vidéo terminée avec succès !",
    statusQueued = "En file d'attente...",
    statusGeneratingScene = { i, total -> "Génération scène $i sur $total..." },
    stepPreviewTitle = "Aperçu vidéo",
    saveToGalleryBtn = "Enregistrer",
    shareVideoBtn = "Partager",
    regenerateBtn = "Régénérer",
    deleteVideoBtn = "Supprimer",
    savedToGalleryMsg = "Vidéo enregistrée dans la galerie",
    confirmDeleteTitle = "Confirmer la suppression",
    confirmDeleteMsg = "Supprimer définitivement cette vidéo ?",
    confirmBtn = "Supprimer",
    cancelBtn = "Annuler",
    fileSizeLabel = "Taille",
    stepHistoryTitle = "Historique & Scripts",
    tabVideos = "Vidéos",
    tabSavedScripts = "Scripts sauvegardés",
    loadScriptBtn = "Utiliser",
    noSavedScriptsTip = "Enregistrez vos meilleurs scénarios depuis l'éditeur.",
    previewBtn = "Lire",
    stepSettingsTitle = "Paramètres",
    languageSectionTitle = "Langue de l'interface",
    providerSectionTitle = "Fournisseur vidéo IA",
    backendUrlTitle = "URL du Backend sécurisé (HTTPS)",
    backendUrlHint = "https://your-secure-video-gateway.example.com",
    backendSecurityNote = "Aucune clé API secrète n'est stockée dans l'APK. Toutes les requêtes passent par votre serveur backend sécurisé.",
    saveEndpointBtn = "Enregistrer",
    testConnectionBtn = "Tester",
    connectionSuccessPrefix = "Serveur connecté :",
    defaultsSectionTitle = "Valeurs par défaut",
    stepCreditsTitle = "Crédits & Abonnement",
    currentBalanceLabel = "Solde actuel",
    plansSectionTitle = "Forfaits optionnels",
    billingNoticeTitle = "Information de paiement",
    billingNoticeBody = "Aucun paiement réel n'est exécuté sans intégration certifiée Google Play Billing. Les crédits ne sont débités qu'en cas de succès.",
    ledgerSectionTitle = "Historique des crédits",
    noTransactionsYet = "Aucune transaction.",
    planStarterName = "Pack Starter • 250 crédits",
    planProName = "Pack Studio • 800 crédits",
    planUltraName = "Pack Cinéma • 2500 crédits",
    selectPlanBtn = "Détails",
    backLabel = "Retour",
    styleName = { style ->
        when (style) {
            VideoStyle.REALISTIC -> "Réaliste"
            VideoStyle.CINEMATIC -> "Cinématique"
            VideoStyle.THREE_D -> "3D"
            VideoStyle.ANIME -> "Anime"
            VideoStyle.CARTOON -> "Cartoon"
            VideoStyle.COMMERCIAL -> "Publicitaire"
            VideoStyle.FANTASY -> "Fantastique"
            VideoStyle.DOCUMENTARY -> "Documentaire"
        }
    },
    cameraName = { cam ->
        when (cam) {
            CameraMovement.ZOOM_IN -> "Zoom In"
            CameraMovement.ZOOM_OUT -> "Zoom Out"
            CameraMovement.PAN_LEFT -> "Pan Left"
            CameraMovement.PAN_RIGHT -> "Pan Right"
            CameraMovement.CAMERA_TRACKING -> "Camera Tracking"
            CameraMovement.CINEMATIC_MOVEMENT -> "Mouvement cinématique"
            CameraMovement.STATIC -> "Statique"
        }
    },
    providerName = { provider ->
        when (provider) {
            VideoProviderType.UNIFIED_CINEMA_GATEWAY -> "Passerelle Studio Unifiée (jusqu'à 90s)"
            VideoProviderType.VEO_CLOUD_PROXY -> "Proxy Cloud Veo (720p/1080p + Fusion)"
            VideoProviderType.FAST_DRAFT_SINGLE_CLIP -> "Clip rapide unique (max 15s)"
        }
    },
    providerDesc = { provider ->
        when (provider) {
            VideoProviderType.UNIFIED_CINEMA_GATEWAY -> "Clips jusqu'à 10s avec découpage IA et fusion jusqu'à 90s • 480p/720p/1080p"
            VideoProviderType.VEO_CLOUD_PROXY -> "Clips jusqu'à 15s avec fusion jusqu'à 90s • 720p & 1080p"
            VideoProviderType.FAST_DRAFT_SINGLE_CLIP -> "Sans assemblage • limité à 15s en 480p/720p"
        }
    }
)

private val EnglishStrings = AppStrings(
    appTitle = "AI Image to Video Pro",
    splashTagline = "Cinematic AI Image-to-Video Production Studio",
    navHome = "Home",
    navStudio = "Studio",
    navHistory = "History",
    navCredits = "Credits",
    navSettings = "Settings",
    heroTitle = "Turn Still Photos Into Cinematic Motion",
    heroSubtitle = "Script the action right below your image and generate 15s to 90s AI videos.",
    createNewVideo = "Create New Video",
    resumeDraft = "Resume Current Draft",
    creditsLabel = "Credits",
    recentVideos = "Recent Videos",
    viewAll = "View All",
    noVideosYet = "No videos generated yet",
    noVideosTip = "Pick a photo from your gallery and write a scenario to produce your first clip.",
    stepImageTitle = "1. Select Source Image",
    stepImageSubtitle = "Pick a high-clarity photo from your device gallery",
    pickFromGallery = "Pick Photo from Gallery",
    replaceImage = "Replace Image",
    clearImage = "Clear",
    continueToScenario = "Next: Write Scenario",
    noImageSelected = "No image selected yet",
    imageReady = "Image optimized & saved locally",
    stepScenarioTitle = "2. Write Scenario",
    scenarioHint = "Describe character motion, object interaction, camera, and lighting...",
    scenarioExampleLabel = "Example:",
    scenarioExampleText = "Have the person open the car door, step inside, start the engine and slowly drive forward with realistic cinematic camera tracking and natural lighting.",
    aiEnhanceBtn = "AI Enhance",
    aiAutoGenerateBtn = "Auto-Generate from Image",
    clearTextBtn = "Clear Text",
    saveScriptBtn = "Save Script",
    savedScriptsBtn = "Saved Scripts",
    directingCuesTitle = "Directing Cues",
    motionCueLabel = "Subject & Object Motion",
    cameraCueLabel = "Camera Direction",
    lightingCueLabel = "Lighting & Mood",
    backgroundCueLabel = "Background Action",
    negativePromptLabel = "Negative Prompt",
    negativePromptHint = "e.g., blur, distorted hands, excessive jitter, random text",
    continueToSettings = "Next: Video Settings",
    scriptSavedMsg = "Script saved to library",
    enterScriptTitle = "Script Title",
    stepVideoSettingsTitle = "3. Video Settings",
    activeProviderLabel = "Active Video Provider",
    durationTitle = "Video Duration",
    secondsShort = "s",
    defaultBadge = "Default",
    unsupportedBadge = "Unsupported",
    scenesStitchBadge = { count -> "AI split into $count scenes + stitch" },
    aspectRatioTitle = "Aspect Ratio",
    ratioVerticalSub = "Reels / TikTok",
    ratioLandscapeSub = "YouTube",
    ratioSquareSub = "Square",
    qualityTitle = "Resolution",
    styleTitle = "Video Style",
    cameraMovementTitle = "Camera Movement",
    estimatedCostLabel = "Estimated Cost (charged on success only)",
    creditsUnit = "credits",
    generateVideoBtn = "Generate Video",
    insufficientCreditsError = "Insufficient credits for this duration and quality.",
    stepGeneratingTitle = "Generating Video",
    cancelGenerationBtn = "Cancel Generation",
    generationCancelledTitle = "Generation Cancelled",
    generationFailedTitle = "Generation Failed",
    retryBtn = "Retry",
    openSettingsBtn = "Open Settings",
    backendNotConfiguredMsg = "Secure Backend Proxy URL (HTTPS) is not configured. Add your backend URL in Settings so API keys remain protected on the server.",
    noInternetMsg = "No internet connection. Please check your network and retry.",
    creditsProtectedNote = "Zero credits were deducted because generation did not succeed.",
    jobIdLabel = "Job ID:",
    statusPlanningScenes = "Planning continuous AI scenes...",
    statusMergingScenes = "Stitching scenes into final video...",
    statusCompleted = "Video completed successfully!",
    statusQueued = "Queued...",
    statusGeneratingScene = { i, total -> "Generating scene $i of $total on server..." },
    stepPreviewTitle = "Video Preview",
    saveToGalleryBtn = "Save to Gallery",
    shareVideoBtn = "Share",
    regenerateBtn = "Regenerate",
    deleteVideoBtn = "Delete",
    savedToGalleryMsg = "Video saved to device gallery",
    confirmDeleteTitle = "Confirm Delete",
    confirmDeleteMsg = "Permanently delete this video from history and storage?",
    confirmBtn = "Delete",
    cancelBtn = "Cancel",
    fileSizeLabel = "Size",
    stepHistoryTitle = "Video & Script History",
    tabVideos = "Videos",
    tabSavedScripts = "Saved Scripts",
    loadScriptBtn = "Load in Studio",
    noSavedScriptsTip = "Save scripts from the Scenario Editor to reuse them anytime.",
    previewBtn = "Preview",
    stepSettingsTitle = "Settings & Provider",
    languageSectionTitle = "App Language",
    providerSectionTitle = "AI Video Provider (Swappable)",
    backendUrlTitle = "Secure Backend Proxy URL (HTTPS)",
    backendUrlHint = "https://your-secure-video-gateway.example.com",
    backendSecurityNote = "No secret API keys are stored inside the APK. Requests route through your secure backend proxy.",
    saveEndpointBtn = "Save URL",
    testConnectionBtn = "Test Connection",
    connectionSuccessPrefix = "Server Connected:",
    defaultsSectionTitle = "Default Preferences",
    stepCreditsTitle = "Credits & Plans",
    currentBalanceLabel = "Available Balance",
    plansSectionTitle = "Optional Credit Packs",
    billingNoticeTitle = "Billing Compliance Notice",
    billingNoticeBody = "Live purchases require an approved Google Play Billing integration. Credits are deducted strictly upon successful generation with idempotent double-charge protection.",
    ledgerSectionTitle = "Credit & Operation Ledger",
    noTransactionsYet = "No transactions recorded yet.",
    planStarterName = "Starter Pack • 250 Credits",
    planProName = "Studio Pack • 800 Credits",
    planUltraName = "Cinema Pack • 2500 Credits",
    selectPlanBtn = "Plan Details",
    backLabel = "Back",
    styleName = { style ->
        when (style) {
            VideoStyle.REALISTIC -> "Realistic"
            VideoStyle.CINEMATIC -> "Cinematic"
            VideoStyle.THREE_D -> "3D Render"
            VideoStyle.ANIME -> "Anime"
            VideoStyle.CARTOON -> "Cartoon"
            VideoStyle.COMMERCIAL -> "Commercial"
            VideoStyle.FANTASY -> "Fantasy"
            VideoStyle.DOCUMENTARY -> "Documentary"
        }
    },
    cameraName = { cam ->
        when (cam) {
            CameraMovement.ZOOM_IN -> "Zoom In"
            CameraMovement.ZOOM_OUT -> "Zoom Out"
            CameraMovement.PAN_LEFT -> "Pan Left"
            CameraMovement.PAN_RIGHT -> "Pan Right"
            CameraMovement.CAMERA_TRACKING -> "Camera Tracking"
            CameraMovement.CINEMATIC_MOVEMENT -> "Cinematic Movement"
            CameraMovement.STATIC -> "Static"
        }
    },
    providerName = { provider ->
        when (provider) {
            VideoProviderType.UNIFIED_CINEMA_GATEWAY -> "Unified Studio Gateway (up to 90s)"
            VideoProviderType.VEO_CLOUD_PROXY -> "Veo Cloud Proxy (720p/1080p + Stitch)"
            VideoProviderType.FAST_DRAFT_SINGLE_CLIP -> "Fast Single-Clip Draft (max 15s)"
        }
    },
    providerDesc = { provider ->
        when (provider) {
            VideoProviderType.UNIFIED_CINEMA_GATEWAY -> "10s clips with AI scene-splitting & stitching up to 90s • 480p/720p/1080p"
            VideoProviderType.VEO_CLOUD_PROXY -> "15s clips with AI stitching up to 90s • 720p & 1080p"
            VideoProviderType.FAST_DRAFT_SINGLE_CLIP -> "No stitching • 15s single clip only in 480p/720p"
        }
    }
)
