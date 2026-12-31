// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;

import android.Manifest;
import android.content.*;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.provider.ContactsContract;
import android.provider.CallLog;
import android.text.*;
import android.widget.*;
import java.util.*;

/** Contact and call-log views. Read permissions are optional, writes use the system editor. */
final class PeopleModule {
    private final MainActivity a;
    private static final Uri PHONES=ContactsContract.CommonDataKinds.Phone.CONTENT_URI;
    PeopleModule(MainActivity activity){a=activity;}
    static final class Person { private final String name,number,photo,lookup;private final long id;private long dataId=-1,rawId=-1;private String phoneLabel="";private String accountType;private int phoneType;private String normalizedName,digits,numberKey;String phoneLabel(){return phoneLabel;} Person(String n,String p,String f,String l,long i){name=n;number=p;photo=f;lookup=l;id=i;}String name(){return name;}String number(){return number;}String photo(){return photo;}String lookup(){return lookup;}long id(){return id;} }
    List<Person> favorites(){
        ArrayList<Person> rows=new ArrayList<>();
        for(Map.Entry<String,?> e:a.prefs.getAll().entrySet())if(e.getKey().startsWith("fav_")&&!e.getKey().equals("fav_order")&&e.getValue() instanceof String){String[] x=((String)e.getValue()).split("\n",2);if(x.length==2)rows.add(new Person(x[0],x[1],"",e.getKey(),-1));}
        List<String> order=Arrays.asList(a.prefs.getString("fav_order","").split(","));
        rows.sort(Comparator.comparingInt((Person x)->{int i=order.indexOf(x.lookup());return i<0?Integer.MAX_VALUE:i;}).thenComparing(Person::name,String.CASE_INSENSITIVE_ORDER).thenComparing(Person::lookup));return rows;
    }
    boolean canRead(){return a.permissions.has(Manifest.permission.READ_CONTACTS);}
    private static final int MAX_CACHED_CONTACT_ROWS=4096;
    private final ContactSnapshot<Person> contacts = new ContactSnapshot<>(MAX_CACHED_CONTACT_ROWS);
    List<Person> all() { return readContacts(null); }
    private List<Person> readContacts(Set<String> wanted) {
        if (!canRead()) { contacts.invalidate(); return Collections.emptyList(); }
        long token = contacts.generation();
        List<Person> cached = contacts.get();
        if (cached != null) {
            a.checkRead();
            if(wanted==null)return cached;
            List<Person> matches=new ArrayList<>();
            for(Person person:cached){a.checkRead();if(wanted.contains(person.numberKey))matches.add(person);}
            return matches;
        }
        List<Person> rows = new ArrayList<>();
        PhoneIdentity.Normalizer numbers = normalizer();
        try (Cursor c = a.getContentResolver().query(PHONES,
                new String[]{"display_name","data1","photo_thumb_uri","lookup","contact_id","_id","raw_contact_id","data2","data3","account_type"},
                null,null,"display_name COLLATE NOCASE, _id ASC",a.readSignal())) {
            if(c==null)throw new IllegalStateException("No contact cursor");
            // Home only needs matching favorites. Do not materialize a huge book for six portraits.
            boolean complete=wanted==null||c.getCount()<=MAX_CACHED_CONTACT_ROWS;
            while(c.moveToNext()) {
                a.checkRead();
                String n=c.getString(0), number=c.getString(1);
                if(number==null||number.trim().isEmpty())continue;
                String numberKey=numbers.key(number);
                if(!complete&&!wanted.contains(numberKey))continue;
                Person row=new Person(n==null?number:n,number,c.getString(2),c.getString(3),c.getLong(4));
                row.dataId=c.getLong(5);row.rawId=c.getLong(6);
                readPhoneMetadata(row,c);
                row.normalizedName=ContactMatch.normalize(n);
                row.digits=NativeLogic.phoneDigits(number);
                row.numberKey=numberKey;
                rows.add(row);
            }
            a.checkRead();
            if(!canRead()||token!=contacts.generation())throw new android.os.OperationCanceledException();
            if(complete&&!contacts.publish(token,rows))throw new android.os.OperationCanceledException();
            if(complete&&wanted!=null)rows.removeIf(person->!wanted.contains(person.numberKey));
            return rows;
        }catch(RuntimeException e){throw new IllegalStateException(a.getString(R.string.ui_contacts_inaccessible_b91815),e);}
    }
    void invalidateContacts(){contacts.invalidate();clearPhotos();}
    void cancelContactReads(){
        a.cancelRead("contacts");a.cancelRead("favorite_contacts");a.cancelRead("dial_contacts");
    }
    private List<Person> numbersFor(long id){List<Person> rows=new ArrayList<>();if(!canRead()||id<0)return rows;try(Cursor c=a.getContentResolver().query(PHONES,new String[]{"display_name","data1","photo_thumb_uri","lookup","contact_id","_id","raw_contact_id","data2","data3","account_type"},"contact_id=?",new String[]{Long.toString(id)},"_id ASC",a.readSignal())){if(c!=null)while(c.moveToNext()){a.checkRead();String n=c.getString(0),p=c.getString(1);if(p==null||p.isEmpty())continue;Person row=new Person(n==null?p:n,p,c.getString(2),c.getString(3),c.getLong(4));row.dataId=c.getLong(5);row.rawId=c.getLong(6);readPhoneMetadata(row,c);rows.add(row);}}return rows;}
    private List<Person> favoriteMatches(List<Person> favorites){
        List<Person> matches=new ArrayList<>();
        if(!canRead()||favorites.isEmpty())return matches;
        PhoneIdentity.Normalizer numbers=normalizer();
        Set<String> wanted=new HashSet<>();
        for(Person p:favorites)wanted.add(numbers.key(p.number()));
        return readContacts(wanted);
    }
    private volatile String phoneRegion="";
    String phoneRegion(){return phoneRegion;}
    void refreshPhoneRegion(){String region="";try{android.telephony.TelephonyManager tm=a.getSystemService(android.telephony.TelephonyManager.class);if(tm!=null)region=PhoneIdentity.region(tm.getSimCountryIso(),tm.getNetworkCountryIso());}catch(RuntimeException ignored){}if(!phoneRegion.equals(region)){phoneRegion=region;invalidateContacts();cancelContactReads();a.invalidateHome();}}
    private String international(String number){return PhoneIdentity.international(number,phoneRegion,android.telephony.PhoneNumberUtils::formatNumberToE164);}
    private String norm(String number){String canonical=international(number);return canonical!=null?canonical:PhoneIdentity.localKey(number);}
    private PhoneIdentity.Normalizer normalizer(){return new PhoneIdentity.Normalizer(phoneRegion,android.telephony.PhoneNumberUtils::formatNumberToE164);}

