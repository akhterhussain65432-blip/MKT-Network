package com.example.i18n

// Group B: European, African, Himalayan, SE Asian & Central Asian languages (27 languages)
internal fun stringsGroupB(code: String): AppStrings? = when (code) {
    "ru" -> localized(
        brandTagline = "Энергия цифрового будущего",
        registerTitle = "Создать аккаунт",
        labelFullName = "Полное имя",
        labelEmail = "Электронная почта",
        labelReferralOptional = "Код приглашения (необязательно)",
        buttonRegister = "РЕГИСТРАЦИЯ",
        registerSwitchPrompt = "Уже есть аккаунт?",
        actionLogin = "Войти",
        loginTitle = "С возвращением",
        buttonLogin = "ВОЙТИ",
        loginSwitchPrompt = "Нет аккаунта?",
        actionRegister = "Регистрация",
        navHome = "Главная",
        navTeam = "Команда",
        navChat = "Чат",
        navProfile = "Профиль",
        balanceLabel = "Баланс",
        miningSpeedLabel = "Скорость майнинга",
        dailyCapLabel = "Дневной лимит",
        tapToMine = "НАЧАТЬ МАЙНИНГ",
        miningActiveLabel = "МАЙНИНГ АКТИВЕН",
        claimRewardLabel = "ЗАБРАТЬ 2.00 MKT",
        remainingSuffix = "осталось",
        teamTitle = "Моя сеть",
        labelTotalMembers = "Участников команды",
        labelTeamEarnings = "Доход от команды",
        buttonInviteFriends = "Пригласить друзей",
        chatTitle = "Чат пионеров",
        profileTitle = "Профиль",
        settingsTitle = "Настройки",
        languageSettingLabel = "Язык приложения",
        chooseLanguageTitle = "Выберите язык",
        searchLanguagePlaceholder = "Поиск языка…",
        buttonLogout = "ВЫЙТИ"
    )

    "fr" -> localized(
        brandTagline = "Propulser l'avenir numérique",
        registerTitle = "Créer un compte",
        labelFullName = "Nom complet",
        labelEmail = "Adresse e-mail",
        labelReferralOptional = "Code de parrainage (optionnel)",
        buttonRegister = "S'INSCRIRE",
        registerSwitchPrompt = "Vous avez déjà un compte ?",
        actionLogin = "Connexion",
        loginTitle = "Bon retour",
        buttonLogin = "CONNEXION",
        loginSwitchPrompt = "Pas encore de compte ?",
        actionRegister = "S'inscrire",
        navHome = "Accueil",
        navTeam = "Équipe",
        navChat = "Chat",
        navProfile = "Profil",
        balanceLabel = "Solde",
        miningSpeedLabel = "Vitesse de minage",
        dailyCapLabel = "Plafond quotidien",
        tapToMine = "MINER MAINTENANT",
        miningActiveLabel = "MINAGE ACTIF",
        claimRewardLabel = "RÉCLAMER 2.00 MKT",
        remainingSuffix = "restant",
        teamTitle = "Mon Réseau",
        labelTotalMembers = "Membres de l'équipe",
        labelTeamEarnings = "Gains d'équipe",
        buttonInviteFriends = "Inviter des amis",
        chatTitle = "Chat Pionniers",
        profileTitle = "Profil",
        settingsTitle = "Paramètres",
        languageSettingLabel = "Langue",
        chooseLanguageTitle = "Choisir la langue",
        searchLanguagePlaceholder = "Rechercher une langue…",
        buttonLogout = "DÉCONNEXION"
    )

    "es" -> localized(
        brandTagline = "Impulsando el futuro digital",
        registerTitle = "Crear cuenta",
        labelFullName = "Nombre completo",
        labelEmail = "Correo electrónico",
        labelReferralOptional = "Código de referido (opcional)",
        buttonRegister = "REGISTRARSE",
        registerSwitchPrompt = "¿Ya tienes una cuenta?",
        actionLogin = "Iniciar sesión",
        loginTitle = "Bienvenido de nuevo",
        buttonLogin = "INICIAR SESIÓN",
        loginSwitchPrompt = "¿No tienes cuenta?",
        actionRegister = "Registrarse",
        navHome = "Inicio",
        navTeam = "Equipo",
        navChat = "Chat",
        navProfile = "Perfil",
        balanceLabel = "Saldo",
        miningSpeedLabel = "Velocidad de minado",
        dailyCapLabel = "Límite diario",
        tapToMine = "MINAR AHORA",
        miningActiveLabel = "MINANDO",
        claimRewardLabel = "RECLAMAR 2.00 MKT",
        remainingSuffix = "restante",
        teamTitle = "Mi Red",
        labelTotalMembers = "Miembros del equipo",
        labelTeamEarnings = "Ganancias del equipo",
        buttonInviteFriends = "Invitar amigos",
        chatTitle = "Chat Pionero",
        profileTitle = "Perfil",
        settingsTitle = "Ajustes",
        languageSettingLabel = "Idioma",
        chooseLanguageTitle = "Seleccionar idioma",
        searchLanguagePlaceholder = "Buscar idioma…",
        buttonLogout = "CERRAR SESIÓN"
    )

    "pt" -> localized(
        brandTagline = "Impulsionando o futuro digital",
        registerTitle = "Criar conta",
        labelFullName = "Nome completo",
        labelEmail = "E-mail",
        labelReferralOptional = "Código de indicação (opcional)",
        buttonRegister = "CADASTRAR",
        registerSwitchPrompt = "Já tem uma conta?",
        actionLogin = "Entrar",
        loginTitle = "Bem-vindo de volta",
        buttonLogin = "ENTRAR",
        loginSwitchPrompt = "Não tem conta?",
        actionRegister = "Cadastrar",
        navHome = "Início",
        navTeam = "Equipe",
        navChat = "Chat",
        navProfile = "Perfil",
        balanceLabel = "Saldo",
        miningSpeedLabel = "Velocidade",
        tapToMine = "MINERAR AGORA",
        remainingSuffix = "restantes",
        teamTitle = "Minha Rede",
        buttonInviteFriends = "Convidar amigos",
        settingsTitle = "Configurações",
        languageSettingLabel = "Idioma",
        chooseLanguageTitle = "Selecionar idioma",
        buttonLogout = "SAIR"
    )

    "it" -> localized(
        brandTagline = "Alimentiamo il futuro digitale",
        registerTitle = "Crea account",
        labelFullName = "Nome completo",
        labelEmail = "Email",
        buttonRegister = "REGISTRATI",
        actionLogin = "Accedi",
        loginTitle = "Bentornato",
        buttonLogin = "ACCEDI",
        actionRegister = "Registrati",
        navHome = "Home",
        navTeam = "Team",
        navChat = "Chat",
        navProfile = "Profilo",
        balanceLabel = "Saldo",
        tapToMine = "AVVIA MINING",
        remainingSuffix = "rimanenti",
        teamTitle = "La mia rete",
        buttonInviteFriends = "Invita amici",
        settingsTitle = "Impostazioni",
        languageSettingLabel = "Lingua",
        chooseLanguageTitle = "Seleziona lingua",
        buttonLogout = "ESCI"
    )

    "de" -> localized(
        brandTagline = "Die digitale Zukunft antreiben",
        registerTitle = "Konto erstellen",
        labelFullName = "Vollständiger Name",
        labelEmail = "E-Mail",
        buttonRegister = "REGISTRIEREN",
        registerSwitchPrompt = "Bereits ein Konto?",
        actionLogin = "Anmelden",
        loginTitle = "Willkommen zurück",
        buttonLogin = "ANMELDEN",
        loginSwitchPrompt = "Noch kein Konto?",
        actionRegister = "Registrieren",
        navHome = "Start",
        navTeam = "Team",
        navChat = "Chat",
        navProfile = "Profil",
        balanceLabel = "Guthaben",
        miningSpeedLabel = "Mining-Rate",
        tapToMine = "MINING STARTEN",
        remainingSuffix = "verbleibend",
        teamTitle = "Mein Netzwerk",
        buttonInviteFriends = "Freunde einladen",
        settingsTitle = "Einstellungen",
        languageSettingLabel = "Sprache",
        chooseLanguageTitle = "Sprache wählen",
        buttonLogout = "ABMELDEN"
    )

    "nl" -> localized(
        registerTitle = "Account aanmaken",
        buttonRegister = "REGISTREREN",
        actionLogin = "Inloggen",
        loginTitle = "Welkom terug",
        buttonLogin = "INLOGGEN",
        navHome = "Home",
        navTeam = "Team",
        navChat = "Chat",
        navProfile = "Profiel",
        balanceLabel = "Saldo",
        buttonInviteFriends = "Vrienden uitnodigen",
        settingsTitle = "Instellingen",
        languageSettingLabel = "Taal",
        chooseLanguageTitle = "Selecteer taal",
        buttonLogout = "UITLOGGEN"
    )

    "pl" -> localized(
        registerTitle = "Utwórz konto",
        buttonRegister = "ZAREJESTRUJ",
        actionLogin = "Zaloguj się",
        loginTitle = "Witaj ponownie",
        buttonLogin = "ZALOGUJ",
        navHome = "Start",
        navTeam = "Zespół",
        navChat = "Czat",
        navProfile = "Profil",
        balanceLabel = "Saldo",
        buttonInviteFriends = "Zaproś znajomych",
        settingsTitle = "Ustawienia",
        languageSettingLabel = "Język",
        chooseLanguageTitle = "Wybierz język",
        buttonLogout = "WYLOGUJ"
    )

    "sv" -> localized(
        registerTitle = "Skapa konto",
        buttonRegister = "REGISTRERA",
        actionLogin = "Logga in",
        loginTitle = "Välkommen tillbaka",
        buttonLogin = "LOGGA IN",
        navHome = "Hem",
        navTeam = "Team",
        navChat = "Chatt",
        navProfile = "Profil",
        balanceLabel = "Saldo",
        buttonInviteFriends = "Bjud in vänner",
        settingsTitle = "Inställningar",
        languageSettingLabel = "Språk",
        chooseLanguageTitle = "Välj språk",
        buttonLogout = "LOGGA UT"
    )

    "no" -> localized(
        registerTitle = "Opprett konto",
        buttonRegister = "REGISTRER",
        actionLogin = "Logg inn",
        loginTitle = "Velkommen tilbake",
        buttonLogin = "LOGG INN",
        navHome = "Hjem",
        navTeam = "Team",
        navChat = "Chat",
        navProfile = "Profil",
        balanceLabel = "Saldo",
        buttonInviteFriends = "Inviter venner",
        settingsTitle = "Innstillinger",
        languageSettingLabel = "Språk",
        chooseLanguageTitle = "Velg språk",
        buttonLogout = "LOGG UT"
    )

    "da" -> localized(
        registerTitle = "Opret konto",
        buttonRegister = "OPRET",
        actionLogin = "Log ind",
        loginTitle = "Velkommen tilbage",
        buttonLogin = "LOG IND",
        navHome = "Hjem",
        navTeam = "Team",
        navChat = "Chat",
        navProfile = "Profil",
        balanceLabel = "Saldo",
        buttonInviteFriends = "Inviter venner",
        settingsTitle = "Indstillinger",
        languageSettingLabel = "Sprog",
        chooseLanguageTitle = "Vælg sprog",
        buttonLogout = "LOG UD"
    )

    "fi" -> localized(
        registerTitle = "Luo tili",
        buttonRegister = "REKISTERÖIDY",
        actionLogin = "Kirjaudu",
        loginTitle = "Tervetuloa takaisin",
        buttonLogin = "KIRJAUDU",
        navHome = "Koti",
        navTeam = "Tiimi",
        navChat = "Chatti",
        navProfile = "Profiili",
        balanceLabel = "Saldo",
        buttonInviteFriends = "Kutsu ystäviä",
        settingsTitle = "Asetukset",
        languageSettingLabel = "Kieli",
        chooseLanguageTitle = "Valitse kieli",
        buttonLogout = "KIRJAUDU ULOS"
    )

    "el" -> localized(
        registerTitle = "Δημιουργία λογαριασμού",
        buttonRegister = "ΕΓΓΡΑΦΗ",
        actionLogin = "Σύνδεση",
        loginTitle = "Καλώς ήρθατε ξανά",
        buttonLogin = "ΣΥΝΔΕΣΗ",
        navHome = "Αρχική",
        navTeam = "Ομάδα",
        navChat = "Συνομιλία",
        navProfile = "Προφίλ",
        balanceLabel = "Υπόλοιπο",
        buttonInviteFriends = "Πρόσκληση φίλων",
        settingsTitle = "Ρυθμίσεις",
        languageSettingLabel = "Γλώσσα",
        chooseLanguageTitle = "Επιλέξτε γλώσσα",
        buttonLogout = "ΑΠΟΣΥΝΔΕΣΗ"
    )

    "he" -> localized(
        brandTagline = "מניעים את העתיד הדיגיטלי",
        registerTitle = "יצירת חשבון",
        labelFullName = "שם מלא",
        labelEmail = "אימייל",
        buttonRegister = "הרשמה",
        actionLogin = "התחברות",
        loginTitle = "ברוך שובך",
        buttonLogin = "כניסה",
        navHome = "בית",
        navTeam = "צוות",
        navChat = "צ'אט",
        navProfile = "פרופיל",
        balanceLabel = "יתרה",
        tapToMine = "התחל כרייה",
        remainingSuffix = "נותרו",
        teamTitle = "הרשת שלי",
        buttonInviteFriends = "הזמן חברים",
        settingsTitle = "הגדרות",
        languageSettingLabel = "שפה",
        chooseLanguageTitle = "בחר שפה",
        buttonLogout = "התנתק"
    )

    "sw" -> localized(
        registerTitle = "Fungua Akaunti",
        buttonRegister = "JISAJILI",
        actionLogin = "Ingia",
        loginTitle = "Karibu Tena",
        buttonLogin = "INGIA",
        navHome = "Nyumbani",
        navTeam = "Timu",
        navChat = "Soga",
        navProfile = "Wasifu",
        balanceLabel = "Salio",
        buttonInviteFriends = "Alika Marafiki",
        settingsTitle = "Mipangilio",
        languageSettingLabel = "Lugha",
        chooseLanguageTitle = "Chagua Lugha",
        buttonLogout = "TOKA"
    )

    "ha" -> localized(
        registerTitle = "Ƙirƙiri Asusu",
        buttonRegister = "YI RAJISTA",
        actionLogin = "Shiga",
        loginTitle = "Barka da Dawowa",
        buttonLogin = "SHIGA",
        navHome = "Gida",
        navTeam = "Ƙungiya",
        navChat = "Tattaunawa",
        navProfile = "Bayani",
        balanceLabel = "Ma'auni",
        buttonInviteFriends = "Gayyaci Abokai",
        settingsTitle = "Saituna",
        languageSettingLabel = "Harshe",
        chooseLanguageTitle = "Zaɓi Harshe",
        buttonLogout = "FITA"
    )

    "yo" -> localized(
        registerTitle = "Ṣẹ̀dá Àkántì",
        buttonRegister = "FORÚKỌSÍLẸ̀",
        actionLogin = "Wọlé",
        loginTitle = "Káàbọ̀ Padà",
        buttonLogin = "WỌLÉ",
        navHome = "Ilé",
        navTeam = "Ẹgbẹ́",
        navChat = "Ìjíròrò",
        navProfile = "Àpẹrẹ",
        buttonInviteFriends = "Pe àwọn ọ̀rẹ́",
        settingsTitle = "Ètò",
        languageSettingLabel = "Èdè",
        chooseLanguageTitle = "Yan Èdè",
        buttonLogout = "JÁDE"
    )

    "so" -> localized(
        registerTitle = "Samee Akoon",
        buttonRegister = "IS-DIIWAANGELI",
        actionLogin = "Gal",
        loginTitle = "Ku soo dhowow",
        buttonLogin = "GAL",
        navHome = "Hoyga",
        navTeam = "Kooxda",
        navChat = "Sheekada",
        navProfile = "Xogta",
        buttonInviteFriends = "Casuum Saaxiibo",
        settingsTitle = "Dejinta",
        languageSettingLabel = "Luqadda",
        chooseLanguageTitle = "Dooro Luqadda",
        buttonLogout = "KA BAX"
    )

    "am" -> localized(
        registerTitle = "መለያ ይፍጠሩ",
        buttonRegister = "ይመዝገቡ",
        actionLogin = "ግባ",
        loginTitle = "እንኳን ደህና መጡ",
        buttonLogin = "ግባ",
        navHome = "መነሻ",
        navTeam = "ቡድን",
        navChat = "ውይይት",
        navProfile = "መገለጫ",
        balanceLabel = "ቀሪ ሂሳብ",
        buttonInviteFriends = "ጓደኞችን ይጋብዙ",
        settingsTitle = "ቅንብሮች",
        languageSettingLabel = "ቋንቋ",
        chooseLanguageTitle = "ቋንቋ ይምረጡ",
        buttonLogout = "ውጣ"
    )

    "ne" -> localized(
        registerTitle = "खाता बनाउनुहोस्",
        buttonRegister = "दर्ता गर्नुहोस्",
        actionLogin = "लगइन",
        loginTitle = "फेरि स्वागत छ",
        buttonLogin = "लगइन",
        navHome = "गृह",
        navTeam = "टोली",
        navChat = "च्याट",
        navProfile = "प्रोफाइल",
        balanceLabel = "ब्यालेन्स",
        buttonInviteFriends = "साथीहरूलाई निमन्त्रणा",
        settingsTitle = "सेटिङ",
        languageSettingLabel = "भाषा",
        chooseLanguageTitle = "भाषा छान्नुहोस्",
        buttonLogout = "लगआउट"
    )

    "si" -> localized(
        registerTitle = "ගිණුමක් සාදන්න",
        buttonRegister = "ලියාපදිංචි වන්න",
        actionLogin = "පිවිසෙන්න",
        loginTitle = "නැවත සාදරයෙන් පිළිගනිමු",
        buttonLogin = "පිවිසෙන්න",
        navHome = "මුල් පිටුව",
        navTeam = "කණ්ඩායම",
        navChat = "කතාබස්",
        navProfile = "පැතිකඩ",
        settingsTitle = "සැකසුම්",
        languageSettingLabel = "භාෂාව",
        chooseLanguageTitle = "භාෂාව තෝරන්න",
        buttonLogout = "ඉවත් වන්න"
    )

    "km" -> localized(
        registerTitle = "បង្កើតគណនី",
        buttonRegister = "ចុះឈ្មោះ",
        actionLogin = "ចូល",
        loginTitle = "សូមស្វាគមន៍",
        buttonLogin = "ចូល",
        navHome = "ទំព័រដើម",
        navTeam = "ក្រុម",
        navChat = "ជជែក",
        navProfile = "ប្រវត្តិរូប",
        settingsTitle = "ការកំណត់",
        languageSettingLabel = "ភាសា",
        chooseLanguageTitle = "ជ្រើសរើសភាសា",
        buttonLogout = "ចាកចេញ"
    )

    "lo" -> localized(
        registerTitle = "ສ້າງບັນຊີ",
        buttonRegister = "ລົງທະບຽນ",
        actionLogin = "ເຂົ້າສູ່ລະບົບ",
        loginTitle = "ຍິນດີຕ້ອນຮັບ",
        buttonLogin = "ເຂົ້າສູ່ລະບົບ",
        navHome = "ໜ້າຫຼັກ",
        navTeam = "ທີມ",
        navChat = "ແຊັດ",
        navProfile = "ໂປຣໄຟລ໌",
        settingsTitle = "ຕັ້ງຄ່າ",
        languageSettingLabel = "ພາສາ",
        chooseLanguageTitle = "ເລືອກພາສາ",
        buttonLogout = "ອອກຈາກລະບົບ"
    )

    "my" -> localized(
        registerTitle = "အကောင့်ဖွင့်ပါ",
        buttonRegister = "စာရင်းသွင်းပါ",
        actionLogin = "ဝင်ရောက်ပါ",
        loginTitle = "ပြန်လည်ကြိုဆိုပါသည်",
        buttonLogin = "ဝင်ရောက်ပါ",
        navHome = "ပင်မ",
        navTeam = "အဖွဲ့",
        navChat = "စကားပြော",
        navProfile = "ပရိုဖိုင်",
        settingsTitle = "ဆက်တင်များ",
        languageSettingLabel = "ဘာသာစကား",
        chooseLanguageTitle = "ဘာသာစကားရွေးပါ",
        buttonLogout = "ထွက်ရန်"
    )

    "mn" -> localized(
        registerTitle = "Бүртгэл үүсгэх",
        buttonRegister = "БҮРТГҮҮЛЭХ",
        actionLogin = "Нэвтрэх",
        loginTitle = "Тавтай морилно уу",
        buttonLogin = "НЭВТРЭХ",
        navHome = "Нүүр",
        navTeam = "Баг",
        navChat = "Чат",
        navProfile = "Профайл",
        settingsTitle = "Тохиргоо",
        languageSettingLabel = "Хэл",
        chooseLanguageTitle = "Хэл сонгох",
        buttonLogout = "ГАРАХ"
    )

    "uz" -> localized(
        registerTitle = "Hisob yaratish",
        buttonRegister = "ROʻYXATDAN OʻTISH",
        actionLogin = "Kirish",
        loginTitle = "Xush kelibsiz",
        buttonLogin = "KIRISH",
        navHome = "Bosh sahifa",
        navTeam = "Jamoa",
        navChat = "Chat",
        navProfile = "Profil",
        settingsTitle = "Sozlamalar",
        languageSettingLabel = "Til",
        chooseLanguageTitle = "Tilni tanlang",
        buttonLogout = "CHIQISH"
    )

    "kk" -> localized(
        registerTitle = "Тіркелгі жасау",
        buttonRegister = "ТІРКЕЛУ",
        actionLogin = "Кіру",
        loginTitle = "Қош келдіңіз",
        buttonLogin = "КІРУ",
        navHome = "Басты бет",
        navTeam = "Команда",
        navChat = "Чат",
        navProfile = "Профиль",
        settingsTitle = "Баптаулар",
        languageSettingLabel = "Тіл",
        chooseLanguageTitle = "Тілді таңдаңыз",
        buttonLogout = "ШЫҒУ"
    )

    else -> null
}
