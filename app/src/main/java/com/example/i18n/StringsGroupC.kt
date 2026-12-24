package com.example.i18n

// Group C: Central Asian, Caucasian, Balkan, Baltic, Celtic, Iberian, Creole & Esperanto (27 languages)
internal fun stringsGroupC(code: String): AppStrings? = when (code) {
    "ky" -> localized(
        registerTitle = "Аккаунт түзүү", buttonRegister = "КАТТАЛУУ", actionLogin = "Кирүү",
        loginTitle = "Кош келиңиз", buttonLogin = "КИРҮҮ", navHome = "Башкы", navTeam = "Команда",
        navChat = "Чат", navProfile = "Профиль", settingsTitle = "Орнотуулар",
        languageSettingLabel = "Тил", chooseLanguageTitle = "Тилди тандаңыз", buttonLogout = "ЧЫГУУ"
    )
    "tg" -> localized(
        registerTitle = "Эҷоди ҳисоб", buttonRegister = "САБТИ НОМ", actionLogin = "Вуруд",
        loginTitle = "Хуш омадед", buttonLogin = "ВУРУД", navHome = "Асосӣ", navTeam = "Даста",
        navChat = "Чат", navProfile = "Профил", settingsTitle = "Танзимот",
        languageSettingLabel = "Забон", chooseLanguageTitle = "Забонро интихоб кунед", buttonLogout = "БАРОМАД"
    )
    "tk" -> localized(
        registerTitle = "Hasap döret", buttonRegister = "ÝAZYL", actionLogin = "Gir",
        loginTitle = "Hoş geldiňiz", buttonLogin = "GIR", navHome = "Baş sahypa", navTeam = "Topar",
        navChat = "Söhbet", navProfile = "Profil", settingsTitle = "Sazlamalar",
        languageSettingLabel = "Dil", chooseLanguageTitle = "Dil saýlaň", buttonLogout = "ÇYK"
    )
    "az" -> localized(
        registerTitle = "Hesab yarat", buttonRegister = "QEYDİYYAT", actionLogin = "Daxil ol",
        loginTitle = "Xoş gəldiniz", buttonLogin = "DAXİL OL", navHome = "Ana səhifə", navTeam = "Komanda",
        navChat = "Söhbət", navProfile = "Profil", settingsTitle = "Parametrlər",
        languageSettingLabel = "Dil", chooseLanguageTitle = "Dil seçin", buttonLogout = "ÇIXIŞ"
    )
    "ka" -> localized(
        registerTitle = "ანგარიშის შექმნა", buttonRegister = "რეგისტრაცია", actionLogin = "შესვლა",
        loginTitle = "კეთილი იყოს მობრძანება", buttonLogin = "შესვლა", navHome = "მთავარი", navTeam = "გუნდი",
        navChat = "ჩატი", navProfile = "პროფილი", settingsTitle = "პარამეტრები",
        languageSettingLabel = "ენა", chooseLanguageTitle = "აირჩიეთ ენა", buttonLogout = "გასვლა"
    )
    "hy" -> localized(
        registerTitle = "Ստեղծել հաշիվ", buttonRegister = "ԳՐԱՆՑՎԵԼ", actionLogin = "Մուտք",
        loginTitle = "Բարի գալուստ", buttonLogin = "ՄՈՒՏՔ", navHome = "Գլխավոր", navTeam = "Թիմ",
        navChat = "Զրույց", navProfile = "Պրոֆիլ", settingsTitle = "Կարգավորումներ",
        languageSettingLabel = "Լեզու", chooseLanguageTitle = "Ընտրեք լեզուն", buttonLogout = "ԵԼՔ"
    )
    "sq" -> localized(
        registerTitle = "Krijo llogari", buttonRegister = "REGJISTROHU", actionLogin = "Hyr",
        loginTitle = "Mirë se u ktheve", buttonLogin = "HYR", navHome = "Kreu", navTeam = "Ekipi",
        navChat = "Bisedë", navProfile = "Profili", settingsTitle = "Cilësimet",
        languageSettingLabel = "Gjuha", chooseLanguageTitle = "Zgjidh gjuhën", buttonLogout = "DIL"
    )
    "sr" -> localized(
        registerTitle = "Направи налог", buttonRegister = "РЕГИСТРУЈ СЕ", actionLogin = "Пријава",
        loginTitle = "Добродошли назад", buttonLogin = "ПРИЈАВА", navHome = "Почетна", navTeam = "Тим",
        navChat = "Ћаскање", navProfile = "Профил", settingsTitle = "Подешавања",
        languageSettingLabel = "Језик", chooseLanguageTitle = "Изабери језик", buttonLogout = "ОДЈАВА"
    )
    "hr" -> localized(
        registerTitle = "Stvori račun", buttonRegister = "REGISTRIRAJ SE", actionLogin = "Prijava",
        loginTitle = "Dobrodošli natrag", buttonLogin = "PRIJAVA", navHome = "Početna", navTeam = "Tim",
        navChat = "Razgovor", navProfile = "Profil", settingsTitle = "Postavke",
        languageSettingLabel = "Jezik", chooseLanguageTitle = "Odaberi jezik", buttonLogout = "ODJAVA"
    )
    "bs" -> localized(
        registerTitle = "Napravi račun", buttonRegister = "REGISTRUJ SE", actionLogin = "Prijava",
        loginTitle = "Dobrodošli nazad", buttonLogin = "PRIJAVA", navHome = "Početna", navTeam = "Tim",
        navChat = "Razgovor", navProfile = "Profil", settingsTitle = "Postavke",
        languageSettingLabel = "Jezik", chooseLanguageTitle = "Odaberi jezik", buttonLogout = "ODJAVA"
    )
    "bg" -> localized(
        registerTitle = "Създай акаунт", buttonRegister = "РЕГИСТРАЦИЯ", actionLogin = "Вход",
        loginTitle = "Добре дошли", buttonLogin = "ВХОД", navHome = "Начало", navTeam = "Екип",
        navChat = "Чат", navProfile = "Профил", settingsTitle = "Настройки",
        languageSettingLabel = "Език", chooseLanguageTitle = "Изберете език", buttonLogout = "ИЗХОД"
    )
    "ro" -> localized(
        registerTitle = "Creează cont", buttonRegister = "ÎNREGISTRARE", actionLogin = "Autentificare",
        loginTitle = "Bine ai revenit", buttonLogin = "CONECTARE", navHome = "Acasă", navTeam = "Echipă",
        navChat = "Chat", navProfile = "Profil", settingsTitle = "Setări",
        languageSettingLabel = "Limbă", chooseLanguageTitle = "Alege limba", buttonLogout = "DECONECTARE"
    )
    "hu" -> localized(
        registerTitle = "Fiók létrehozása", buttonRegister = "REGISZTRÁCIÓ", actionLogin = "Belépés",
        loginTitle = "Üdvözöljük újra", buttonLogin = "BELÉPÉS", navHome = "Kezdőlap", navTeam = "Csapat",
        navChat = "Csevegés", navProfile = "Profil", settingsTitle = "Beállítások",
        languageSettingLabel = "Nyelv", chooseLanguageTitle = "Válassz nyelvet", buttonLogout = "KIJELENTKEZÉS"
    )
    "cs" -> localized(
        registerTitle = "Vytvořit účet", buttonRegister = "REGISTROVAT", actionLogin = "Přihlásit",
        loginTitle = "Vítejte zpět", buttonLogin = "PŘIHLÁSIT", navHome = "Domů", navTeam = "Tým",
        navChat = "Chat", navProfile = "Profil", settingsTitle = "Nastavení",
        languageSettingLabel = "Jazyk", chooseLanguageTitle = "Vyberte jazyk", buttonLogout = "ODHLÁSIT"
    )
    "sk" -> localized(
        registerTitle = "Vytvoriť účet", buttonRegister = "REGISTROVAŤ", actionLogin = "Prihlásiť",
        loginTitle = "Vitajte späť", buttonLogin = "PRIHLÁSIŤ", navHome = "Domov", navTeam = "Tím",
        navChat = "Chat", navProfile = "Profil", settingsTitle = "Nastavenia",
        languageSettingLabel = "Jazyk", chooseLanguageTitle = "Vyberte jazyk", buttonLogout = "ODHLÁSIŤ"
    )
    "sl" -> localized(
        registerTitle = "Ustvari račun", buttonRegister = "REGISTRACIJA", actionLogin = "Prijava",
        loginTitle = "Dobrodošli nazaj", buttonLogin = "PRIJAVA", navHome = "Domov", navTeam = "Ekipa",
        navChat = "Klepet", navProfile = "Profil", settingsTitle = "Nastavitve",
        languageSettingLabel = "Jezik", chooseLanguageTitle = "Izberite jezik", buttonLogout = "ODJAVA"
    )
    "lt" -> localized(
        registerTitle = "Sukurti paskyrą", buttonRegister = "REGISTRUOTIS", actionLogin = "Prisijungti",
        loginTitle = "Sveiki sugrįžę", buttonLogin = "PRISIJUNGTI", navHome = "Pradžia", navTeam = "Komanda",
        navChat = "Pokalbiai", navProfile = "Profilis", settingsTitle = "Nustatymai",
        languageSettingLabel = "Kalba", chooseLanguageTitle = "Pasirinkite kalbą", buttonLogout = "ATSIJUNGTI"
    )
    "lv" -> localized(
        registerTitle = "Izveidot kontu", buttonRegister = "REĢISTRĒTIES", actionLogin = "Pieslēgties",
        loginTitle = "Laipni lūdzam atpakaļ", buttonLogin = "PIESLĒGTIES", navHome = "Sākums", navTeam = "Komanda",
        navChat = "Čats", navProfile = "Profils", settingsTitle = "Iestatījumi",
        languageSettingLabel = "Valoda", chooseLanguageTitle = "Izvēlieties valodu", buttonLogout = "IZRAKSTĪTIES"
    )
    "et" -> localized(
        registerTitle = "Loo konto", buttonRegister = "REGISTREERU", actionLogin = "Logi sisse",
        loginTitle = "Tere tulemast tagasi", buttonLogin = "LOGI SISSE", navHome = "Kodu", navTeam = "Tiim",
        navChat = "Vestlus", navProfile = "Profiil", settingsTitle = "Seaded",
        languageSettingLabel = "Keel", chooseLanguageTitle = "Vali keel", buttonLogout = "LOGI VÄLJA"
    )
    "is" -> localized(
        registerTitle = "Búa til aðgang", buttonRegister = "SKRÁ SIG", actionLogin = "Innskrá",
        loginTitle = "Velkomin aftur", buttonLogin = "INNSKRÁ", navHome = "Heim", navTeam = "Lið",
        navChat = "Spjall", navProfile = "Prófíll", settingsTitle = "Stillingar",
        languageSettingLabel = "Tungumál", chooseLanguageTitle = "Veldu tungumál", buttonLogout = "ÚTSKRÁ"
    )
    "ga" -> localized(
        registerTitle = "Cruthaigh Cuntas", buttonRegister = "CLÁRAIGH", actionLogin = "Logáil isteach",
        loginTitle = "Fáilte ar ais", buttonLogin = "LOGÁIL ISTEACH", navHome = "Baile", navTeam = "Foireann",
        navChat = "Comhrá", navProfile = "Próifíl", settingsTitle = "Socruithe",
        languageSettingLabel = "Teanga", chooseLanguageTitle = "Roghnaigh teanga", buttonLogout = "LOGÁIL AMACH"
    )
    "cy" -> localized(
        registerTitle = "Creu Cyfrif", buttonRegister = "COFRESTRU", actionLogin = "Mewngofnodi",
        loginTitle = "Croeso yn ôl", buttonLogin = "MEWNGOFNODI", navHome = "Cartref", navTeam = "Tîm",
        navChat = "Sgwrs", navProfile = "Proffil", settingsTitle = "Gosodiadau",
        languageSettingLabel = "Iaith", chooseLanguageTitle = "Dewis iaith", buttonLogout = "ALLGOFNODI"
    )
    "ca" -> localized(
        registerTitle = "Crea un compte", buttonRegister = "REGISTRA'T", actionLogin = "Inicia sessió",
        loginTitle = "Benvingut de nou", buttonLogin = "ENTRA", navHome = "Inici", navTeam = "Equip",
        navChat = "Xat", navProfile = "Perfil", settingsTitle = "Configuració",
        languageSettingLabel = "Idioma", chooseLanguageTitle = "Tria l'idioma", buttonLogout = "SURT"
    )
    "eu" -> localized(
        registerTitle = "Sortu kontua", buttonRegister = "ERREGISTRATU", actionLogin = "Sartu",
        loginTitle = "Ongi etorri berriz", buttonLogin = "SARTU", navHome = "Hasiera", navTeam = "Taldea",
        navChat = "Txata", navProfile = "Profila", settingsTitle = "Ezarpenak",
        languageSettingLabel = "Hizkuntza", chooseLanguageTitle = "Aukeratu hizkuntza", buttonLogout = "IRTEN"
    )
    "gl" -> localized(
        registerTitle = "Crear conta", buttonRegister = "REXISTRARSE", actionLogin = "Entrar",
        loginTitle = "Benvido de novo", buttonLogin = "ENTRAR", navHome = "Inicio", navTeam = "Equipo",
        navChat = "Chat", navProfile = "Perfil", settingsTitle = "Axustes",
        languageSettingLabel = "Idioma", chooseLanguageTitle = "Selecciona o idioma", buttonLogout = "SAÍR"
    )
    "ht" -> localized(
        registerTitle = "Kreye Kont", buttonRegister = "ENSKRI", actionLogin = "Konekte",
        loginTitle = "Byenveni ankò", buttonLogin = "KONEKTE", navHome = "Akèy", navTeam = "Ekip",
        navChat = "Chat", navProfile = "Pwofil", settingsTitle = "Paramèt",
        languageSettingLabel = "Lang", chooseLanguageTitle = "Chwazi lang", buttonLogout = "DEKONEKTE"
    )
    "eo" -> localized(
        registerTitle = "Krei konton", buttonRegister = "REGISTRIĜI", actionLogin = "Ensaluti",
        loginTitle = "Bonvenon denove", buttonLogin = "ENSALUTI", navHome = "Hejmo", navTeam = "Teamo",
        navChat = "Babilejo", navProfile = "Profilo", settingsTitle = "Agordoj",
        languageSettingLabel = "Lingvo", chooseLanguageTitle = "Elektu lingvon", buttonLogout = "ELSALUTI"
    )
    else -> null
}