    private void readPhoneMetadata(Person row,Cursor c){
        row.phoneType=c.getInt(7);row.accountType=c.getString(9);
        row.phoneLabel=ContactsContract.CommonDataKinds.Phone.getTypeLabel(a.getResources(),row.phoneType,c.getString(8)).toString();
    }
    private static int numberRank(Person p){return PhonePreference.rank(p.accountType,p.phoneType==ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE,p.photo()!=null&&!p.photo().isEmpty());}
    private List<Person> displayNumbers(List<Person> original){PhoneIdentity.Normalizer numbers=normalizer();Map<String,Person> unique=new LinkedHashMap<>();for(Person p:original){a.checkRead();String number=p.numberKey!=null?p.numberKey:numbers.key(p.number());String key=p.id()+"\n"+(number.isEmpty()?p.number():number);Person old=unique.get(key);if(old==null||numberRank(p)>numberRank(old))unique.put(key,p);}return new ArrayList<>(unique.values());}
    private Person withPhoto(Person p,List<Person> all){PhoneIdentity.Normalizer numbers=normalizer();Person found=null;String key=numbers.key(p.number()),name=ContactMatch.normalize(p.name());for(Person q:all)if((q.numberKey!=null?q.numberKey:numbers.key(q.number())).equals(key)&&ContactMatch.normalize(q.name()).equals(name)){if(found!=null&&found.id()!=q.id())return p;found=q;}if(found!=null){Person q=found;Person match=new Person(p.name(),p.number(),q.photo(),p.lookup(),q.id());match.dataId=q.dataId;match.rawId=q.rawId;return match;}return p;}
    private final android.util.LruCache<String,Bitmap> photoCache=new android.util.LruCache<String,Bitmap>(2*1024*1024){@Override protected int sizeOf(String key,Bitmap b){return b.getByteCount();}};
    private long photoGeneration;
    synchronized void clearPhotos(){photoGeneration++;photoCache.evictAll();}
    Bitmap contactPhoto(String uri)throws Exception{
        if(!canRead())return null;
        final long generation;
        synchronized(this){generation=photoGeneration;Bitmap cached=photoCache.get(uri);if(cached!=null)return cached;}
        BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
        try(java.io.InputStream in=a.getContentResolver().openInputStream(Uri.parse(uri))){BitmapFactory.decodeStream(in,null,o);}
        if(o.outWidth<=0||o.outHeight<=0)return null;
        o.inSampleSize=1;while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>192)o.inSampleSize*=2;
        o.inJustDecodeBounds=false;
        try(java.io.InputStream in=a.getContentResolver().openInputStream(Uri.parse(uri))){Bitmap b=BitmapFactory.decodeStream(in,null,o);synchronized(this){if(generation!=photoGeneration||!canRead())return null;if(b!=null)photoCache.put(uri,b);}return b;}
    }
    Drawable contactPlaceholder() {
        return new PortraitDrawable(ColorfulArt.command(a, R.drawable.ic_contacts, a.onAccent), a.accent);
    }

    Drawable contactAvatar(Bitmap bitmap) {
        return bitmap != null ? new PortraitDrawable(bitmap) : contactPlaceholder();
    }

    Drawable contactAvatar(Person person) {
        Bitmap bitmap = null;
        if (person.photo() != null && !person.photo().isEmpty() && canRead()) {
            try {
                bitmap = contactPhoto(person.photo());
            } catch (Exception ignored) {
                // Unavailable photo: keep the same circular placeholder.
            }
        }
        return contactAvatar(bitmap);
    }

    private void bindAvatar(Button button, Drawable avatar, int size, int padding) {
        avatar.setBounds(0, 0, a.dp(size), a.dp(size));
        button.setCompoundDrawablesRelative(avatar, null, null, null);
        button.setCompoundDrawablePadding(a.dp(padding));
    }

    private Button card(Person person, Runnable click) {
        Button button = a.button(person.name() + "\n" + person.number(), a.surface, a.ink, click);
        button.setGravity(android.view.Gravity.CENTER_VERTICAL | android.view.Gravity.START);
        bindAvatar(button, contactPlaceholder(), photoSize(), 12);
        if (person.photo() != null && !person.photo().isEmpty() && canRead()) {
            a.loadQuiet(() -> contactPhoto(person.photo()), bitmap -> {
                if (bitmap != null && button.isAttachedToWindow() && canRead()) {
                    bindAvatar(button, contactAvatar(bitmap), photoSize(), 12);
                }
            });
        }
        return button;
    }
    void addFavorite(String name,String number){if(number==null||number.trim().isEmpty())return;for(Person f:favorites())if(norm(f.number()).equals(norm(number)))return;a.prefs.edit().putString("fav_"+UUID.randomUUID(),(name==null?number:name)+"\n"+number).apply();}
    private String quickOrigin="home_settings";
    void backFromQuick(){if("favorites".equals(quickOrigin))showFavorites();else if("contacts".equals(quickOrigin))show(false);else a.homeSettings();}
    void configureQuick(){if(!"quick_settings".equals(a.screen)&&!"home".equals(a.screen))quickOrigin=a.screen;a.start("quick_settings",a.getString(R.string.ui_quick_contacts_74b175));a.action(a.getString(R.string.ui_number_on_home_58d60a)+a.prefs.getInt("quick_count",3),()->a.dialog().setTitle(a.getString(R.string.ui_how_many_contacts_da5dae)).setItems(new String[]{a.getString(R.string.ui_none_34bd5b),"1","2","3","4","5","6"},(d,w)->{a.prefs.edit().putInt("quick_count",w).apply();configureQuick();}).show());a.action(R.string.ui_add_favorite_0c0618,()->a.pick(41));List<Person> rows=favorites();for(int i=0;i<rows.size();i++){int pos=i;Person p=rows.get(i);a.action(p.name(),()->a.dialog().setTitle(p.name()).setItems(new String[]{a.getString(R.string.ui_move_up_c3c3af),a.getString(R.string.ui_move_down_ed83b6),a.getString(R.string.ui_remove_9b4acd)},(d,w)->{if(w==2)a.prefs.edit().remove(p.lookup()).apply();else{int to=pos+(w==0?-1:1);if(to>=0&&to<rows.size())Collections.swap(rows,pos,to);List<String> ids=new ArrayList<>();for(Person x:rows)ids.add(x.lookup());a.prefs.edit().putString("fav_order",String.join(",",ids)).apply();}configureQuick();}).show());}}
    List<Person> homeFavorites(){List<Person> f=favorites();int count=Math.max(0,Math.min(6,Math.min(a.prefs.getInt("quick_count",3),f.size())));return new ArrayList<>(f.subList(0,count));}
    Button homeFavoriteButton(Person p){Button b=a.button(p.name(),a.surface,a.ink,()->a.dial(p.number()));b.setContentDescription(a.getString(R.string.ui_call_4ca746)+p.name()+", "+p.number());Drawable icon=contactPlaceholder();a.styleHomeTile(b,icon);a.design.colorful(b,R.drawable.ic_phone);return b;}
    void fillHomePhotos(List<Person> favorites,List<Button> buttons){if(favorites.isEmpty()||!canRead())return;List<Person> snapshot=new ArrayList<>(favorites);List<Button> targets=new ArrayList<>(buttons);a.loadQuiet("favorite_contacts",()->favoriteMatches(snapshot),rows->{for(int i=0;i<snapshot.size();i++){Person p=withPhoto(snapshot.get(i),rows);Button b=targets.get(i);if(p.photo()==null||p.photo().isEmpty()||!b.isAttachedToWindow())continue;a.loadQuiet(()->contactPhoto(p.photo()),bitmap->{if(bitmap==null||!b.isAttachedToWindow()||!canRead())return;int size=b.getCompoundDrawables()[1]==null?a.dp(44):b.getCompoundDrawables()[1].getBounds().height();Drawable portrait=contactAvatar(bitmap);portrait.setBounds(0,0,size,size);b.setCompoundDrawables(null,portrait,null,null);});}});}
    private int photoSize(){return Math.max(48,Math.min(80,a.prefs.getInt("contact_photo_size",48)));}
    private LocaleContactIndex contactIndex; private String contactQuery="",detailOrigin="contacts";private int contactFirst,contactTop;private boolean contactsReady;private final Map<String,Integer> alphabetPositions=new LinkedHashMap<>();private NativeList contactsList,favoriteList;private int favFirst,favTop;private int contactGeneration;private long displayedContactsGeneration=-1;
    private final android.os.Handler contactDebounce=new android.os.Handler(android.os.Looper.getMainLooper());
    private Runnable pendingContactRefresh;
    void leaveLists(){
        if(pendingContactRefresh!=null)contactDebounce.removeCallbacks(pendingContactRefresh);
        pendingContactRefresh=null; contactsList=null;favoriteList=null;contactSearch=null;
        contactsReady=false;alphabetPositions.clear();contactIndex=null;
    }
    void rememberLists(){rememberContacts();if(("recent".equals(a.screen)||"contact_history".equals(a.screen))&&callsList!=null&&callsReady){callFirst=callsList.first();callTop=callsList.top();}}
    private void rememberContacts(){if("contacts".equals(a.screen)&&contactsList!=null&&contactsReady){contactFirst=contactsList.first();contactTop=contactsList.top();}if("favorites".equals(a.screen)&&favoriteList!=null){favFirst=favoriteList.first();favTop=favoriteList.top();}}
    private void openDetail(Person p){rememberContacts();detailOrigin=a.screen;detail(p);}
    void backToList(){if("favorites".equals(detailOrigin))showFavorites();else show(false);}
    private NativeList.Row contactRow(Person p,Runnable action){return new NativeList.Row(p.name()+"\n"+p.number(),a.ink,action,()->contactAvatar(p),photoSize());}
    private void contactOptions(){a.dialog().setTitle(a.getString(R.string.ui_manage_contacts_9e0313)).setItems(new String[]{a.getString(R.string.ui_add_favorite_0c0618),a.getString(R.string.ui_reorder_favorites_7acfba),a.getString(R.string.ui_new_contact_312b98),a.getString(R.string.ui_possible_duplicates_a0ea23),a.getString(R.string.ui_refresh_contacts_485c0c),a.getString(R.string.ui_system_contacts_d134a2)},(d,w)->{switch(w){case 0:a.pick(41);break;case 1:configureQuick();break;case 2:rememberContacts();detailOrigin=a.screen;editContact(null);break;case 3:rememberContacts();detailOrigin=a.screen;duplicates();break;case 4:invalidateContacts();cancelContactReads();show();break;case 5:a.external(new Intent(Intent.ACTION_VIEW,ContactsContract.Contacts.CONTENT_URI));break;}}).show();}
    void showFavorites(){rememberContacts();a.start("favorites",a.getString(R.string.ui_favorites_b6ac34));contactSearch=null;LinearLayout nav=a.horizontal();a.addNav(nav,a.button(R.string.ui_contacts_d7192d,a.surface,a.ink,this::show),0);a.addNav(nav,a.button(R.string.ui_manage_60bf39,a.surface,a.ink,this::contactOptions),6);a.add(a.body,nav,6);NativeList list=new NativeList(a,a.body);favoriteList=list;List<Person> fav=favorites();if(fav.isEmpty()){list.setRows(Collections.singletonList(new NativeList.Row(a.getString(R.string.ui_add_a_favorite_95fd70),a.accent,()->a.pick(41))),0,0);return;}java.util.function.Consumer<List<Person>> render=rows->{ArrayList<NativeList.Row> items=new ArrayList<>();for(Person raw:fav){Person p=withPhoto(raw,rows);items.add(contactRow(p,()->a.dial(p.number())));}list.setRows(items,favFirst,favTop);};render.accept(Collections.emptyList());if(canRead())a.loadQuiet("favorite_contacts",()->favoriteMatches(fav),rows->{favFirst=list.first();favTop=list.top();render.accept(rows);});}
    void show(){show(true);}
    void show(boolean ask){rememberContacts();a.start("contacts",a.getString(R.string.ui_contacts_1afd65));contactsList=null;contactsReady=false;alphabetPositions.clear();contactSearch=null;LinearLayout nav=a.horizontal();a.addNav(nav,a.button(R.string.ui_favorites_b6ac34,a.surface,a.ink,this::showFavorites),0);a.addNav(nav,a.button(R.string.ui_manage_60bf39,a.surface,a.ink,this::contactOptions),6);a.add(a.body,nav,6);
        if(!canRead()){a.info(a.getString(R.string.ui_allow_contact_access_to_view_your_contacts_5ebe49));if(ask)a.permit(Manifest.permission.READ_CONTACTS,201);a.action(R.string.ui_try_again_f36077,()->a.permit(Manifest.permission.READ_CONTACTS,201));a.action(R.string.ui_system_contacts_d134a2,()->a.external(new Intent(Intent.ACTION_VIEW,ContactsContract.Contacts.CONTENT_URI)));return;}
        EditText search=new EditText(a);search.setSingleLine(true);search.setHint(a.getString(R.string.ui_search_name_or_number_3ad478));a.styleInput(search);search.setText(contactQuery);LinearLayout searchRow=a.horizontal();searchRow.addView(search,new LinearLayout.LayoutParams(0,-2,1));Button az=a.button(R.string.ui_az_20ec7e,a.surface,a.accent,this::alphabet);az.setContentDescription(a.getString(R.string.ui_go_to_a_contact_section_5d7b37));LinearLayout.LayoutParams azp=new LinearLayout.LayoutParams(-2,-2);azp.setMarginStart(a.dp(8));searchRow.addView(az,azp);a.add(a.body,searchRow,6);contactSearch=search;NativeList list=new NativeList(a,a.body);contactsList=list;
        Runnable refresh=()->renderContacts(list);pendingContactRefresh=refresh;search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int af){}public void onTextChanged(CharSequence s,int st,int b,int c){contactQuery=s.toString();contactFirst=contactTop=0;contactsReady=false;alphabetPositions.clear();contactGeneration++;a.cancelRead("contacts");contactDebounce.removeCallbacks(refresh);contactDebounce.postDelayed(refresh,250);}public void afterTextChanged(Editable e){}});renderContacts(list);
    }
    private void renderContacts(NativeList list){
        if(!"contacts".equals(a.screen)||contactsList!=list||!canRead())return;
        if(pendingContactRefresh!=null)contactDebounce.removeCallbacks(pendingContactRefresh);
        int token=++contactGeneration;long dataGeneration=contacts.generation();String q=contactQuery;contactsReady=false;alphabetPositions.clear();
        list.setRows(Collections.singletonList(new NativeList.Row(a.getString(R.string.ui_loading_contacts_f64c15),a.muted,null)),0,0);
        final java.util.Locale locale=a.locale();
        a.loadRead("contacts",()->{
            NativeLogic.ContactQuery query=new NativeLogic.ContactQuery(q);
            List<Person> matches=new ArrayList<>();
            for(Person p:all()){a.checkRead();if(query.matches(p.normalizedName,p.digits))matches.add(p);}
            List<Person> people=displayNumbers(matches);
            LocaleContactIndex index=new LocaleContactIndex(locale);
            index.sort(people,Person::name);
            // Lightweight positions only; labels, actions and avatars are bound by ListView on demand.
            List<Object> items=new ArrayList<>();
            Map<String,Integer> positions=new LinkedHashMap<>();
            String last="";
            for(Person p:people){a.checkRead();String letter=index.section(p.name());if(!letter.equals(last)){positions.put(letter,items.size());items.add(letter);last=letter;}items.add(p);}
            return new ContactResults(index,items,positions);
        },result->{
            if(token!=contactGeneration||list!=contactsList||!canRead()||dataGeneration!=contacts.generation())return;
            contactIndex=result.index;alphabetPositions.putAll(result.positions);
            if(result.items.isEmpty())list.setRows(Collections.singletonList(new NativeList.Row(a.getString(q.trim().isEmpty()?R.string.ui_no_contacts_found_6b7323:R.string.ui_no_contacts_match_the_search_32683d),a.muted,null)),0,0);
            else list.setLazyRows(result.items.size(),i->{
                Object item=result.items.get(i);
                if(item instanceof String)return new NativeList.Row(item+"   ·   "+a.getString(R.string.ui_az_20ec7e),a.accent,this::alphabet);
                Person person=(Person)item;
                return contactRow(person,()->openDetail(person));
            },contactFirst,contactTop);
            contactsReady=true;displayedContactsGeneration=dataGeneration;
        });
    }
    private static final class ContactResults {
        final LocaleContactIndex index;final List<Object> items;final Map<String,Integer> positions;
        ContactResults(LocaleContactIndex i,List<Object> r,Map<String,Integer> p){index=i;items=r;positions=p;}
    }
    private void alphabet(){
        if(!"contacts".equals(a.screen)||!canRead())return;
        if(!contactsReady||alphabetPositions.isEmpty()){a.message(a.getString(R.string.ui_contact_index_374cfd),contactsReady?a.getString(R.string.ui_no_contacts_match_the_search_32683d):a.getString(R.string.ui_wait_for_contacts_to_load_then_try_again_cc407b));return;}
        final NativeList list=contactsList;final Map<String,Integer> positions=new LinkedHashMap<>(alphabetPositions);final List<String> letters=contactIndex==null?new ArrayList<>(positions.keySet()):contactIndex.labels();
        AlphabetPicker.show(a,contactSearch,letters,positions,a.getString(R.string.ui_tap_the_first_letter_of_the_name_6a57d5),a.getString(R.string.ui_no_contacts_77e1f6),letter->{Integer current=alphabetPositions.get(letter);if(contactsList==list&&contactsReady&&current!=null)list.jump(current);});
    }
    void saveState(android.os.Bundle b){b.putString("quickOrigin",quickOrigin);rememberLists();b.putString("contactQuery",contactQuery);b.putInt("contactFirst",contactFirst);b.putInt("contactTop",contactTop);b.putInt("favFirst",favFirst);b.putInt("favTop",favTop);b.putInt("callFirst",callFirst);b.putInt("callTop",callTop);b.putBoolean("onlyMissed",onlyMissed);b.putInt("retainedCallCount",retainedCallCount);}
    void restoreState(android.os.Bundle b){quickOrigin=b.getString("quickOrigin","home_settings");contactQuery=b.getString("contactQuery","");contactFirst=b.getInt("contactFirst");contactTop=b.getInt("contactTop");favFirst=b.getInt("favFirst");favTop=b.getInt("favTop");callFirst=b.getInt("callFirst");callTop=b.getInt("callTop");onlyMissed=b.getBoolean("onlyMissed");retainedCallCount=Math.max(CALL_PAGE_SIZE,b.getInt("retainedCallCount",CALL_PAGE_SIZE));}
    void restoreRecent(){showCalls(null,onlyMissed);}

    static final int CONTACT_PHOTO=220;
    private Person pendingEdit; private EditData activeFields; private Button photoButton; private long editorGeneration; private boolean photoLoading; private boolean pendingEditor; private volatile boolean saving;
    void permissionResult(boolean granted){if(!pendingEditor)return;pendingEditor=false;if(granted)editContact(pendingEdit);else a.info(a.getString(R.string.ui_write_access_denied_you_can_use_the_system_a759dc));}
    private static final Uri DATA=ContactsContract.Data.CONTENT_URI;
    private static final String NAME=ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE, EMAIL=ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE, PHONE=ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE, PHOTO=ContactsContract.CommonDataKinds.Photo.CONTENT_ITEM_TYPE;
    private static final class EditData{long nameId=-1,emailId=-1,photoId=-1; byte[] newPhoto; boolean removePhoto; String first="",last="",email="",oldName="";}
    private EditData readFields(Person p){EditData fields=new EditData();if(p==null)return fields;if(p.rawId<0)throw new IllegalStateException();try(Cursor c=a.getContentResolver().query(DATA,new String[]{"_id","mimetype","data1","data2","data3"},"raw_contact_id=? AND (mimetype=? OR mimetype=? OR mimetype=?)",new String[]{Long.toString(p.rawId),NAME,EMAIL,PHOTO},"_id ASC")){if(c!=null)while(c.moveToNext()){String type=c.getString(1);if(NAME.equals(type)&&fields.nameId<0){fields.nameId=c.getLong(0);fields.oldName=Objects.toString(c.getString(2),"");fields.first=Objects.toString(c.getString(3),"");fields.last=Objects.toString(c.getString(4),"");if(fields.first.isEmpty()&&fields.last.isEmpty())fields.first=fields.oldName;}else if(EMAIL.equals(type)&&fields.emailId<0){fields.emailId=c.getLong(0);fields.email=Objects.toString(c.getString(2),"");}else if(PHOTO.equals(type)&&fields.photoId<0){fields.photoId=c.getLong(0);}}}return fields;}
    private EditText field(String label,String value,int type){a.add(a.body,a.text(label,16,a.ink,true),4);EditText e=new EditText(a);e.setSingleLine(true);a.styleInput(e);e.setInputType(type);e.setText(value);e.setContentDescription(label);a.add(a.body,e,14);return e;}
    private EditText contactSearch;
    void refreshIfIdle(){
        if(!canRead()||contactsList==null){show(false);return;}
        if(contactsReady&&displayedContactsGeneration==contacts.generation())return;
        rememberContacts();renderContacts(contactsList);
    }

    void backFromEditor(){if(pendingEdit!=null&&canRead())detail(pendingEdit);else backToList();}
    private void editContact(Person p){
        if(p!=null&&!canRead()){a.message(a.getString(R.string.ui_contacts_unavailable_49bc8f),a.getString(R.string.ui_allow_contact_access_before_editing_the_co_089434));return;}pendingEdit=p;pendingEditor=true;if(!a.permit(Manifest.permission.WRITE_CONTACTS,215))return;pendingEditor=false;
        activeFields=null;photoLoading=false;long generation=++editorGeneration;
        a.start("contact_editor",p==null?a.getString(R.string.ui_new_contact_312b98):a.getString(R.string.ui_edit_contact_06cfca));
        a.info(a.getString(R.string.ui_edit_the_selected_contact_card_existing_ot_1128d7));
        a.action(R.string.ui_other_fields_android_editor_548d8f,()->a.external(p==null?new Intent(Intent.ACTION_INSERT,ContactsContract.Contacts.CONTENT_URI):new Intent(Intent.ACTION_EDIT,ContentUris.withAppendedId(ContactsContract.Contacts.CONTENT_URI,p.id()))));
        LinearLayout loading=a.loading(a.getString(R.string.ui_loading_contact_bfb5bb));
        a.loadRead(()->readFields(p),fields->{if(generation!=editorGeneration)return;loading.setVisibility(android.view.View.GONE);activeFields=fields;
            int text=android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS;
            EditText first=field(a.getString(R.string.ui_name_13030d),fields.first,text),last=field(a.getString(R.string.ui_last_name_4f8ad7),fields.last,text),number=field(a.getString(R.string.ui_selected_phone_c4fc98),p==null?"":p.number(),android.text.InputType.TYPE_CLASS_PHONE),extra=field(a.getString(R.string.ui_other_number_optional_5d2082),"",android.text.InputType.TYPE_CLASS_PHONE),email=field(a.getString(R.string.ui_email_optional_0ccc79),fields.email,android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
            photoButton=a.button(fields.photoId>=0?a.getString(R.string.ui_change_photo_9c78b0):a.getString(R.string.ui_choose_photo_b95885),a.surface,a.ink,()->{if(saving)return;a.pickMedia("image/*",CONTACT_PHOTO);});a.add(a.body,photoButton,8);
            a.action(R.string.ui_remove_contact_photo_e26903,()->{if(saving||photoLoading)return;fields.removePhoto=true;fields.newPhoto=null;photoButton.setText(a.getString(R.string.ui_photo_to_remove_choose_another_photo_739882));});
            Button save=a.button(R.string.ui_save_contact_921501,a.accent,a.onAccent,()->{
                if(saving||photoLoading){if(photoLoading)a.message(a.getString(R.string.ui_wait_for_the_photo_f0dadb),a.getString(R.string.ui_the_photo_is_still_loading_3027e2));return;}String f=first.getText().toString().trim(),l=last.getText().toString().trim(),tel=number.getText().toString().trim(),other=extra.getText().toString().trim(),mail=email.getText().toString().trim();
                if((f.isEmpty()&&l.isEmpty())||!NativeLogic.validPhone(tel)||(!other.isEmpty()&&(!NativeLogic.validPhone(other)||norm(other).equals(norm(tel))))||(!mail.isEmpty()&&!android.util.Patterns.EMAIL_ADDRESS.matcher(mail).matches())){a.message(a.getString(R.string.ui_check_the_details_8b876b),a.getString(R.string.ui_enter_a_name_and_valid_number_an_optional_83c132));return;}
                saving=true;byte[] photo=fields.newPhoto;boolean remove=fields.removePhoto;photoButton.setEnabled(false);
                a.load(()->{try{boolean ok=saveContact(p,fields,f,l,tel,mail,other,photo,remove);if(ok&&p!=null)for(Person favorite:favorites())if(norm(favorite.number()).equals(norm(p.number()))&&favorite.name().equals(p.name()))a.prefs.edit().putString(favorite.lookup(),(f+" "+l).trim()+"\n"+tel).apply();if(ok)invalidateContacts();return ok;}catch(Exception ex){return false;}finally{saving=false;}},ok->{photoButton.setEnabled(true);if(ok){backToList();}else a.message(a.getString(R.string.ui_save_failed_77ca39),a.getString(R.string.ui_the_contact_card_may_have_changed_or_be_re_287540));});
            });a.add(a.body,save,12);
        });
    }
    void photoResult(int result,Intent data){
        if(result!=android.app.Activity.RESULT_OK||data==null||data.getData()==null||!"contact_editor".equals(a.screen)||activeFields==null)return;
        EditData fields=activeFields;Uri uri=data.getData();photoLoading=true;photoButton.setEnabled(false);
        a.loadRead(()->{try{return decodePhoto(uri);}catch(Exception e){return null;}},bytes->{if(activeFields!=fields)return;photoLoading=false;photoButton.setEnabled(true);if(bytes==null){a.message(a.getString(R.string.ui_photo_unavailable_f33215),a.getString(R.string.ui_could_not_read_the_selected_image_96d70c));return;}fields.newPhoto=bytes;fields.removePhoto=false;photoButton.setText(a.getString(R.string.ui_new_photo_selected_change_e73cd5));});
    }
    private byte[] decodePhoto(Uri uri)throws Exception{
        BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
        try(java.io.InputStream in=a.getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(in,null,o);}
        if(o.outWidth<=0||o.outHeight<=0)return null;o.inSampleSize=1;while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>768)o.inSampleSize*=2;o.inJustDecodeBounds=false;
        Bitmap bitmap;try(java.io.InputStream in=a.getContentResolver().openInputStream(uri)){bitmap=BitmapFactory.decodeStream(in,null,o);}if(bitmap==null)return null;
        Bitmap oriented=MediaOrientation.apply(a,uri,bitmap);
        Bitmap small=oriented;
        try{int max=Math.max(oriented.getWidth(),oriented.getHeight());if(max>384)small=Bitmap.createScaledBitmap(oriented,Math.max(1,oriented.getWidth()*384/max),Math.max(1,oriented.getHeight()*384/max),true);java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();return small.compress(Bitmap.CompressFormat.JPEG,85,out)?out.toByteArray():null;}
        finally{if(small!=oriented)small.recycle();oriented.recycle();}
    }
    private ContentProviderOperation.Builder dataInsert(long raw,String mime){ContentProviderOperation.Builder b=ContentProviderOperation.newInsert(DATA).withValue("mimetype",mime);return raw<0?b.withValueBackReference("raw_contact_id",0):b.withValue("raw_contact_id",raw);}
    private ContentProviderOperation.Builder dataUpdate(long id,long raw,String mime){return ContentProviderOperation.newUpdate(ContentUris.withAppendedId(DATA,id)).withSelection("raw_contact_id=? AND mimetype=?",new String[]{Long.toString(raw),mime}).withExpectedCount(1);}
    private boolean saveContact(Person p,EditData fields,String first,String last,String tel,String email,String other,byte[] photo,boolean removePhoto)throws Exception{
        ArrayList<ContentProviderOperation> ops=new ArrayList<>();long raw=p==null?-1:p.rawId;
        if(p==null)ops.add(ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI).withValue(ContactsContract.RawContacts.ACCOUNT_TYPE,null).withValue(ContactsContract.RawContacts.ACCOUNT_NAME,null).build());
        else if(raw<0||p.dataId<0||!stillContact(p))return false;
        if(p==null||!first.equals(fields.first)||!last.equals(fields.last)){ContentProviderOperation.Builder n=fields.nameId<0?dataInsert(raw,NAME):dataUpdate(fields.nameId,raw,NAME);ops.add(n.withValue("data2",first).withValue("data3",last).build());}
        if(p==null)ops.add(dataInsert(raw,PHONE).withValue("data1",tel).withValue("data2",ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE).build());
        else if(!tel.equals(p.number()))ops.add(ContentProviderOperation.newUpdate(ContentUris.withAppendedId(DATA,p.dataId)).withSelection("raw_contact_id=? AND mimetype=? AND data1=?",new String[]{Long.toString(raw),PHONE,p.number()}).withExpectedCount(1).withValue("data1",tel).build());
        if(!email.equals(fields.email)){if(email.isEmpty()&&fields.emailId>=0)ops.add(ContentProviderOperation.newDelete(ContentUris.withAppendedId(DATA,fields.emailId)).withSelection("raw_contact_id=? AND mimetype=? AND data1=?",new String[]{Long.toString(raw),EMAIL,fields.email}).withExpectedCount(1).build());else if(!email.isEmpty())ops.add((fields.emailId<0?dataInsert(raw,EMAIL).withValue("data2",ContactsContract.CommonDataKinds.Email.TYPE_HOME):dataUpdate(fields.emailId,raw,EMAIL)).withValue("data1",email).build());}
        if(!other.isEmpty()){
            boolean exists=false;if(raw>=0)try(Cursor c=a.getContentResolver().query(DATA,new String[]{"data1"},"raw_contact_id=? AND mimetype=?",new String[]{Long.toString(raw),PHONE},null)){if(c!=null)while(c.moveToNext())if(norm(other).equals(norm(c.getString(0))))exists=true;}
            if(!exists)ops.add(dataInsert(raw,PHONE).withValue("data1",other).withValue("data2",ContactsContract.CommonDataKinds.Phone.TYPE_OTHER).build());
        }
        if(photo!=null)ops.add((fields.photoId<0?dataInsert(raw,PHOTO):dataUpdate(fields.photoId,raw,PHOTO)).withValue("data15",photo).build());
        else if(removePhoto&&fields.photoId>=0)ops.add(ContentProviderOperation.newDelete(ContentUris.withAppendedId(DATA,fields.photoId)).withSelection("raw_contact_id=? AND mimetype=?",new String[]{Long.toString(raw),PHOTO}).withExpectedCount(1).build());
        if(!ops.isEmpty())a.getContentResolver().applyBatch(ContactsContract.AUTHORITY,ops);return true;
    }
    volatile int missed=-1;
    void refreshMissed(){
        if(!a.permissions.has(Manifest.permission.READ_CALL_LOG)){missed=-1;a.missedLabel();return;}
        a.loadRead("missed",()->{try(Cursor c=a.getContentResolver().query(CallLog.Calls.CONTENT_URI,new String[]{CallLog.Calls._ID},CallLog.Calls.TYPE+"=? AND "+CallLog.Calls.NEW+"=1",new String[]{String.valueOf(CallLog.Calls.MISSED_TYPE)},null,a.readSignal())){return c==null?-1:c.getCount();}catch(RuntimeException e){return -1;}},n->{missed=n;a.missedLabel();});
    }
    private void detail(Person p){a.start("contact_detail",p.name());Button profile=card(p,()->{});
        String title=Objects.toString(p.name(),""),subtitle=Objects.toString(p.number(),""),combined=title+"\n"+subtitle;
        android.text.SpannableString identity=new android.text.SpannableString(combined);
        if(!title.isEmpty())identity.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD),0,title.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        if(!subtitle.isEmpty())identity.setSpan(new android.text.style.ForegroundColorSpan(a.muted),title.length()+1,combined.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        profile.setText(identity);profile.setBackground(a.design.shape(a.surface,a.line,14));profile.setElevation(0);HoldPress.cancel(profile);profile.setOnClickListener(null);profile.setClickable(false);profile.setFocusable(false);profile.setOnTouchListener(null);profile.setContentDescription(null);a.add(a.body,profile,14);a.primary(R.string.ui_call_727b37,()->a.dial(p.number()));
        Intent sms=new Intent(Intent.ACTION_SENDTO,Uri.fromParts("smsto",p.number(),null));
        if(sms.resolveActivity(a.getPackageManager())!=null)a.action(R.string.ui_send_sms_76877a,()->a.external(sms));
        if(packageInstalled("com.whatsapp")||packageInstalled("com.whatsapp.w4b"))a.action(R.string.ui_open_whatsapp_chat_b05cb2,()->{String number=international(p.number());if(number==null){a.info(a.getString(R.string.ui_whatsapp_needs_a_number_with_an_internatio_b17b5e));return;}Intent i=new Intent(Intent.ACTION_VIEW,Uri.parse("https://wa.me/"+number.substring(1))).setPackage("com.whatsapp");if(!a.launch(i))a.external(new Intent(Intent.ACTION_VIEW,i.getData()).setPackage("com.whatsapp.w4b"));});
        a.heading(a.getString(R.string.ui_manage_contacts_9e0313));
        if(p.lookup()!=null&&p.lookup().startsWith("fav_"))a.action(R.string.ui_remove_from_favorites_7f61db,()->{a.prefs.edit().remove(p.lookup()).apply();backToList();});else a.action(R.string.ui_add_to_favorites_b5037a,()->{for(Person f:favorites())if(norm(f.number()).equals(norm(p.number()))){backToList();return;}addFavorite(p.name(),p.number());backToList();});
        if(p.id()>=0){a.action(R.string.ui_edit_contact_06cfca,()->editContact(p));if(canRead())a.loadRead(()->numbersFor(p.id()),rows->{List<Person> numbers=displayNumbers(rows);String current=norm(p.number());numbers.removeIf(q->q.id()!=p.id()||norm(q.number()).equals(current));if(!numbers.isEmpty()){a.heading(a.getString(R.string.ui_other_numbers_71e379));for(Person q:numbers)a.action(q.phoneLabel().isEmpty()?q.number():q.number()+" · "+q.phoneLabel(),()->detail(q));}});}a.action(R.string.ui_call_history_for_this_contact_6174b1,()->history(p));
    }
    private boolean packageInstalled(String name){try{return a.getPackageManager().getApplicationInfo(name,0).enabled;}catch(android.content.pm.PackageManager.NameNotFoundException|RuntimeException e){return false;}}
    void duplicatesPermissionResult(){if("duplicates".equals(a.screen)&&canRead())duplicates(false);}
    private void duplicates(){duplicates(true);}
    private void duplicates(boolean ask){a.start("duplicates",a.getString(R.string.ui_possible_duplicates_a0ea23));if(!canRead()){a.info(a.getString(R.string.ui_allow_read_access_from_contacts_46d1cc));if(ask)a.permit(Manifest.permission.READ_CONTACTS,222);return;}a.loadRead(this::all,rows->{Map<String,List<Person>> groups=new LinkedHashMap<>();for(Person p:rows){String key=p.numberKey;if(key!=null&&!key.isEmpty())groups.computeIfAbsent(key,k->new ArrayList<>()).add(p);}int count=0;for(List<Person> group:groups.values()){Set<Long> ids=new HashSet<>();for(Person p:group)ids.add(p.id());if(ids.size()<2)continue;count++;a.heading(group.get(0).number());for(Person p:group)a.add(a.body,card(p,()->detail(p)),8);List<Person> distinct=new ArrayList<>();Set<Long> found=new HashSet<>();for(Person p:group)if(p.rawId>=0&&found.add(p.id()))distinct.add(p);if(distinct.size()>1)a.action(R.string.ui_link_two_contact_cards_6910d3,()->choosePair(distinct));}if(count==0)a.info(a.getString(R.string.ui_no_number_shared_by_multiple_contacts_6c58bf));else a.info(a.getString(R.string.ui_check_the_contact_cards_before_editing_you_e6d396));});}
    private List<Person> pendingPair;
    void linkPermissionResult(boolean granted){List<Person> rows=pendingPair;pendingPair=null;if(granted&&rows!=null&&"duplicates".equals(a.screen))choosePair(rows);else if(!granted)a.info(a.getString(R.string.ui_permission_denied_no_contacts_were_changed_908218));}
    private void choosePair(List<Person> rows){pendingPair=rows;if(!a.permit(Manifest.permission.WRITE_CONTACTS,218))return;pendingPair=null;String[] labels=rows.stream().map(p->p.name()+" · "+p.number()).toArray(String[]::new);a.dialog().setTitle(a.getString(R.string.ui_first_card_57557e)).setItems(labels,(d,i)->a.dialog().setTitle(a.getString(R.string.ui_second_card_d4b864)).setItems(labels,(dd,j)->{if(i==j){a.info(a.getString(R.string.ui_select_two_different_cards_4d2a7c));return;}Person x=rows.get(i),y=rows.get(j);a.dialog().setTitle(a.getString(R.string.ui_link_contacts_a112be)).setMessage(x.name()+" + "+y.name()+a.getString(R.string.ui_android_will_combine_the_display_without_d_b3bf78)).setNegativeButton(a.getString(R.string.ui_cancel_6c3de5),null).setPositiveButton(a.getString(R.string.ui_link_2671bb),(ddd,w)->a.load(()->link(x,y),ok->{if(ok){invalidateContacts();duplicates();}else a.info(a.getString(R.string.ui_linking_failed_contact_cards_may_have_chan_a7404c));})).show();}).show()).show();}
    private boolean link(Person x,Person y){try{if(x.rawId<0||y.rawId<0||x.rawId==y.rawId||!stillContact(x)||!stillContact(y))return false;ContentValues values=new ContentValues();values.put(ContactsContract.AggregationExceptions.TYPE,ContactsContract.AggregationExceptions.TYPE_KEEP_TOGETHER);values.put(ContactsContract.AggregationExceptions.RAW_CONTACT_ID1,x.rawId);values.put(ContactsContract.AggregationExceptions.RAW_CONTACT_ID2,y.rawId);return a.getContentResolver().update(ContactsContract.AggregationExceptions.CONTENT_URI,values,null,null)>0;}catch(RuntimeException e){return false;}}
    private boolean stillContact(Person p){try(Cursor c=a.getContentResolver().query(ContentUris.withAppendedId(ContactsContract.RawContacts.CONTENT_URI,p.rawId),new String[]{"contact_id","deleted"},null,null,null)){return c!=null&&c.moveToFirst()&&c.getLong(0)==p.id()&&c.getInt(1)==0;}}
    private static final int CALL_PAGE_SIZE=50;
    private static final class CallRow {
        final long id,date;final String name,number,key,account,component;final int type,presentation;
        CallRow(long id,long date,String name,String number,String key,int type,int presentation,String component,String account){this.id=id;this.date=date;this.name=name;this.number=number;this.key=key;this.type=type;this.presentation=presentation;this.component=component;this.account=account;}
        boolean missed(){return type==CallLog.Calls.MISSED_TYPE;}
    }
    private static final class CallPage{final List<CallRow> rows;final boolean more,failed;CallPage(List<CallRow> r,boolean m,boolean f){rows=r;more=m;failed=f;}}
    private CallPage recentRows(CallRow before,Person person,boolean onlyMissed,int limit,CallRow preserveThrough){
        int ceiling=preserveThrough==null?limit:(int)Math.min(Integer.MAX_VALUE-1L,(long)limit+CALL_PAGE_SIZE);
        PhoneIdentity.Normalizer identity=normalizer();
        List<CallRow> rows=new ArrayList<>();Set<String> numbers=new HashSet<>();
        try{
            if(person!=null){numbers.add(identity.key(person.number()));if(person.id()>=0&&canRead())for(Person p:numbersFor(person.id()))numbers.add(identity.key(p.number()));numbers.remove("");}
            List<String> conditions=new ArrayList<>(),args=new ArrayList<>();
            if(onlyMissed){conditions.add(CallLog.Calls.TYPE+"=?");args.add(String.valueOf(CallLog.Calls.MISSED_TYPE));}
            if(before!=null){conditions.add("("+CallLog.Calls.DATE+"<? OR ("+CallLog.Calls.DATE+"=? AND "+CallLog.Calls._ID+"<?))");args.add(Long.toString(before.date));args.add(Long.toString(before.date));args.add(Long.toString(before.id));}
            Uri uri=CallLog.Calls.CONTENT_URI;
            // Contact history needs canonical matching before limiting; stop after 51 matching rows.
            if(person==null)uri=uri.buildUpon().appendQueryParameter(CallLog.Calls.LIMIT_PARAM_KEY,Integer.toString(ceiling+1)).build();
            try(Cursor c=a.getContentResolver().query(uri,new String[]{CallLog.Calls._ID,CallLog.Calls.DATE,CallLog.Calls.CACHED_NAME,CallLog.Calls.NUMBER,CallLog.Calls.TYPE,CallLog.Calls.NUMBER_PRESENTATION,CallLog.Calls.PHONE_ACCOUNT_COMPONENT_NAME,CallLog.Calls.PHONE_ACCOUNT_ID},conditions.isEmpty()?null:String.join(" AND ",conditions),args.isEmpty()?null:args.toArray(new String[0]),CallLog.Calls.DATE+" DESC, "+CallLog.Calls._ID+" DESC",a.readSignal())){
                if(c==null)return new CallPage(Collections.emptyList(),false,true);
                while(c.moveToNext()){a.checkRead();String number=c.getString(3),key=identity.key(number);int presentation=c.getInt(5);if(person!=null&&(presentation!=CallLog.Calls.PRESENTATION_ALLOWED||!numbers.contains(key)))continue;if(rows.size()>=limit){
                    CallRow tail=rows.get(rows.size()-1);
                    if(preserveThrough==null||rows.size()>=ceiling||CallGrouping.atOrBefore(tail.date,tail.id,preserveThrough.date,preserveThrough.id))return new CallPage(rows,true,false);
                }rows.add(new CallRow(c.getLong(0),c.getLong(1),c.getString(2),number,key,c.getInt(4),presentation,c.getString(6),c.getString(7)));}
            }
            return new CallPage(rows,false,false);
        }catch(android.os.OperationCanceledException e){throw e;}catch(RuntimeException e){return new CallPage(Collections.emptyList(),false,true);}
    }
    private Person historyPerson;private int callFirst,callTop;private boolean onlyMissed;private NativeList callsList;private int callGeneration;private boolean retryAppend;private int retainedCallCount=CALL_PAGE_SIZE;private final List<Long> visibleCallIds=new ArrayList<>();private boolean callsReady,callsLoading,callsMore,callsFailed;private final List<CallRow> loadedCalls=new ArrayList<>();
    void refreshRecent(){if(!a.permissions.has(Manifest.permission.READ_CALL_LOG))return;if(callsList==null){showCalls(historyPerson,onlyMissed);return;}callFirst=callsList.first();callTop=callsList.top();renderCalls(callsList,false);}
    void recent(){openCalls(null,false);}
    void recentMissed(){openCalls(null,true);}
    private void history(Person p){openCalls(p,false);}
    private void openCalls(Person p,boolean filter){if(historyPerson!=p||onlyMissed!=filter){callsList=null;callFirst=callTop=0;retainedCallCount=CALL_PAGE_SIZE;}historyPerson=p;onlyMissed=filter;showCalls(p,filter,true);}
    private void showCalls(Person p,boolean filter){showCalls(p,filter,false);}
    private void showCalls(Person p,boolean filter,boolean ask){historyPerson=p;onlyMissed=filter;a.start(p==null?"recent":"contact_history",p==null?(filter?a.getString(R.string.ui_missed_calls_d578d2):a.getString(R.string.ui_recent_calls_7b4daf)):a.getString(R.string.ui_calls_e305cd)+p.name());
        if(!a.permissions.has(Manifest.permission.READ_CALL_LOG)){callsList=null;a.info(a.getString(R.string.ui_to_view_calls_allow_essentia_to_read_the_c_aa6792));if(ask)a.permit(Manifest.permission.READ_CALL_LOG,202);a.action(R.string.ui_open_phone_5f3bbc,()->{if(p==null)a.openSystemCalls();else a.dial(p.number());});return;}
        if(p==null){LinearLayout nav=a.horizontal();a.addNav(nav,a.button(filter?a.getString(R.string.ui_all_f89ce8):a.getString(R.string.ui_missed_b558b2),a.surface,a.ink,()->openCalls(null,!filter)),0);a.addNav(nav,a.button(R.string.ui_phone_398dc6,a.surface,a.ink,a::openSystemCalls),6);a.add(a.body,nav,6);}
        if(p==null)a.action(R.string.ess_clear_calls,this::confirmClearCalls);
        NativeList list=new NativeList(a,a.body);callsList=list;callsReady=false;loadedCalls.clear();renderCalls(list,false);
    }
    void confirmClearCalls(){a.dialog().setTitle(a.getString(R.string.ess_clear_calls)).setMessage(a.getString(R.string.ess_clear_calls_confirm)).setNegativeButton(a.getString(R.string.ui_cancel_6c3de5),null).setPositiveButton(a.getString(R.string.ess_clear_calls),(d,w)->{if(a.permit(Manifest.permission.WRITE_CALL_LOG,220)){a.load(()->a.getContentResolver().delete(CallLog.Calls.CONTENT_URI,null,null),n->{callFirst=callTop=0;retainedCallCount=CALL_PAGE_SIZE;loadedCalls.clear();renderCalls(callsList,false);refreshMissed();});}}).show();}
    void callsPermissionResult(){showCalls(historyPerson,onlyMissed);}
    void backFromHistory(){if(historyPerson!=null)detail(historyPerson);else show();}
    private String callType(CallRow row){return a.getString(row.type==CallLog.Calls.INCOMING_TYPE?R.string.ui_incoming_96421c:row.type==CallLog.Calls.OUTGOING_TYPE?R.string.ui_outgoing_04fc33:row.missed()?R.string.ui_missed_0b6ad3:R.string.ui_other_2cfd1e);}
    private String callName(CallRow row){if(row.presentation!=CallLog.Calls.PRESENTATION_ALLOWED)return a.getString(R.string.ui_unknown_number_33052e);return row.name==null||row.name.trim().isEmpty()?Objects.toString(row.number,a.getString(R.string.ui_unknown_number_33052e)):row.name;}
    private boolean callable(CallRow row){return row.presentation==CallLog.Calls.PRESENTATION_ALLOWED&&NativeLogic.validPhone(row.number);}
    private void dialCall(CallRow row){if(callable(row))a.dial(row.number);else a.message(a.getString(R.string.ui_number_unavailable_8285b7),a.getString(R.string.ui_you_cannot_call_back_this_number_from_the_6f8c81));}
    private boolean sameGroup(CallRow x,CallRow y,java.time.ZoneId zone){return CallGrouping.same(x.key,y.key,x.type,y.type,x.date,y.date,zone,callable(x)&&callable(y),Objects.equals(x.account,y.account)&&Objects.equals(x.component,y.component));}
    private void openGroup(List<CallRow> group){CallRow first=group.get(0);if(group.size()==1){dialCall(first);return;}java.text.DateFormat day=java.text.DateFormat.getDateInstance(java.text.DateFormat.MEDIUM,a.locale()),time=android.text.format.DateFormat.getTimeFormat(a);String[] details=new String[group.size()];for(int i=0;i<group.size();i++){CallRow row=group.get(i);details[i]=callType(row)+" · "+day.format(new Date(row.date))+" · "+time.format(new Date(row.date))+"\n"+callName(row)+"\n"+a.getString(R.string.ui_call_4ca746)+row.number;}a.dialog().setTitle(callName(first)).setItems(details,(d,i)->dialCall(group.get(i))).setNegativeButton(a.getString(R.string.ui_close_a3be8a),null).show();}
    private void displayCalls(NativeList list){displayCalls(list,-1);}
    private void displayCalls(NativeList list,long anchor){
        visibleCallIds.clear();int anchorIndex=-1;
        ArrayList<NativeList.Row> rows=new ArrayList<>();java.time.ZoneId zone=java.time.ZoneId.systemDefault();java.text.DateFormat day=java.text.DateFormat.getDateInstance(java.text.DateFormat.FULL,a.locale()),time=android.text.format.DateFormat.getTimeFormat(a);java.time.LocalDate lastDay=null;
        for(int i=0;i<loadedCalls.size();){CallRow first=loadedCalls.get(i);java.time.LocalDate date=CallGrouping.day(first.date,zone);if(!date.equals(lastDay)){rows.add(new NativeList.Row(day.format(new Date(first.date)),a.muted,null));visibleCallIds.add(-1L);lastDay=date;}int end=i+1;while(end<loadedCalls.size()&&sameGroup(first,loadedCalls.get(end),zone))end++;List<CallRow> group=new ArrayList<>(loadedCalls.subList(i,end));for(CallRow member:group)if(member.id==anchor)anchorIndex=rows.size();visibleCallIds.add(first.id);String count=group.size()>1?" ("+java.text.NumberFormat.getIntegerInstance(a.locale()).format(group.size())+")":"";String label=callName(first)+count+"\n"+callType(first)+" · "+time.format(new Date(first.date));rows.add(new NativeList.Row(label,first.missed()?a.danger:a.ink,()->openGroup(group),()->a.highContrast()?ColorfulArt.icon(a,R.drawable.ic_recent,first.missed()?a.danger:a.accent):a.getDrawable(first.missed()?R.drawable.art_call_missed:first.type==CallLog.Calls.INCOMING_TYPE?R.drawable.art_call_incoming:first.type==CallLog.Calls.OUTGOING_TYPE?R.drawable.art_call_outgoing:R.drawable.art_recent).mutate(),36));i=end;}
        if(rows.isEmpty()&&!callsLoading&&!callsFailed)rows.add(new NativeList.Row(a.getString(onlyMissed?R.string.ui_no_missed_calls_5bddbf:R.string.ui_no_calls_5a9069),a.muted,null));
        if(callsLoading)rows.add(new NativeList.Row(a.getString(R.string.ui_loading_calls_fac978),a.muted,null));else if(callsFailed)rows.add(new NativeList.Row(a.getString(R.string.ui_operation_failed_try_again_ca1d91),a.danger,()->renderCalls(list,retryAppend)));else if(callsMore)rows.add(new NativeList.Row(a.getString(R.string.ess_older_calls),a.accent,()->renderCalls(list,true)));
        if(anchorIndex>=0)callFirst=anchorIndex;
        list.setRows(rows,callFirst,callTop);
    }
    private void renderCalls(NativeList list,boolean append){
        if(list==null||callsList!=list||!("recent".equals(a.screen)||"contact_history".equals(a.screen)))return;
        if(append&&callsLoading)return;
        if(append){callFirst=list.first();callTop=list.top();}
        CallRow before=append&&!loadedCalls.isEmpty()?loadedCalls.get(loadedCalls.size()-1):null;
        int limit=append?CALL_PAGE_SIZE:Math.min(Integer.MAX_VALUE-1,Math.max(retainedCallCount,loadedCalls.size()));
        CallRow preserveThrough=!append&&!loadedCalls.isEmpty()?loadedCalls.get(loadedCalls.size()-1):null;
        callsLoading=true;callsFailed=false;callsReady=false;
        int token=++callGeneration;
        Person p=historyPerson;boolean filter=onlyMissed;
        displayCalls(list);
        a.loadRead("recent",()->recentRows(before,p,filter,limit,preserveThrough),page->{
            if(token!=callGeneration||callsList!=list)return;
            long anchor=-1;
            if(!loadedCalls.isEmpty()){
                callFirst=list.first();callTop=list.top();
                // Keep the first visible call stable even if new rows or headers were inserted.
                if(callFirst<visibleCallIds.size()&&callFirst>=0)anchor=visibleCallIds.get(callFirst);
            }
            callsLoading=false;callsFailed=page.failed;retryAppend=append;
            if(!page.failed){
                if(!append)loadedCalls.clear();
                loadedCalls.addAll(page.rows);callsMore=page.more;
                retainedCallCount=Math.max(CALL_PAGE_SIZE,loadedCalls.size());
            }
            callsReady=true;displayCalls(list,anchor);
        });
    }
}
