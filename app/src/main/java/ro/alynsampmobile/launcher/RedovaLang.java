package ro.alynsampmobile.launcher;

import android.content.Context;
import android.content.SharedPreferences;

public final class RedovaLang {
    public static final String KEY_LANG = "app_lang";
    public static final String[] LANG_CODES = {"id", "en", "ar", "pt", "ru"};
    public static final String[] LANG_NAMES = {
            "Indonesia",
            "Inggris",
            "Arab",
            "Brazil",
            "Rusia"
    };

    private RedovaLang() {
    }

    public static String getLang(Context ctx) {
        if (ctx == null) return "id";
        SharedPreferences prefs = ctx.getSharedPreferences(RedovaUi.PREFS, Context.MODE_PRIVATE);
        return prefs.getString(KEY_LANG, "id");
    }

    public static int getLangIndex(Context ctx) {
        String code = getLang(ctx);
        for (int i = 0; i < LANG_CODES.length; i++) {
            if (LANG_CODES[i].equals(code)) return i;
        }
        return 0;
    }

    public static String t(Context ctx, String key) {
        return t(getLang(ctx), key);
    }

    public static String t(String lang, String key) {
        if (lang == null) lang = "id";
        switch (lang) {
            case "en": return en(key);
            case "ar": return ar(key);
            case "pt": return pt(key);
            case "ru": return ru(key);
            default: return id(key);
        }
    }

    private static String id(String k) {
        switch (k) {
            case "nav_home": return "Beranda";
            case "nav_settings": return "Pengaturan";
            case "nav_sound": return "Suara";
            case "nav_about": return "Tentang";
            case "nav_exit": return "Keluar";
            case "title_settings": return "Pengaturan";
            case "sec_display": return "Pengaturan Layar";
            case "widescreen_title": return "Mode Wide Screen";
            case "widescreen_sub": return "Aktifkan untuk tampilan lebih lebar";
            case "res_title": return "Resolusi";
            case "res_sub": return "Pilih resolusi layar Anda";
            case "lang_title": return "Bahasa";
            case "lang_sub": return "Pilih bahasa tampilan launcher";
            case "gamepad_title": return "Aktifkan Gamepad";
            case "gamepad_sub": return "Gunakan controller / gamepad eksternal di dalam game";
            case "emulator_title": return "Aktifkan Emulator";
            case "emulator_sub": return "Izinkan input keyboard & mouse eksternal / emulator";
            case "info_apply": return "Pengaturan ini akan diterapkan saat game dijalankan.";
            case "title_sound": return "Suara";
            case "sub_sound": return "Atur pengaturan suara di dalam game.";
            case "music_title": return "Musik";
            case "music_sub": return "Aktifkan atau matikan musik saat pengunduhan";
            case "mic_title": return "Microphone";
            case "mic_sub": return "Aktifkan mikrofon dalam game";
            case "title_about": return "Tentang";
            case "sub_about": return "Informasi dan ketentuan server.";
            case "rules_title": return "Larangan";
            case "rule_1": return "Dilarang memodifikasi sistem.";
            case "rule_2": return "Dilarang memanipulasi sistem.";
            case "rule_3": return "Dilarang merusak server.";
            case "rule_4": return "Dilarang menggunakan cheat, hack program ilegal.";
            case "rule_5": return "Dilarang mengeksploitasi bug untuk keuntungan tidak adil.";
            case "commit_title": return "Komitmen REDOVA";
            case "commit_body": return "Mari bermain dengan jujur, sportif, dan saling menghormati agar REDOVA ONLINE menjadi tempat bermain yang aman dan nyaman.";
            case "btn_reset": return "Reset";
            case "btn_save": return "Simpan";
            case "toast_reset": return "Pengaturan dikembalikan ke default";
            case "toast_saved": return "Pengaturan berhasil disimpan";
            case "lobby_settings": return "Pengaturan";
            case "lobby_play": return "MAIN";
            case "lobby_update": return "UPDATE";
            case "lobby_offline_title": return "Server Offline";
            case "lobby_offline_sub": return "Mode offline";
            case "char_title": return "KARAKTER INFO";
            case "char_name": return "NAMA";
            case "char_hint": return "Masukkan nama...";
            case "char_country": return "WILAYAH";
            case "char_confirm": return "KONFIRMASI";
            case "char_back": return "KEMBALI";
            case "char_empty": return "Masukkan nama karakter terlebih dahulu.";
            case "upd_prep": return "Menyiapkan...";
            case "upd_game": return "Memperbarui game";
            case "upd_files": return "Memperbarui file";
            case "upd_wait": return "Tunggu hingga penginstalan data selesai.";
            case "upd_done": return "Pembaruan selesai";
            case "on": return "ON";
            case "off": return "OFF";
            default: return k;
        }
    }

