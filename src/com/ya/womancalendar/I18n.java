package com.ya.womancalendar;

import java.util.HashMap;
import java.util.Map;

/**
 * UI localization. Pure Java (no Android imports) so it is unit-testable on the JVM.
 * Language order: 0 ru, 1 en, 2 de, 3 fr, 4 es, 5 pt, 6 it, 7 tr, 8 pl, 9 nl, 10 uk.
 * The first four languages are passed inline at call sites (tr(ru, en, de, fr));
 * the rest are looked up by the English string in EXTRA below.
 */
public final class I18n {
    private I18n() {}

    public static final String[] LANG_CODES =
            {"ru", "en", "de", "fr", "es", "pt", "it", "tr", "pl", "nl", "uk"};
    public static final String[] LANG_NAMES =
            {"Русский", "English", "Deutsch", "Français", "Español", "Português",
             "Italiano", "Türkçe", "Polski", "Nederlands", "Українська"};
    public static final int FALLBACK = 1; // English

    /**
     * Language resolution: a manually saved choice always wins; otherwise the
     * device language is used when supported; otherwise English fallback.
     */
    public static int resolveLanguage(String savedCode, String deviceCode) {
        int saved = indexOf(savedCode);
        if (saved >= 0) return saved;
        int device = indexOf(deviceCode);
        if (device >= 0) return device;
        return FALLBACK;
    }

    private static int indexOf(String code) {
        if (code == null) return -1;
        String c = code.trim().toLowerCase(java.util.Locale.ROOT);
        int dash = c.indexOf('-');
        if (dash > 0) c = c.substring(0, dash);
        int under = c.indexOf('_');
        if (under > 0) c = c.substring(0, under);
        for (int i = 0; i < LANG_CODES.length; i++) {
            if (LANG_CODES[i].equals(c)) return i;
        }
        return -1;
    }

    /** Translate for languages beyond ru/en/de/fr, keyed by the English text. */
    public static String extra(int lang, String english) {
        if (lang < 4 || lang >= LANG_CODES.length) return english;
        String[] row = EXTRA.get(english);
        if (row == null) return english;
        String value = row[lang - 4];
        return value == null || value.isEmpty() ? english : value;
    }

    // Columns: es, pt, it, tr, pl, nl, uk
    private static final Map<String, String[]> EXTRA = new HashMap<>();
    private static void put(String en, String es, String pt, String it, String tr,
                            String pl, String nl, String uk) {
        EXTRA.put(en, new String[]{es, pt, it, tr, pl, nl, uk});
    }

