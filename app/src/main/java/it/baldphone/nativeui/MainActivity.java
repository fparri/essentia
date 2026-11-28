// SPDX-License-Identifier: Apache-2.0
// Independent native reimplementation inspired by BaldPhone; see NOTICE and README.
package it.baldphone.nativeui;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.*;
import android.app.role.RoleManager;
import android.content.*;
import android.content.pm.*;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.*;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.*;
import android.provider.*;
import android.view.*;
import android.widget.*;
import android.text.InputType;
import android.text.TextWatcher;
import android.text.Editable;
import java.text.DateFormat;
import java.util.*;

/**
 * Native reimplementation of the accessible BaldPhone interaction model. 
 */
public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private LinearLayout root;
    private LinearLayout body;
    private LinearLayout bar;
    private TextView clock;
    private TextView date;
    private String screen = "home";
    private int bg;
    private int surface;
    private int ink;
    private int muted;
    private int accent;
    private int onAccent;
    private int line;
    private int danger;
    private float scale;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable ticker = new Runnable(){
        
        public void run() {
            refreshClock();
            handler.postDelayed(this, 1000);
        }
    };
    private static final int PICK_FAVORITE = 41;
    private static final int PICK_SOS1 = 42;
    private static final int PICK_SOS2 = 43;
    private static final int PICK_MEDIA = 44;
    private static final String[] KEYS = {"phone", "contacts", "message", "chat", "camera", "photo", "clock", "pill", "notes", "web", "maps", "apps", "notifications", "recent"};
    private static final String[] LABELS = {"Telefono", "Contatti", "Messaggi", "WhatsApp", "Fotocamera", "Foto", "Sveglie", "Promemoria", "Appunti", "Internet", "Mappe", "Tutte le app", "Notifiche", "Chiamate recenti"};
    private static final int[] ICONS = {R.drawable.ic_phone, R.drawable.ic_contacts, R.drawable.ic_message, R.drawable.ic_chat, R.drawable.ic_camera, R.drawable.ic_photo, R.drawable.ic_clock, R.drawable.ic_pill, R.drawable.ic_notes, R.drawable.ic_web, R.drawable.ic_pin, R.drawable.ic_apps, R.drawable.ic_notification, R.drawable.ic_phone};
    
    @Override
    public void onCreate(Bundle b) {
        prefs = getSharedPreferences("local", MODE_PRIVATE);
        setTheme(isDark() ? R.style.AppThemeDark : R.style.AppTheme);
        super.onCreate(b);
        ReminderStore.reschedule(this);
        // Android 13+ delivers both button and gesture back through the native dispatcher.
        if (Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::navigateBack);
        }
        openStart(getIntent());
    }
    
    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        setIntent(i);
        openStart(i);
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        handler.removeCallbacks(ticker);
        handler.post(ticker);
        if ("home".equals(screen)) refreshClock();
    }
    
    @Override
    protected void onPause() {
        handler.removeCallbacks(ticker);
        super.onPause();
    }
    
    private void openStart(Intent i) {
        if (i != null && "pill".equals(i.getStringExtra("screen"))) reminders(); else home();
    }
    
    private void navigateBack() {
        if (!"home".equals(screen)) home(); else if (!isTaskRoot()) finish();
    }
    
    // Legacy fallback only: Android 13+ uses the native callback registered in onCreate.
    // Lint cannot infer that the platform callback handles modern navigation.
    @SuppressLint("GestureBackNavigation")
    @Override
    public void onBackPressed() {
        if (Build.VERSION.SDK_INT < 33) navigateBack();
    }
    
    private boolean isDark() {
        String mode = prefs.getString("theme", "system");
        return "dark".equals(mode) || ("system".equals(mode) && (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES);
    }
    
    private int c(String s) {
        return Color.parseColor(s);
    }
    
    private int dp(float n) {
        return Math.round(n * getResources().getDisplayMetrics().density);
    }
    
    private void palette() {
        boolean dark = isDark();
        bg = c(dark ? "#101B19" : "#F4F7F5");
        surface = c(dark ? "#1B2A27" : "#FFFFFF");
        ink = c(dark ? "#F1F7F4" : "#142923");
        muted = c(dark ? "#B6C9C2" : "#465D54");
        accent = c(dark ? "#A1DFC7" : "#176653");
        onAccent = c(dark ? "#102D24" : "#FFFFFF");
        line = c(dark ? "#50645C" : "#CAD8D1");
        danger = c(dark ? "#FFB4AB" : "#B3261E");
        scale = prefs.getFloat("scale", 1.0F);
    }
    
    private GradientDrawable shape(int fill, int border, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(radius));
        if (border != 0) d.setStroke(dp(1), border);
        return d;
    }
    
    private void background(View v, int fill, int border, int radius) {
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(864070042), shape(fill, border, radius), null));
    }
    
    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }
    
    private LinearLayout horizontal() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }
    
    private TextView text(String s, float size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size * scale);
        t.setTextColor(color);
        t.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        return t;
    }
    
    private void add(LinearLayout parent, View v, int margin) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(margin);
        parent.addView(v, p);
    }
    
    private void heading(String s) {
        TextView t = text(s, 22, ink, true);
        if (Build.VERSION.SDK_INT >= 28) t.setAccessibilityHeading(true);
        add(body, t, 8);
    }
    
    private void info(String s) {
        add(body, text(s, 16, muted, false), 14);
    }
    
    private Button button(String s, int fill, int fg, Runnable run) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextSize(19 * scale);
        b.setTextColor(fg);
        b.setMinHeight(dp(58));
        b.setMinimumHeight(dp(58));
        b.setPadding(dp(15), dp(12), dp(15), dp(12));
        b.setGravity(Gravity.CENTER);
        background(b, fill, fill == surface ? line : 0, 18);
        b.setStateListAnimator(null);
        b.setOnClickListener((v)->run.run());
        return b;
    }
    
    private void action(String s, Runnable r) {
        add(body, button(s, surface, ink, r), 10);
    }
    
    private void primary(String s, Runnable r) {
        add(body, button(s, accent, onAccent, r), 12);
    }
    
    private void start(String name, String title) {
        screen = name;
        clock = null;
        date = null;
        palette();
        root = vertical();
        root.setBackgroundColor(bg);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        getWindow().getDecorView().setSystemUiVisibility(isDark() ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        if (Build.VERSION.SDK_INT >= 30) getWindow().setDecorFitsSystemWindows(false);
        root.setOnApplyWindowInsetsListener((v,in)->{
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets x = in.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                android.graphics.Insets y = in.getInsets(WindowInsets.Type.ime());
                v.setPadding(x.left, x.top, x.right, Math.max(x.bottom, y.bottom));
            } else v.setPadding(in.getSystemWindowInsetLeft(), in.getSystemWindowInsetTop(), in.getSystemWindowInsetRight(), in.getSystemWindowInsetBottom());
            return in;
        });
        bar = horizontal();
        bar.setPadding(dp(16), dp(8), dp(16), dp(8));
        if (!"home".equals(name)) {
            Button back = button("\u2039  Home", surface, ink, this::home);
            back.setContentDescription("Torna alla schermata principale");
            bar.addView(back, new LinearLayout.LayoutParams(-2, -2));
        }
        TextView titleView = text(title, 22, ink, true);
        if (Build.VERSION.SDK_INT >= 28) titleView.setAccessibilityHeading(true);
        titleView.setPadding(dp(10), 0, dp(6), 0);
        bar.addView(titleView, new LinearLayout.LayoutParams(0, -2, 1));
        if ("home".equals(name)) {
            Button settings = button("", surface, ink, this::settings);
            settings.setContentDescription("Impostazioni");
            Drawable gear = getDrawable(R.drawable.ic_settings).mutate();
            gear.setTint(accent);
            gear.setBounds(0, 0, dp(30), dp(30));
            settings.setCompoundDrawables(gear, null, null, null);
            settings.setMinWidth(dp(58));
            settings.setMinimumWidth(dp(58));
            bar.addView(settings, new LinearLayout.LayoutParams(-2, -2));
        }
        root.addView(bar, new LinearLayout.LayoutParams(-1, -2));
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        body = vertical();
        body.setPadding(dp(18), dp(6), dp(18), dp(20));
        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        root.requestApplyInsets();
    }
    
    private void refreshClock() {
        if (clock != null) clock.setText(android.text.format.DateFormat.getTimeFormat(this).format(new Date()));
        if (date != null) date.setText(DateFormat.getDateInstance(DateFormat.FULL, Locale.ITALIAN).format(new Date()));
    }
    
    private void home() {
        start("home", "BaldPhone");
        LinearLayout hero = vertical();
        hero.setPadding(dp(20), dp(15), dp(20), dp(17));
        hero.setBackground(shape(surface, line, 24));
        TextView eyebrow = text("OGGI", 12, accent, true);
        add(hero, eyebrow, 3);
        clock = text("", 48, ink, true);
        add(hero, clock, 0);
        date = text("", 18, muted, false);
        add(hero, date, 4);
        android.content.Intent battery = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (battery != null) {
            int level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int max = battery.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            if (level >= 0 && max > 0) add(hero, text("Batteria " + (100 * level / max) + "%", 15, muted, false), 0);
        }
        refreshClock();
        add(body, hero, 18);
        heading("Le tue funzioni");
        String[] selected = prefs.getString("tiles", "phone,contacts,message,chat,camera,photo,clock,pill,notes,apps").split(",");
        ArrayList<Integer> indices = new ArrayList<>();
        for (String k : selected) for (int i = 0; i < KEYS.length; i++) if (KEYS[i].equals(k)) indices.add(i);
        int cols = prefs.getInt("columns", 2);
        if (getResources().getConfiguration().screenWidthDp < 340 || scale > 1.2F || getResources().getConfiguration().fontScale > 1.35F) cols = 1;
        for (int i = 0; i < indices.size(); i += cols) {
            LinearLayout row = horizontal();
            row.setGravity(Gravity.TOP);
            for (int j = 0; j < cols; j++) {
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
                if (j > 0) p.leftMargin = dp(10);
                if (i + j < indices.size()) {
                    int index = indices.get(i + j);
                    row.addView(tile(index), p);
                } else row.addView(new View(this), p);
            }
            add(body, row, 10);
        }
        if (!Arrays.asList(selected).contains("apps")) action("Tutte le app", this::apps);
        Button sos = button("SOS \u00b7 Aiuto", surface, danger, this::sos);
        background(sos, surface, danger, 18);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.setMargins(dp(18), dp(4), dp(18), dp(12));
        root.addView(sos, sp);
    }
    
    private Button tile(int i) {
        Button b = button(LABELS[i], surface, ink, ()->{
            if (prefs.getBoolean("confirm_tiles", false)) new AlertDialog.Builder(this).setTitle("Aprire " + LABELS[i] + "?").setNegativeButton("Annulla", null).setPositiveButton("Apri", (d,w)->openFeature(KEYS[i])).show(); else openFeature(KEYS[i]);
        });
        b.setMinHeight(dp(106));
        b.setMinimumHeight(dp(106));
        b.setTextSize(19 * scale);
        b.setPadding(dp(8), dp(15), dp(8), dp(14));
        Drawable d = getDrawable(ICONS[i]).mutate();
        d.setTint(accent);
        d.setBounds(0, 0, dp(34), dp(34));
        b.setCompoundDrawables(null, d, null, null);
        b.setCompoundDrawablePadding(dp(9));
        return b;
    }
    
    private boolean launch(Intent i) {
        try {
            startActivity(i);
            return true;
        } catch (ActivityNotFoundException | SecurityException e) {
            return false;
        }
    }
    
    private void unavailable() {
        new AlertDialog.Builder(this).setTitle("Funzione non disponibile").setMessage("Non \u00e8 presente un\'app compatibile oppure Android non consente questa operazione.").setPositiveButton("OK", null).show();
    }
    
    private void external(Intent i) {
        if (!launch(i)) unavailable();
    }
    
    private void packageApp(String... names) {
        for (String n : names) {
            Intent i = getPackageManager().getLaunchIntentForPackage(n);
            if (i != null && launch(i)) return;
        }
        unavailable();
    }
    
    private void openFeature(String key) {
        switch (key) {
        case "phone":
            dialer();
            break;
        
        case "contacts":
            contacts();
            break;
        
        case "message":
            external(new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")));
            break;
        
        case "chat":
            packageApp("com.whatsapp", "com.whatsapp.w4b");
            break;
        
        case "camera":
            external(new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA));
            break;
        
        case "photo":
            media();
            break;
        
        case "clock":
            alarms();
            break;
        
        case "pill":
            reminders();
            break;
        
        case "notes":
            notes();
            break;
        
        case "web":
            external(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/")));
            break;
        
        case "maps":
            external(new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=")));
            break;
        
        case "apps":
            apps();
            break;
        
        case "notifications":
            notifications();
            break;
        
        case "recent":
            if (!launch(new Intent(Intent.ACTION_VIEW, android.provider.CallLog.Calls.CONTENT_URI))) dial("");
            break;
        
        }
    }
    
    private void dial(String number) {
        external(new Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null)));
    }
    
    private void dialer() {
        start("phone", "Telefono");
        EditText n = new EditText(this);
        n.setSingleLine(true);
        n.setTextSize(30 * scale);
        n.setTextColor(ink);
        n.setInputType(InputType.TYPE_CLASS_PHONE);
        n.setShowSoftInputOnFocus(false);
        n.setHint("Numero di telefono");
        n.setHintTextColor(muted);
        n.setContentDescription("Numero di telefono");
        n.setGravity(Gravity.CENTER);
        n.setPadding(dp(12), dp(12), dp(12), dp(12));
        n.setBackground(shape(surface, line, 18));
        add(body, n, 16);
        String[] keys = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "*", "0", "#"};
        for (int i = 0; i < 4; i++) {
            LinearLayout r = horizontal();
            for (int j = 0; j < 3; j++) {
                String k = keys[i * 3 + j];
                Button b = button(k, surface, ink, ()->{
                    int pos = Math.max(0, n.getSelectionStart());
                    int end = Math.max(pos, n.getSelectionEnd());
                    n.getText().replace(pos, end, k);
                });
                b.setTextSize(28 * scale);
                b.setMinimumHeight(dp(68));
                if (k.equals("0")) b.setOnLongClickListener((v)->{
                    n.append("+");
                    return true;
                });
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
                if (j > 0) p.leftMargin = dp(10);
                r.addView(b, p);
            }
            add(body, r, 9);
        }
        action("Cancella ultima cifra", ()->{
            int s = n.getSelectionStart();
            int e = n.getSelectionEnd();
            if (s >= 0 && e > s) n.getText().delete(s, e); else if (s > 0) n.getText().delete(s - 1, s);
        });
        primary("Chiama", ()->{
            String num = n.getText().toString().trim();
            if (!num.isEmpty()) dial(num);
        });
        action("Chiamate recenti", ()->openFeature("recent"));
    }
    
    private void pick(int code) {
        try {
            startActivityForResult(new Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI), code);
        } catch (ActivityNotFoundException e) {
            unavailable();
        }
    }
    
    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == PICK_MEDIA && result == RESULT_OK && data != null && data.getData() != null) {
            showMedia(data.getData());
            return;
        }
        if (result != RESULT_OK || data == null || data.getData() == null || request < PICK_FAVORITE || request > PICK_SOS2) return;
        try (Cursor cursor = getContentResolver().query(data.getData(), new String[]{ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER}, null, null, null);) {
            if (cursor != null && cursor.moveToFirst()) {
                String name = cursor.getString(0);
                String number = cursor.getString(1);
                if (request == PICK_FAVORITE) {
                    String id = UUID.randomUUID().toString();
                    prefs.edit().putString("fav_" + id, name + "\n" + number).apply();
                    contacts();
                } else {
                    String k = request == PICK_SOS1 ? "sos1" : "sos2";
                    prefs.edit().putString(k, name + "\n" + number).apply();
                    sos();
                }
            }
        } catch (Exception e) {
            unavailable();
        }
    }
    
    private void contacts() {
        start("contacts", "Contatti");
        heading("Preferiti");
        TreeMap<String, String> map = new TreeMap<>();
        for (Map.Entry<String, ?> e : prefs.getAll().entrySet()) if (e.getKey().startsWith("fav_") && e.getValue() instanceof String) map.put(e.getKey(), (String)e.getValue());
        if (map.isEmpty()) info("Aggiungi le persone che chiami pi\u00f9 spesso.");
        for (Map.Entry<String, String> e : map.entrySet()) {
            String[] x = e.getValue().split("\n", 2);
            if (x.length != 2) continue;
            String key = e.getKey();
            action(x[0] + "\n" + x[1], ()->new AlertDialog.Builder(this).setTitle(x[0]).setItems(new String[]{"Chiama", "Invia messaggio", "Rimuovi dai preferiti"}, (d,w)->{
                if (w == 0) dial(x[1]); else if (w == 1) external(new Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", x[1], null))); else {
                    prefs.edit().remove(key).apply();
                    contacts();
                }
            }).show());
        }
        primary("Aggiungi un preferito", ()->pick(PICK_FAVORITE));
        action("Apri rubrica del telefono", ()->external(new Intent(Intent.ACTION_VIEW, ContactsContract.Contacts.CONTENT_URI)));
        action("Nuovo contatto", ()->external(new Intent(Intent.ACTION_INSERT, ContactsContract.Contacts.CONTENT_URI)));
    }
    
    private void sos() {
        start("sos", "Aiuto");
        info("Per un\u2019emergenza reale, apri il telefono di sistema e conferma la chiamata al 112.");
        Button b = button("112 \u00b7 Emergenza", surface, danger, ()->dial("112"));
        background(b, surface, danger, 18);
        add(body, b, 18);
        heading("Persone di fiducia");
        for (int i = 1; i <= 2; i++) {
            final int index = i;
            String k = "sos" + i;
            String[] x = prefs.getString(k, "").split("\n", 2);
            if (x.length == 2) {
                primary("Chiama " + x[0], ()->dial(x[1]));
                action("Modifica o rimuovi contatto " + i, ()->new AlertDialog.Builder(this).setItems(new String[]{"Scegli dalla rubrica", "Rimuovi"}, (d,w)->{
                    if (w == 0) pick(index == 1 ? PICK_SOS1 : PICK_SOS2); else {
                        prefs.edit().remove(k).apply();
                        sos();
                    }
                }).show());
            } else action("Imposta contatto " + i, ()->pick(index == 1 ? PICK_SOS1 : PICK_SOS2));
        }
    }
    
    private void notes() {
        start("notes", "Appunti");
        info("Gli appunti rimangono su questo dispositivo.");
        EditText edit = new EditText(this);
        edit.setTextSize(20 * scale);
        edit.setTextColor(ink);
        edit.setHint("Scrivi qui\u2026");
        edit.setHintTextColor(muted);
        edit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        edit.setGravity(Gravity.TOP);
        edit.setMinLines(6);
        edit.setPadding(dp(16), dp(16), dp(16), dp(16));
        edit.setBackground(shape(surface, line, 18));
        edit.setText(prefs.getString("notes", ""));
        add(body, edit, 12);
        edit.addTextChangedListener(new TextWatcher(){
            
            public void beforeTextChanged(CharSequence s, int st, int c, int a) {
            }
            
            public void onTextChanged(CharSequence s, int st, int before, int count) {
                prefs.edit().putString("notes", s.toString()).apply();
            }
            
            public void afterTextChanged(Editable e) {
            }
        });
        primary("Salva e torna alla Home", this::home);
    }
    
    private void media() {
        start("photo", "Foto e video");
        info("Scegli un\u2019immagine o un video dal dispositivo. Non \u00e8 richiesto l\u2019accesso a tutta la galleria.");
        primary("Scegli una foto", ()->pickMedia("image/*"));
        action("Scegli un video", ()->pickMedia("video/*"));
    }
    
    private void pickMedia(String type) {
        try {
            Intent i;
            if (Build.VERSION.SDK_INT >= 33) {
                try {
                    startActivityForResult(new Intent(MediaStore.ACTION_PICK_IMAGES).setType(type), PICK_MEDIA);
                    return;
                } catch (ActivityNotFoundException ignored) {
                }
            }
            i = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(type);
            startActivityForResult(i, PICK_MEDIA);
        } catch (ActivityNotFoundException e) {
            unavailable();
        }
    }
    
    private void showMedia(Uri uri) {
        String mime = getContentResolver().getType(uri);
        if (mime != null && mime.startsWith("video/")) {
            start("video", "Video");
            VideoView v = new VideoView(this);
            v.setVideoURI(uri);
            MediaController controller = new MediaController(this);
            controller.setAnchorView(v);
            v.setMediaController(controller);
            body.addView(v, new LinearLayout.LayoutParams(-1, dp(300)));
            primary("Riproduci / Pausa", ()->{
                if (v.isPlaying()) v.pause(); else v.start();
            });
            action("Scegli un altro video", ()->pickMedia("video/*"));
            return;
        }
        start("photo_view", "Fotografia");
        ImageView v = new ImageView(this);
        v.setContentDescription("Fotografia selezionata");
        v.setAdjustViewBounds(true);
        v.setScaleType(ImageView.ScaleType.FIT_CENTER);
        add(body, v, 14);
        try {
            if (Build.VERSION.SDK_INT >= 28) {
                android.graphics.ImageDecoder.Source source = android.graphics.ImageDecoder.createSource(getContentResolver(), uri);
                v.setImageDrawable(android.graphics.ImageDecoder.decodeDrawable(source, (decoder,info,src)->{
                    int w = info.getSize().getWidth();
                    int h = info.getSize().getHeight();
                    int max = Math.max(w, h);
                    if (max > 1600) decoder.setTargetSize(Math.max(1, 1600 * w / max), Math.max(1, 1600 * h / max));
                }));
            } else {
                android.graphics.BitmapFactory.Options options = new android.graphics.BitmapFactory.Options();
                options.inJustDecodeBounds = true;
                try (java.io.InputStream in = getContentResolver().openInputStream(uri);) {
                    android.graphics.BitmapFactory.decodeStream(in, null, options);
                }
                options.inSampleSize = 1;
                while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > 1600) options.inSampleSize *= 2;
                options.inJustDecodeBounds = false;
                try (java.io.InputStream in = getContentResolver().openInputStream(uri);) {
                    v.setImageBitmap(android.graphics.BitmapFactory.decodeStream(in, null, options));
                }
            }
        } catch (Exception e) {
            info("Impossibile aprire la fotografia.");
        }
        primary("Scegli un\u2019altra foto", ()->pickMedia("image/*"));
    }
    
    private void alarms() {
        start("clock", "Sveglie");
        info("Le sveglie e i timer vengono gestiti dall\'orologio di Android.");
        primary("Imposta sveglia", ()->external(new Intent(AlarmClock.ACTION_SET_ALARM)));
        action("Imposta timer", ()->external(new Intent(AlarmClock.ACTION_SET_TIMER)));
        action("Mostra sveglie", ()->external(new Intent(AlarmClock.ACTION_SHOW_ALARMS)));
    }
    
    private void apps() {
        start("apps", "Tutte le app");
        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setHint("Cerca un\u2019app");
        search.setHintTextColor(muted);
        search.setTextColor(ink);
        search.setTextSize(19 * scale);
        search.setPadding(dp(12), dp(12), dp(12), dp(12));
        search.setBackground(shape(surface, line, 18));
        add(body, search, 12);
        LinearLayout results = vertical();
        add(body, results, 0);
        List<ResolveInfo> list = getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0);
        list.sort(new ResolveInfo.DisplayNameComparator(getPackageManager()));
        Runnable update = ()->{
            results.removeAllViews();
            String q = search.getText().toString().toLowerCase(Locale.ROOT);
            for (ResolveInfo ri : list) {
                String label = ri.loadLabel(getPackageManager()).toString();
                if (ri.activityInfo.packageName.equals(getPackageName()) || !label.toLowerCase(Locale.ROOT).contains(q)) continue;
                Button b = button(label, surface, ink, ()->external(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(new ComponentName(ri.activityInfo.packageName, ri.activityInfo.name)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)));
                Drawable icon = ri.loadIcon(getPackageManager());
                icon.setBounds(0, 0, dp(32), dp(32));
                b.setCompoundDrawablesRelative(icon, null, null, null);
                b.setCompoundDrawablePadding(dp(12));
                b.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
                add(results, b, 8);
            }
        };
        search.addTextChangedListener(new TextWatcher(){
            
            public void beforeTextChanged(CharSequence s, int st, int c, int a) {
            }
            
            public void onTextChanged(CharSequence s, int st, int before, int count) {
                update.run();
            }
            
            public void afterTextChanged(Editable e) {
            }
        });
        update.run();
    }
    
    private void notifications() {
        start("notifications", "Notifiche");
        info("Per vedere le notifiche, scorri verso il basso dal bordo superiore dello schermo. L\'app non legge le notifiche private.");
        action("Impostazioni notifiche", ()->external(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName())));
    }
    
    private void reminders() {
        start("pill", "Promemoria");
        info("Promemoria giornalieri locali. Non sostituiscono un piano terapeutico o un sistema di allarme medico.");
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) primary("Consenti notifiche", ()->requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 80));
        if (Build.VERSION.SDK_INT >= 31 && !ReminderStore.canExact(this)) {
            info("Senza il permesso per le sveglie esatte, gli avvisi possono arrivare in ritardo.");
            action("Abilita promemoria puntuali", ()->external(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + getPackageName()))));
        }
        if (!getSystemService(NotificationManager.class).areNotificationsEnabled()) info("Le notifiche sono disattivate: gli avvisi non saranno visibili.");
        ArrayList<ReminderStore.Item> items = ReminderStore.load(this);
        if (items.isEmpty()) info("Nessun promemoria programmato.");
        for (ReminderStore.Item item : items) {
            action(String.format(Locale.ITALIAN, "%02d:%02d \u00b7 %s", item.hour, item.minute, item.label), ()->new AlertDialog.Builder(this).setTitle(item.label).setItems(new String[]{"Modifica", "Elimina"}, (d,w)->{
                if (w == 0) editReminder(item); else {
                    ReminderStore.remove(this, item.id);
                    reminders();
                }
            }).show());
        }
        primary("Nuovo promemoria", ()->editReminder(null));
    }
    
    private void editReminder(ReminderStore.Item existing) {
        EditText name = new EditText(this);
        name.setHint("Nome del promemoria");
        name.setSingleLine(true);
        name.setText(existing == null ? "" : existing.label);
        name.setTextSize(20);
        new AlertDialog.Builder(this).setTitle("Cosa ricordare?").setView(name).setNegativeButton("Annulla", null).setPositiveButton("Scegli orario", (d,w)->{
            String s = name.getText().toString().trim();
            if (s.isEmpty()) return;
            Calendar now = Calendar.getInstance();
            new TimePickerDialog(this, (v,h,m)->{
                ReminderStore.save(this, new ReminderStore.Item(existing == null ? ReminderStore.newId(this) : existing.id, s, h, m));
                reminders();
            }, existing == null ? now.get(Calendar.HOUR_OF_DAY) : existing.hour, existing == null ? now.get(Calendar.MINUTE) : existing.minute, true).show();
        }).show();
    }
    
    @Override
    public void onRequestPermissionsResult(int r, String[] p, int[] g) {
        super.onRequestPermissionsResult(r, p, g);
        if (r == 80 && "pill".equals(screen)) reminders();
    }
    
    private void settings() {
        start("settings", "Impostazioni");
        heading("Aspetto");
        action("Tema: " + themeLabel(), ()->choose("Tema", new String[]{"Sistema", "Chiaro", "Scuro"}, new String[]{"system", "light", "dark"}, "theme", "system", true));
        action("Dimensione testo", ()->new AlertDialog.Builder(this).setTitle("Dimensione testo").setSingleChoiceItems(new String[]{"Grande", "Molto grande", "Extra grande"}, scale > 1.2F ? 2 : scale > 1.05F ? 1 : 0, (d,w)->{
            prefs.edit().putFloat("scale", new float[]{1.0F, 1.15F, 1.3F}[w]).apply();
            d.dismiss();
            settings();
        }).setNegativeButton("Annulla", null).show());
        action("Colonne della Home: " + prefs.getInt("columns", 2), ()->new AlertDialog.Builder(this).setTitle("Colonne della Home").setItems(new String[]{"Una colonna", "Due colonne"}, (d,w)->{
            prefs.edit().putInt("columns", w + 1).apply();
            settings();
        }).show());
        action("Scegli le funzioni della Home", this::editTiles);
        Switch confirm = new Switch(this);
        confirm.setText(R.string.confirm_tiles);
        confirm.setTextColor(ink);
        confirm.setTextSize(18 * scale);
        confirm.setMinHeight(dp(64));
        confirm.setChecked(prefs.getBoolean("confirm_tiles", false));
        confirm.setOnCheckedChangeListener((b,v)->prefs.edit().putBoolean("confirm_tiles", v).apply());
        add(body, confirm, 12);
        heading("Telefono");
        action("Imposta come schermata Home", this::setDefaultHome);
        action("Impostazioni accessibilit\u00e0 Android", ()->external(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        action("Attiva tastiera italiana", ()->external(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        action("Scegli tastiera attiva", ()->getSystemService(android.view.inputmethod.InputMethodManager.class).showInputMethodPicker());
        heading("Privacy");
        info("Nessuna telemetria, nessun account, nessuna connessione Internet diretta. I collegamenti esterni aprono altre app.");
        action("Informazioni e licenza", ()->new AlertDialog.Builder(this).setTitle("BaldPhone Native \u00b7 0.1.1").setMessage("Reimplementazione indipendente ispirata a BaldPhone di Uriah Shaul Mandel, Apache 2.0. Nessuna libreria applicativa esterna.").setPositiveButton("OK", null).show());
    }
    
    private String themeLabel() {
        String s = prefs.getString("theme", "system");
        return s.equals("dark") ? "Scuro" : s.equals("light") ? "Chiaro" : "Sistema";
    }
    
    private void choose(String title, String[] names, String[] values, String key, String def, boolean recreate) {
        new AlertDialog.Builder(this).setTitle(title).setSingleChoiceItems(names, Arrays.asList(values).indexOf(prefs.getString(key, def)), (d,w)->{
            prefs.edit().putString(key, values[w]).apply();
            d.dismiss();
            if (recreate) recreate(); else settings();
        }).setNegativeButton("Annulla", null).show();
    }
    
    private void editTiles() {
        Set<String> selected = new HashSet<>(Arrays.asList(prefs.getString("tiles", "phone,contacts,message,chat,camera,photo,clock,pill,notes,apps").split(",")));
        boolean[] checks = new boolean[KEYS.length];
        for (int i = 0; i < KEYS.length; i++) checks[i] = selected.contains(KEYS[i]);
        new AlertDialog.Builder(this).setTitle("Funzioni della Home").setMultiChoiceItems(LABELS, checks, (d,w,v)->checks[w] = v).setNegativeButton("Annulla", null).setPositiveButton("Salva", (d,w)->{
            ArrayList<String> chosen = new ArrayList<>();
            for (int i = 0; i < KEYS.length; i++) if (checks[i]) chosen.add(KEYS[i]);
            if (chosen.isEmpty()) chosen.add("apps");
            prefs.edit().putString("tiles", String.join(",", chosen)).apply();
            settings();
        }).show();
    }
    
    private void setDefaultHome() {
        if (Build.VERSION.SDK_INT >= 29) {
            RoleManager r = getSystemService(RoleManager.class);
            if (r != null && r.isRoleAvailable(RoleManager.ROLE_HOME) && !r.isRoleHeld(RoleManager.ROLE_HOME)) {
                startActivityForResult(r.createRequestRoleIntent(RoleManager.ROLE_HOME), 100);
                return;
            }
        }
        external(new Intent(Settings.ACTION_HOME_SETTINGS));
    }
}