    private static String en(String k) {
        switch (k) {
            case "nav_home": return "Home";
            case "nav_settings": return "Settings";
            case "nav_sound": return "Sound";
            case "nav_about": return "About";
            case "nav_exit": return "Exit";
            case "title_settings": return "Settings";
            case "sec_display": return "Display Settings";
            case "widescreen_title": return "Wide Screen Mode";
            case "widescreen_sub": return "Enable for a wider display";
            case "res_title": return "Resolution";
            case "res_sub": return "Select your screen resolution";
            case "lang_title": return "Language";
            case "lang_sub": return "Select launcher display language";
            case "gamepad_title": return "Enable Gamepad";
            case "gamepad_sub": return "Use external controller / gamepad in-game";
            case "emulator_title": return "Enable Emulator";
            case "emulator_sub": return "Allow external keyboard & mouse / emulator input";
            case "info_apply": return "These settings will be applied when the game starts.";
            case "title_sound": return "Sound";
            case "sub_sound": return "Adjust in-game sound settings.";
            case "music_title": return "Music";
            case "music_sub": return "Enable or disable download music";
            case "mic_title": return "Microphone";
            case "mic_sub": return "Enable in-game microphone";
            case "title_about": return "About";
            case "sub_about": return "Server information and rules.";
            case "rules_title": return "Prohibitions";
            case "rule_1": return "Do not modify the system.";
            case "rule_2": return "Do not manipulate the system.";
            case "rule_3": return "Do not damage the server.";
            case "rule_4": return "Do not use cheats, hacks, or illegal programs.";
            case "rule_5": return "Do not exploit bugs for unfair advantage.";
            case "commit_title": return "REDOVA Commitment";
            case "commit_body": return "Let's play fairly, respectfully, and honestly so REDOVA ONLINE remains a safe and comfortable place to play.";
            case "btn_reset": return "Reset";
            case "btn_save": return "Save";
            case "toast_reset": return "Settings restored to default";
            case "toast_saved": return "Settings saved";
            case "lobby_settings": return "Settings";
            case "lobby_play": return "PLAY";
            case "lobby_update": return "UPDATE";
            case "lobby_offline_title": return "Offline Server";
            case "lobby_offline_sub": return "Offline mode";
            case "char_title": return "CHARACTER INFO";
            case "char_name": return "NAME";
            case "char_hint": return "Enter name...";
            case "char_country": return "REGION";
            case "char_confirm": return "CONFIRM";
            case "char_back": return "BACK";
            case "char_empty": return "Please enter a character name first.";
            case "upd_prep": return "Preparing...";
            case "upd_game": return "Updating game";
            case "upd_files": return "Updating files";
            case "upd_wait": return "Please wait until data installation finishes.";
            case "upd_done": return "Update complete";
            case "on": return "ON";
            case "off": return "OFF";
            default: return k;
        }
    }