    static {
        put("My Calendar", "Mi calendario", "Meu calendário", "Il mio calendario",
                "Takvimim", "Mój kalendarz", "Mijn kalender", "Мій календар");
        put("Today", "Hoy", "Hoje", "Oggi", "Bugün", "Dzisiaj", "Vandaag", "Сьогодні");
        put("Years", "Años", "Anos", "Anni", "Yıllar", "Lata", "Jaren", "Роки");
        put("Months", "Meses", "Meses", "Mesi", "Aylar", "Miesiące", "Maanden", "Місяці");
        put("Home", "Inicio", "Início", "Inizio", "Ana sayfa", "Główna", "Start", "Головна");
        put("Calendar", "Calendario", "Calendário", "Calendario", "Takvim",
                "Kalendarz", "Kalender", "Календар");
        put("Settings", "Ajustes", "Definições", "Impostazioni", "Ayarlar",
                "Ustawienia", "Instellingen", "Налаштування");
        put("Note for today", "Nota de hoy", "Nota de hoje", "Nota di oggi",
                "Bugünün notu", "Notatka na dziś", "Notitie voor vandaag", "Нотатка на сьогодні");
        put("Mark the first and last day of your period in the calendar — the cycle day and forecast will appear here.",
                "Marca el primer y el último día de tu periodo en el calendario: aquí aparecerán el día del ciclo y la previsión.",
                "Marque o primeiro e o último dia da sua menstruação no calendário — o dia do ciclo e a previsão aparecerão aqui.",
                "Segna il primo e l'ultimo giorno del ciclo nel calendario: qui appariranno il giorno del ciclo e la previsione.",
                "Takvimde regl döneminizin ilk ve son gününü işaretleyin — döngü günü ve tahmin burada görünecek.",
                "Zaznacz w kalendarzu pierwszy i ostatni dzień miesiączki — tutaj pojawią się dzień cyklu i prognoza.",
                "Markeer de eerste en laatste dag van je menstruatie in de kalender — de cyclusdag en voorspelling verschijnen hier.",
                "Позначте перший і останній день місячних у календарі — тут з'являться день циклу та прогноз.");
        put("Days left: ", "Días restantes: ", "Dias restantes: ", "Giorni rimanenti: ",
                "Kalan gün: ", "Pozostało dni: ", "Dagen over: ", "Залишилося днів: ");
        put("Expected start: ", "Inicio previsto: ", "Início previsto: ",
                "Inizio previsto: ", "Beklenen başlangıç: ", "Przewidywany początek: ",
                "Verwachte start: ", "Очікуваний початок: ");
        put("Forecast start: ", "Inicio previsto: ", "Início previsto: ", "Inizio previsto: ",
                "Tahmini başlangıç: ", "Przewidywany początek: ", "Voorspelde start: ",
                "Прогнозний початок: ");
        put("Last start: ", "Último inicio: ", "Último início: ", "Ultimo inizio: ",
                "Son başlangıç: ", "Ostatni początek: ", "Laatste start: ", "Останній початок: ");
        put("Mark one more period to see a forecast.",
                "Marca un periodo más para ver la previsión.",
                "Marque mais um período para ver a previsão.",
                "Segna un altro ciclo per vedere la previsione.",
                "Tahmini görmek için bir dönem daha işaretleyin.",
                "Zaznacz jeszcze jedną miesiączkę, aby zobaczyć prognozę.",
                "Markeer nog een menstruatie om een voorspelling te zien.",
                "Позначте ще один період — з'явиться прогноз.");
        put("Mark one more period to see a forecast",
                "Marca un periodo más para ver la previsión",
                "Marque mais um período para ver a previsão",
                "Segna un altro ciclo per vedere la previsione",
                "Tahmini görmek için bir dönem daha işaretleyin",
                "Zaznacz jeszcze jedną miesiączkę, aby zobaczyć prognozę",
                "Markeer nog een menstruatie om een voorspelling te zien",
                "Позначте ще один період — з'явиться прогноз");
        put("Average cycle: ", "Ciclo medio: ", "Ciclo médio: ", "Ciclo medio: ",
                "Ortalama döngü: ", "Średni cykl: ", "Gemiddelde cyclus: ", "Середній цикл: ");
        put("Average length: ", "Duración media: ", "Duração média: ", "Durata media: ",
                "Ortalama süre: ", "Średnia długość: ", "Gemiddelde duur: ", "Середня тривалість: ");
        put(" days", " días", " dias", " giorni", " gün", " dni", " dagen", " дн.");
        put("Cycle day", "Día del ciclo", "Dia do ciclo", "Giorno del ciclo",
                "Döngü günü", "Dzień cyklu", "Cyclusdag", "День циклу");
        put("mark days\nin the calendar", "marca los días\nen el calendario",
                "marque os dias\nno calendário", "segna i giorni\nnel calendario",
                "günleri takvimde\nişaretleyin", "zaznacz dni\nw kalendarzu",
                "markeer dagen\nin de kalender", "позначте дні\nу календарі");
        put("First day: ", "Primer día: ", "Primeiro dia: ", "Primo giorno: ",
                "İlk gün: ", "Pierwszy dzień: ", "Eerste dag: ", "Перший день: ");
        put("Choose the last day (same day = one day; tap here to cancel)",
                "Elige el último día (el mismo día = un día; toca aquí para cancelar)",
                "Escolha o último dia (mesmo dia = um dia; toque aqui para cancelar)",
                "Scegli l'ultimo giorno (stesso giorno = un giorno; tocca qui per annullare)",
                "Son günü seçin (aynı gün = bir gün; iptal için buraya dokunun)",
                "Wybierz ostatni dzień (ten sam dzień = jeden dzień; dotknij tutaj, aby anulować)",
                "Kies de laatste dag (zelfde dag = één dag; tik hier om te annuleren)",
                "Виберіть останній день (той самий день — один день, скасування — натискання сюди)");
        put("Tap the first day of your period in the calendar",
                "Toca el primer día de tu periodo en el calendario",
                "Toque no primeiro dia da sua menstruação no calendário",
                "Tocca il primo giorno del ciclo nel calendario",
                "Takvimde regl döneminizin ilk gününe dokunun",
                "Dotknij w kalendarzu pierwszego dnia miesiączki",
                "Tik in de kalender op de eerste dag van je menstruatie",
                "Натисніть на перший день місячних у календарі");
        put("Calendar. Tap the first and last day of your period.",
                "Calendario. Toca el primer y el último día de tu periodo.",
                "Calendário. Toque no primeiro e no último dia da sua menstruação.",
                "Calendario. Tocca il primo e l'ultimo giorno del ciclo.",
                "Takvim. Regl döneminizin ilk ve son gününe dokunun.",
                "Kalendarz. Dotknij pierwszego i ostatniego dnia miesiączki.",
                "Kalender. Tik op de eerste en laatste dag van je menstruatie.",
                "Календар. Натисніть на перший і останній день місячних.");
        put("Mark %d days?", "¿Marcar %d días?", "Marcar %d dias?", "Segnare %d giorni?",
                "%d gün işaretlensin mi?", "Zaznaczyć %d dni?", "%d dagen markeren?",
                "Позначити %d днів?");
        put("From %s to %s is a long period. Mark all these days?",
                "Del %s al %s es un periodo largo. ¿Marcar todos estos días?",
                "De %s a %s é um período longo. Marcar todos esses dias?",
                "Da %s a %s è un periodo lungo. Segnare tutti questi giorni?",
                "%s ile %s arası uzun bir dönem. Tüm bu günler işaretlensin mi?",
                "Od %s do %s to długi okres. Zaznaczyć wszystkie te dni?",
                "Van %s tot %s is een lange periode. Al deze dagen markeren?",
                "З %s по %s — це довгий період. Позначити всі ці дні?");
        put("Mark", "Marcar", "Marcar", "Segna", "İşaretle", "Zaznacz", "Markeren", "Позначити");
        put("Cancel", "Cancelar", "Cancelar", "Annulla", "İptal", "Anuluj",
                "Annuleren", "Скасувати");
        put("Delete marking?", "¿Eliminar la marca?", "Excluir a marcação?",
                "Eliminare la marcatura?", "İşaret silinsin mi?", "Usunąć zaznaczenie?",
                "Markering verwijderen?", "Видалити позначку?");
        put("The period from %s to %s will be deleted entirely.",
                "El periodo del %s al %s se eliminará por completo.",
                "O período de %s a %s será excluído por completo.",
                "Il periodo da %s a %s verrà eliminato completamente.",
                "%s ile %s arasındaki dönem tamamen silinecek.",
                "Okres od %s do %s zostanie całkowicie usunięty.",
                "De periode van %s tot %s wordt volledig verwijderd.",
                "Період з %s по %s буде видалено повністю.");
        put("Delete", "Eliminar", "Excluir", "Elimina", "Sil", "Usuń",
                "Verwijderen", "Видалити");
        put("First-day selection cancelled", "Selección del primer día cancelada",
                "Seleção do primeiro dia cancelada", "Selezione del primo giorno annullata",
                "İlk gün seçimi iptal edildi", "Anulowano wybór pierwszego dnia",
                "Selectie van eerste dag geannuleerd", "Вибір першого дня скасовано");
        put("Short note", "Nota breve", "Nota curta", "Nota breve", "Kısa not",
                "Krótka notatka", "Korte notitie", "Коротка нотатка");
        put("Note: ", "Nota: ", "Nota: ", "Nota: ", "Not: ", "Notatka: ",
                "Notitie: ", "Нотатка: ");
        put("Save", "Guardar", "Guardar", "Salva", "Kaydet", "Zapisz",
                "Opslaan", "Зберегти");
        put("Export backup (Google Drive etc.)", "Exportar copia (Google Drive, etc.)",
                "Exportar cópia (Google Drive etc.)", "Esporta backup (Google Drive ecc.)",
                "Yedeği dışa aktar (Google Drive vb.)", "Eksportuj kopię (Google Drive itd.)",
                "Back-up exporteren (Google Drive enz.)", "Експорт копії (у Google Drive тощо)");
        put("Import backup", "Importar copia", "Importar cópia", "Importa backup",
                "Yedeği içe aktar", "Importuj kopię", "Back-up importeren", "Імпорт копії");
        put("Language", "Idioma", "Idioma", "Lingua", "Dil", "Język", "Taal", "Мова");
        put("About", "Acerca de", "Sobre", "Informazioni", "Hakkında", "O aplikacji",
                "Over", "Про застосунок");
        put("Woman Calendar", "Calendario femenino", "Calendário feminino",
                "Calendario femminile", "Kadın Takvimi", "Kalendarz kobiecy",
                "Vrouwenkalender", "Жіночий календар");
        put("Version 1.6.8. Data is stored only on the phone and in the Google backup if it is enabled. No ads, no accounts, no internet.",
                "Versión 1.6.8. Los datos se guardan solo en el teléfono y en la copia de seguridad de Google, si está activada. Sin anuncios, sin cuentas, sin internet.",
                "Versão 1.6.8. Os dados ficam apenas no telefone e na cópia de segurança do Google, se estiver ativada. Sem anúncios, sem contas, sem internet.",
                "Versione 1.6.8. I dati sono conservati solo sul telefono e nel backup Google, se attivo. Niente pubblicità, niente account, niente internet.",
                "Sürüm 1.6.8. Veriler yalnızca telefonda ve etkinse Google yedeğinde saklanır. Reklam yok, hesap yok, internet yok.",
                "Wersja 1.6.8. Dane są przechowywane tylko w telefonie i w kopii zapasowej Google, jeśli jest włączona. Bez reklam, kont i internetu.",
                "Versie 1.6.8. Gegevens worden alleen op de telefoon bewaard en in de Google-back-up als die is ingeschakeld. Geen advertenties, geen accounts, geen internet.",
                "Версія 1.6.8. Дані зберігаються лише на телефоні та в резервній копії Google, якщо вона ввімкнена. Без реклами, акаунтів та інтернету.");
        put("OK", "Entendido", "OK", "OK", "Tamam", "OK", "OK", "Зрозуміло");
        put("Could not read saved data", "No se pudieron leer los datos guardados",
                "Não foi possível ler os dados guardados", "Impossibile leggere i dati salvati",
                "Kaydedilen veriler okunamadı", "Nie udało się odczytać zapisanych danych",
                "Kon opgeslagen gegevens niet lezen", "Не вдалося прочитати збережені дані");
        put("Save error", "Error al guardar", "Erro ao guardar", "Errore di salvataggio",
                "Kaydetme hatası", "Błąd zapisu", "Opslagfout", "Помилка збереження");
        put("No app available to save the file", "No hay aplicación para guardar el archivo",
                "Nenhuma aplicação para guardar o ficheiro", "Nessuna app per salvare il file",
                "Dosyayı kaydetmek için uygulama yok", "Brak aplikacji do zapisania pliku",
                "Geen app om het bestand op te slaan", "Немає застосунку для збереження файлу");
        put("No app available to choose a file", "No hay aplicación para elegir el archivo",
                "Nenhuma aplicação para escolher o ficheiro", "Nessuna app per scegliere il file",
                "Dosya seçmek için uygulama yok", "Brak aplikacji do wyboru pliku",
                "Geen app om een bestand te kiezen", "Немає застосунку для вибору файлу");
        put("Backup saved", "Copia guardada", "Cópia guardada", "Backup salvato",
                "Yedek kaydedildi", "Kopia zapisana", "Back-up opgeslagen", "Копію збережено");
        put("Could not save the backup", "No se pudo guardar la copia",
                "Não foi possível guardar a cópia", "Impossibile salvare il backup",
                "Yedek kaydedilemedi", "Nie udało się zapisać kopii",
                "Kon de back-up niet opslaan", "Не вдалося зберегти копію");
        put("The file contains %d marked days. Merge with current data or replace it completely?",
                "El archivo contiene %d días marcados. ¿Combinar con los datos actuales o reemplazarlos por completo?",
                "O ficheiro contém %d dias marcados. Combinar com os dados atuais ou substituí-los completamente?",
                "Il file contiene %d giorni segnati. Unire ai dati attuali o sostituirli completamente?",
                "Dosya %d işaretli gün içeriyor. Mevcut verilerle birleştirilsin mi yoksa tamamen değiştirilsin mi?",
                "Plik zawiera %d zaznaczonych dni. Połączyć z bieżącymi danymi czy zastąpić je całkowicie?",
                "Het bestand bevat %d gemarkeerde dagen. Samenvoegen met huidige gegevens of volledig vervangen?",
                "У файлі позначено днів: %d. Об'єднати з поточними даними чи замінити їх повністю?");
        put("Merge", "Combinar", "Combinar", "Unisci", "Birleştir", "Połącz",
                "Samenvoegen", "Об'єднати");
        put("Replace all", "Reemplazar todo", "Substituir tudo", "Sostituisci tutto",
                "Tümünü değiştir", "Zastąp wszystko", "Alles vervangen", "Замінити все");
        put("This is not a calendar backup file", "Este no es un archivo de copia del calendario",
                "Este não é um ficheiro de cópia do calendário",
                "Questo non è un file di backup del calendario",
                "Bu bir takvim yedek dosyası değil", "To nie jest plik kopii kalendarza",
                "Dit is geen kalenderback-upbestand", "Це не файл копії календаря");
        put("Data merged", "Datos combinados", "Dados combinados", "Dati uniti",
                "Veriler birleştirildi", "Dane połączone", "Gegevens samengevoegd",
                "Дані об'єднано");
        put("Data replaced", "Datos reemplazados", "Dados substituídos", "Dati sostituiti",
                "Veriler değiştirildi", "Dane zastąpione", "Gegevens vervangen", "Дані замінено");
        put("Import error", "Error de importación", "Erro de importação",
                "Errore di importazione", "İçe aktarma hatası", "Błąd importu",
                "Importfout", "Помилка імпорту");
        // Settings page / donation (new in 1.6)
        put("Backup", "Copia de seguridad", "Cópia de segurança", "Backup", "Yedek",
                "Kopia zapasowa", "Back-up", "Резервна копія");
        put("Save a copy of your marks and notes to a file",
                "Guarda una copia de tus marcas y notas en un archivo",
                "Guarde uma cópia das suas marcações e notas num ficheiro",
                "Salva una copia dei segni e delle note in un file",
                "İşaretlerinizin ve notlarınızın bir kopyasını dosyaya kaydedin",
                "Zapisz kopię zaznaczeń i notatek do pliku",
                "Bewaar een kopie van je markeringen en notities in een bestand",
                "Збережіть копію позначок і нотаток у файл");
        put("Restore marks and notes from a backup file",
                "Restaura marcas y notas desde un archivo de copia",
                "Restaure marcações e notas de um ficheiro de cópia",
                "Ripristina segni e note da un file di backup",
                "İşaretleri ve notları yedek dosyasından geri yükleyin",
                "Przywróć zaznaczenia i notatki z pliku kopii",
                "Herstel markeringen en notities uit een back-upbestand",
                "Відновіть позначки й нотатки з файлу копії");
        put("Interface language", "Idioma de la interfaz", "Idioma da interface",
                "Lingua dell'interfaccia", "Arayüz dili", "Język interfejsu",
                "Interfacetaal", "Мова інтерфейсу");
        put("Support the author", "Apoya al autor", "Apoie o autor", "Sostieni l'autore",
                "Yazarı destekleyin", "Wesprzyj autora", "Steun de auteur", "Підтримати автора");
        put("Enjoying the app? Treat the author to a cup of coffee",
                "¿Te gusta la aplicación? Invita al autor a un café",
                "Gosta da aplicação? Ofereça um café ao autor",
                "Ti piace l'app? Offri un caffè all'autore",
                "Uygulamayı beğendiniz mi? Yazara bir kahve ısmarlayın",
                "Podoba Ci się aplikacja? Postaw autorowi kawę",
                "Bevalt de app? Trakteer de auteur op een kop koffie",
                "Сподобався застосунок? Пригостіть автора чашкою кави");
        put("Treat to a coffee", "Invitar a un café", "Oferecer um café",
                "Offri un caffè", "Kahve ısmarla", "Postaw kawę", "Trakteer op koffie",
                "Пригостити кавою");
        put("The link will appear soon. Thank you for wanting to support the app!",
                "El enlace aparecerá pronto. ¡Gracias por querer apoyar la aplicación!",
                "A ligação aparecerá em breve. Obrigado por querer apoiar a aplicação!",
                "Il link apparirà presto. Grazie per voler sostenere l'app!",
                "Bağlantı yakında eklenecek. Uygulamayı desteklemek istediğiniz için teşekkürler!",
                "Link pojawi się wkrótce. Dziękujemy za chęć wsparcia aplikacji!",
                "De link verschijnt binnenkort. Bedankt dat je de app wilt steunen!",
                "Посилання скоро з'явиться. Дякуємо, що хочете підтримати застосунок!");
        put("Could not open the link", "No se pudo abrir el enlace",
                "Não foi possível abrir a ligação", "Impossibile aprire il link",
                "Bağlantı açılamadı", "Nie udało się otworzyć linku",
                "Kon de link niet openen", "Не вдалося відкрити посилання");
        // Theme (new in 1.6.7)
        put("Appearance", "Apariencia", "Aparência", "Aspetto", "Görünüm",
                "Wygląd", "Weergave", "Оформлення");
        put("Theme", "Tema", "Tema", "Tema", "Tema", "Motyw", "Thema", "Тема");
        put("Light, dark or system", "Claro, oscuro o del sistema",
                "Claro, escuro ou do sistema", "Chiaro, scuro o di sistema",
                "Açık, koyu veya sistem", "Jasny, ciemny lub systemowy",
                "Licht, donker of systeem", "Світла, темна або системна");
        put("Light", "Claro", "Claro", "Chiaro", "Açık", "Jasny", "Licht", "Світла");
        put("Dark", "Oscuro", "Escuro", "Scuro", "Koyu", "Ciemny", "Donker", "Темна");
        put("System", "Sistema", "Sistema", "Sistema", "Sistem", "Systemowy",
                "Systeem", "Системна");
        put("Data stays on your phone. No ads, no accounts, no internet.",
                "Los datos se quedan en tu teléfono. Sin anuncios, sin cuentas, sin internet.",
                "Os dados ficam no seu telefone. Sem anúncios, sem contas, sem internet.",
                "I dati restano sul tuo telefono. Niente pubblicità, niente account, niente internet.",
                "Veriler telefonunuzda kalır. Reklam yok, hesap yok, internet yok.",
                "Dane zostają w Twoim telefonie. Bez reklam, kont i internetu.",
                "Gegevens blijven op je telefoon. Geen advertenties, geen accounts, geen internet.",
                "Дані залишаються на вашому телефоні. Без реклами, акаунтів та інтернету.");
    }