    private static String ar(String k) {
        switch (k) {
            case "nav_home": return "الرئيسية";
            case "nav_settings": return "الإعدادات";
            case "nav_sound": return "الصوت";
            case "nav_about": return "حول";
            case "nav_exit": return "خروج";
            case "title_settings": return "الإعدادات";
            case "sec_display": return "إعدادات العرض";
            case "widescreen_title": return "وضع الشاشة العريضة";
            case "widescreen_sub": return "تفعيل لعرض أوسع";
            case "res_title": return "الدقة";
            case "res_sub": return "اختر دقة الشاشة";
            case "lang_title": return "اللغة";
            case "lang_sub": return "اختر لغة واجهة المشغّل";
            case "gamepad_title": return "تفعيل يد التحكم";
            case "gamepad_sub": return "استخدام يد التحكم الخارجية داخل اللعبة";
            case "emulator_title": return "تفعيل المحاكي";
            case "emulator_sub": return "السماح بإدخال لوحة المفاتيح والماوس / المحاكي";
            case "info_apply": return "سيتم تطبيق هذه الإعدادات عند تشغيل اللعبة.";
            case "title_sound": return "الصوت";
            case "sub_sound": return "ضبط إعدادات الصوت داخل اللعبة.";
            case "music_title": return "الموسيقى";
            case "music_sub": return "تشغيل أو إيقاف موسيقى التنزيل";
            case "mic_title": return "الميكروفون";
            case "mic_sub": return "تفعيل الميكروفون داخل اللعبة";
            case "title_about": return "حول";
            case "sub_about": return "معلومات وقوانين السيرفر.";
            case "rules_title": return "المحظورات";
            case "rule_1": return "يُمنع تعديل النظام.";
            case "rule_2": return "يُمنع التلاعب بالنظام.";
            case "rule_3": return "يُمنع تخريب السيرفر.";
            case "rule_4": return "يُمنع استخدام الغش أو البرامج غير القانونية.";
            case "rule_5": return "يُمنع استغلال الأخطاء للحصول على ميزة غير عادلة.";
            case "commit_title": return "التزام REDOVA";
            case "commit_body": return "لنلعب بنزاهة وروح رياضية واحترام متبادل لتبقى REDOVA ONLINE مكاناً آمناً وممتعاً للجميع.";
            case "btn_reset": return "إعادة";
            case "btn_save": return "حفظ";
            case "toast_reset": return "تمت استعادة الإعدادات الافتراضية";
            case "toast_saved": return "تم حفظ الإعدادات";
            case "lobby_settings": return "الإعدادات";
            case "lobby_play": return "العب";
            case "lobby_update": return "تحديث";
            case "lobby_offline_title": return "سيرفر أوفلاين";
            case "lobby_offline_sub": return "وضع الأوفلاين";
            case "char_title": return "معلومات الشخصية";
            case "char_name": return "الاسم";
            case "char_hint": return "أدخل الاسم...";
            case "char_country": return "المنطقة";
            case "char_confirm": return "تأكيد";
            case "char_back": return "رجوع";
            case "char_empty": return "يرجى إدخال اسم الشخصية أولاً.";
            case "upd_prep": return "جاري التحضير...";
            case "upd_game": return "تحديث اللعبة";
            case "upd_files": return "تحديث الملفات";
            case "upd_wait": return "يرجى الانتظار حتى يكتمل تثبيت البيانات.";
            case "upd_done": return "اكتمل التحديث";
            case "on": return "ON";
            case "off": return "OFF";
            default: return k;
        }
    }

    private static String pt(String k) {
        switch (k) {
            case "nav_home": return "Início";
            case "nav_settings": return "Configurações";
            case "nav_sound": return "Som";
            case "nav_about": return "Sobre";
            case "nav_exit": return "Sair";
            case "title_settings": return "Configurações";
            case "sec_display": return "Configurações de Tela";
            case "widescreen_title": return "Modo Widescreen";
            case "widescreen_sub": return "Ative para uma tela mais ampla";
            case "res_title": return "Resolução";
            case "res_sub": return "Escolha a resolução da sua tela";
            case "lang_title": return "Idioma";
            case "lang_sub": return "Escolha o idioma do launcher";
            case "gamepad_title": return "Ativar Gamepad";
            case "gamepad_sub": return "Usar controle / gamepad externo no jogo";
            case "emulator_title": return "Ativar Emulador";
            case "emulator_sub": return "Permitir teclado e mouse externos / emulador";
            case "info_apply": return "Estas configurações serão aplicadas ao iniciar o jogo.";
            case "title_sound": return "Som";
            case "sub_sound": return "Ajuste as configurações de som no jogo.";
            case "music_title": return "Música";
            case "music_sub": return "Ativar ou desativar música durante o download";
            case "mic_title": return "Microfone";
            case "mic_sub": return "Ativar microfone no jogo";
            case "title_about": return "Sobre";
            case "sub_about": return "Informações e regras do servidor.";
            case "rules_title": return "Proibições";
            case "rule_1": return "É proibido modificar o sistema.";
            case "rule_2": return "É proibido manipular o sistema.";
            case "rule_3": return "É proibido danificar o servidor.";
            case "rule_4": return "É proibido usar cheats, hacks ou programas ilegais.";
            case "rule_5": return "É proibido explorar bugs para vantagem injusta.";
            case "commit_title": return "Compromisso REDOVA";
            case "commit_body": return "Vamos jogar com honestidade, esportividade e respeito para que o REDOVA ONLINE seja um lugar seguro e agradável.";
            case "btn_reset": return "Redefinir";
            case "btn_save": return "Salvar";
            case "toast_reset": return "Configurações restauradas para o padrão";
            case "toast_saved": return "Configurações salvas";
            case "lobby_settings": return "Configurações";
            case "lobby_play": return "JOGAR";
            case "lobby_update": return "ATUALIZAR";
            case "lobby_offline_title": return "Servidor Offline";
            case "lobby_offline_sub": return "Modo offline";
            case "char_title": return "INFO PERSONAGEM";
            case "char_name": return "NOME";
            case "char_hint": return "Digite o nome...";
            case "char_country": return "REGIÃO";
            case "char_confirm": return "CONFIRMAR";
            case "char_back": return "VOLTAR";
            case "char_empty": return "Digite um nome de personagem primeiro.";
            case "upd_prep": return "Preparando...";
            case "upd_game": return "Atualizando jogo";
            case "upd_files": return "Atualizando arquivos";
            case "upd_wait": return "Aguarde a conclusão da instalação dos dados.";
            case "upd_done": return "Atualização concluída";
            case "on": return "ON";
            case "off": return "OFF";
            default: return k;
        }
    }

    private static String ru(String k) {
        switch (k) {
            case "nav_home": return "Главная";
            case "nav_settings": return "Настройки";
            case "nav_sound": return "Звук";
            case "nav_about": return "О сервере";
            case "nav_exit": return "Выход";
            case "title_settings": return "Настройки";
            case "sec_display": return "Настройки экрана";
            case "widescreen_title": return "Широкий экран";
            case "widescreen_sub": return "Включите для более широкого обзора";
            case "res_title": return "Разрешение";
            case "res_sub": return "Выберите разрешение экрана";
            case "lang_title": return "Язык";
            case "lang_sub": return "Выберите язык интерфейса лаунчера";
            case "gamepad_title": return "Включить геймпад";
            case "gamepad_sub": return "Использовать внешний контроллер / геймпад в игре";
            case "emulator_title": return "Включить эмулятор";
            case "emulator_sub": return "Разрешить внешнюю клавиатуру, мышь и эмулятор";
            case "info_apply": return "Настройки применятся при запуске игры.";
            case "title_sound": return "Звук";
            case "sub_sound": return "Настройте параметры звука в игре.";
            case "music_title": return "Музыка";
            case "music_sub": return "Включить или выключить музыку при загрузке";
            case "mic_title": return "Микрофон";
            case "mic_sub": return "Включить микрофон в игре";
            case "title_about": return "О сервере";
            case "sub_about": return "Информация и правила сервера.";
            case "rules_title": return "Запрещено";
            case "rule_1": return "Запрещено изменять систему.";
            case "rule_2": return "Запрещено манипулировать системой.";
            case "rule_3": return "Запрещено вредить серверу.";
            case "rule_4": return "Запрещено использовать читы и незаконные программы.";
            case "rule_5": return "Запрещено использовать баги ради нечестного преимущества.";
            case "commit_title": return "Обязательство REDOVA";
            case "commit_body": return "Играйте честно и уважительно, чтобы REDOVA ONLINE оставался безопасным и комфортным местом для игры.";
            case "btn_reset": return "Сброс";
            case "btn_save": return "Сохранить";
            case "toast_reset": return "Настройки сброшены";
            case "toast_saved": return "Настройки сохранены";
            case "lobby_settings": return "Настройки";
            case "lobby_play": return "ИГРАТЬ";
            case "lobby_update": return "ОБНОВИТЬ";
            case "lobby_offline_title": return "Офлайн сервер";
            case "lobby_offline_sub": return "Офлайн режим";
            case "char_title": return "ПЕРСОНАЖ";
            case "char_name": return "ИМЯ";
            case "char_hint": return "Введите имя...";
            case "char_country": return "РЕГИОН";
            case "char_confirm": return "ПОДТВЕРДИТЬ";
            case "char_back": return "НАЗАД";
            case "char_empty": return "Сначала введите имя персонажа.";
            case "upd_prep": return "Подготовка...";
            case "upd_game": return "Обновление игры";
            case "upd_files": return "Обновление файлов";
            case "upd_wait": return "Подождите завершения установки данных.";
            case "upd_done": return "Обновление завершено";
            case "on": return "ON";
            case "off": return "OFF";
            default: return k;
        }
    }
}