    public static final String[][] MONTHS = {
            {"Январь","Февраль","Март","Апрель","Май","Июнь","Июль","Август","Сентябрь","Октябрь","Ноябрь","Декабрь"},
            {"January","February","March","April","May","June","July","August","September","October","November","December"},
            {"Januar","Februar","März","April","Mai","Juni","Juli","August","September","Oktober","November","Dezember"},
            {"Janvier","Février","Mars","Avril","Mai","Juin","Juillet","Août","Septembre","Octobre","Novembre","Décembre"},
            {"Enero","Febrero","Marzo","Abril","Mayo","Junio","Julio","Agosto","Septiembre","Octubre","Noviembre","Diciembre"},
            {"Janeiro","Fevereiro","Março","Abril","Maio","Junho","Julho","Agosto","Setembro","Outubro","Novembro","Dezembro"},
            {"Gennaio","Febbraio","Marzo","Aprile","Maggio","Giugno","Luglio","Agosto","Settembre","Ottobre","Novembre","Dicembre"},
            {"Ocak","Şubat","Mart","Nisan","Mayıs","Haziran","Temmuz","Ağustos","Eylül","Ekim","Kasım","Aralık"},
            {"Styczeń","Luty","Marzec","Kwiecień","Maj","Czerwiec","Lipiec","Sierpień","Wrzesień","Październik","Listopad","Grudzień"},
            {"Januari","Februari","Maart","April","Mei","Juni","Juli","Augustus","September","Oktober","November","December"},
            {"Січень","Лютий","Березень","Квітень","Травень","Червень","Липень","Серпень","Вересень","Жовтень","Листопад","Грудень"}};
    public static final String[][] MONTHS_GEN = {
            {"января","февраля","марта","апреля","мая","июня","июля","августа","сентября","октября","ноября","декабря"},
            {"January","February","March","April","May","June","July","August","September","October","November","December"},
            {"Januar","Februar","März","April","Mai","Juni","Juli","August","September","Oktober","November","Dezember"},
            {"janvier","février","mars","avril","mai","juin","juillet","août","septembre","octobre","novembre","décembre"},
            {"enero","febrero","marzo","abril","mayo","junio","julio","agosto","septiembre","octubre","noviembre","diciembre"},
            {"janeiro","fevereiro","março","abril","maio","junho","julho","agosto","setembro","outubro","novembro","dezembro"},
            {"gennaio","febbraio","marzo","aprile","maggio","giugno","luglio","agosto","settembre","ottobre","novembre","dicembre"},
            {"Ocak","Şubat","Mart","Nisan","Mayıs","Haziran","Temmuz","Ağustos","Eylül","Ekim","Kasım","Aralık"},
            {"stycznia","lutego","marca","kwietnia","maja","czerwca","lipca","sierpnia","września","października","listopada","grudnia"},
            {"januari","februari","maart","april","mei","juni","juli","augustus","september","oktober","november","december"},
            {"січня","лютого","березня","квітня","травня","червня","липня","серпня","вересня","жовтня","листопада","грудня"}};
    public static final String[][] WEEKDAYS = {
            {"Пн","Вт","Ср","Чт","Пт","Сб","Вс"},
            {"Mon","Tue","Wed","Thu","Fri","Sat","Sun"},
            {"Mo","Di","Mi","Do","Fr","Sa","So"},
            {"lun.","mar.","mer.","jeu.","ven.","sam.","dim."},
            {"lun","mar","mié","jue","vie","sáb","dom"},
            {"seg","ter","qua","qui","sex","sáb","dom"},
            {"lun","mar","mer","gio","ven","sab","dom"},
            {"Pzt","Sal","Çar","Per","Cum","Cmt","Paz"},
            {"pon","wt","śr","czw","pt","sob","niedz"},
            {"ma","di","wo","do","vr","za","zo"},
            {"пн","вт","ср","чт","пт","сб","нд"}};
    public static final String[][] WEEKDAYS_FULL = {
            {"понедельник","вторник","среда","четверг","пятница","суббота","воскресенье"},
            {"Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday"},
            {"Montag","Dienstag","Mittwoch","Donnerstag","Freitag","Samstag","Sonntag"},
            {"lundi","mardi","mercredi","jeudi","vendredi","samedi","dimanche"},
            {"lunes","martes","miércoles","jueves","viernes","sábado","domingo"},
            {"segunda-feira","terça-feira","quarta-feira","quinta-feira","sexta-feira","sábado","domingo"},
            {"lunedì","martedì","mercoledì","giovedì","venerdì","sabato","domenica"},
            {"Pazartesi","Salı","Çarşamba","Perşembe","Cuma","Cumartesi","Pazar"},
            {"poniedziałek","wtorek","środa","czwartek","piątek","sobota","niedziela"},
            {"maandag","dinsdag","woensdag","donderdag","vrijdag","zaterdag","zondag"},
            {"понеділок","вівторок","середа","четвер","п'ятниця","субота","неділя"}};
    public static final String[][] MONTHS_ABBR = {
            {"янв.","фев.","мар.","апр.","мая","июн.","июл.","авг.","сен.","окт.","ноя.","дек."},
            {"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"},
            {"Jan.","Feb.","März","Apr.","Mai","Juni","Juli","Aug.","Sep.","Okt.","Nov.","Dez."},
            {"janv.","févr.","mars","avr.","mai","juin","juil.","août","sept.","oct.","nov.","déc."},
            {"ene","feb","mar","abr","may","jun","jul","ago","sept","oct","nov","dic"},
            {"jan","fev","mar","abr","mai","jun","jul","ago","set","out","nov","dez"},
            {"gen","feb","mar","apr","mag","giu","lug","ago","set","ott","nov","dic"},
            {"Oca","Şub","Mar","Nis","May","Haz","Tem","Ağu","Eyl","Eki","Kas","Ara"},
            {"sty","lut","mar","kwi","maj","cze","lip","sie","wrz","paź","lis","gru"},
            {"jan","feb","mrt","apr","mei","jun","jul","aug","sep","okt","nov","dec"},
            {"січ","лют","бер","кві","тра","чер","лип","сер","вер","жов","лис","гру"}};

    /** "cycle day N" phrase per language (%d = day number). */
    public static final String[] CYCLE_DAY_PHRASE = {
            "%d-й день цикла", "cycle day %d", "Zyklustag %d", "jour %d du cycle",
            "día %d del ciclo", "dia %d do ciclo", "giorno %d del ciclo",
            "döngünün %d. günü", "%d. dzień cyklu", "cyclusdag %d", "%d-й день циклу"};
}
