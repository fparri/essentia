// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;

import android.Manifest;
import android.content.*;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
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
    static final class Person { private final String name,number,photo,lookup;private final long id;private long dataId=-1,rawId=-1; Person(String n,String p,String f,String l,long i){name=n;number=p;photo=f;lookup=l;id=i;}String name(){return name;}String number(){return number;}String photo(){return photo;}String lookup(){return lookup;}long id(){return id;} }
    List<Person> favorites(){
        ArrayList<Person> rows=new ArrayList<>();
        for(Map.Entry<String,?> e:a.prefs.getAll().entrySet())if(e.getKey().startsWith("fav_")&&e.getValue() instanceof String){String[] x=((String)e.getValue()).split("\n",2);if(x.length==2)rows.add(new Person(x[0],x[1],"",e.getKey(),-1));}
        List<String> order=Arrays.asList(a.prefs.getString("fav_order","").split(","));
        rows.sort(Comparator.comparingInt((Person x)->{int i=order.indexOf(x.lookup());return i<0?Integer.MAX_VALUE:i;}).thenComparing(Person::name,String.CASE_INSENSITIVE_ORDER));return rows;
    }
    boolean canRead(){return a.permissions.has(Manifest.permission.READ_CONTACTS);}
    private static final class ContactPage {final List<Person> rows;final boolean more;ContactPage(List<Person> r,boolean m){rows=r;more=m;}}
    List<Person> all(){return contactPage("",0,Integer.MAX_VALUE).rows;}
    private ContactPage contactPage(String query,int offset,int limit){
        ArrayList<Person> rows=new ArrayList<>();if(!canRead())return new ContactPage(rows,false);int skipped=0;
        try(Cursor c=a.getContentResolver().query(PHONES,new String[]{"display_name","data1","photo_thumb_uri","lookup","contact_id","_id","raw_contact_id"},null,null,"display_name COLLATE NOCASE, _id ASC")){
            if(c!=null)while(c.moveToNext()){String n=c.getString(0),p=c.getString(1);if(p==null||p.trim().isEmpty()||!NativeLogic.matches(query,n,p))continue;if(skipped<offset){skipped++;continue;}if(rows.size()>=limit)return new ContactPage(rows,true);Person row=new Person(n==null?p:n,p,c.getString(2),c.getString(3),c.getLong(4));row.dataId=c.getLong(5);row.rawId=c.getLong(6);rows.add(row);}
        }catch(RuntimeException e){throw new IllegalStateException(a.getString(R.string.ui_contacts_inaccessible_b91815),e);}return new ContactPage(rows,false);
    }
    private List<Person> numbersFor(long id){List<Person> rows=new ArrayList<>();if(!canRead()||id<0)return rows;try(Cursor c=a.getContentResolver().query(PHONES,new String[]{"display_name","data1","photo_thumb_uri","lookup","contact_id","_id","raw_contact_id"},"contact_id=?",new String[]{Long.toString(id)},"_id ASC")){if(c!=null)while(c.moveToNext()){String n=c.getString(0),p=c.getString(1);if(p==null||p.isEmpty())continue;Person row=new Person(n==null?p:n,p,c.getString(2),c.getString(3),c.getLong(4));row.dataId=c.getLong(5);row.rawId=c.getLong(6);rows.add(row);}}return rows;}
    private List<Person> favoriteMatches(List<Person> favorites){List<Person> matches=new ArrayList<>();if(!canRead()||favorites.isEmpty())return matches;Set<String> wanted=new HashSet<>();for(Person p:favorites)wanted.add(norm(p.number()));try(Cursor c=a.getContentResolver().query(PHONES,new String[]{"display_name","data1","photo_thumb_uri","lookup","contact_id","_id","raw_contact_id"},null,null,null)){if(c!=null)while(c.moveToNext()){String n=c.getString(0),p=c.getString(1);if(p==null||!wanted.contains(norm(p)))continue;Person row=new Person(n==null?p:n,p,c.getString(2),c.getString(3),c.getLong(4));row.dataId=c.getLong(5);row.rawId=c.getLong(6);matches.add(row);}}return matches;}
    private String norm(String s){return android.telephony.PhoneNumberUtils.normalizeNumber(s);}
    private Person withPhoto(Person p,List<Person> all){Person found=null;for(Person q:all)if(norm(q.number()).equals(norm(p.number()))&&ContactMatch.normalize(q.name()).equals(ContactMatch.normalize(p.name()))){if(found!=null&&found.id()!=q.id())return p;found=q;}if(found!=null){Person q=found;Person match=new Person(p.name(),p.number(),q.photo(),p.lookup(),q.id());match.dataId=q.dataId;match.rawId=q.rawId;return match;}return p;}
    private final android.util.LruCache<String,Bitmap> photoCache=new android.util.LruCache<String,Bitmap>(2*1024*1024){@Override protected int sizeOf(String key,Bitmap b){return b.getByteCount();}};
    void clearPhotos(){photoCache.evictAll();}
    private Bitmap contactPhoto(String uri)throws Exception{
        if(!canRead())return null;
        Bitmap cached=photoCache.get(uri);if(cached!=null)return cached;
        BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
        try(java.io.InputStream in=a.getContentResolver().openInputStream(Uri.parse(uri))){BitmapFactory.decodeStream(in,null,o);}
        if(o.outWidth<=0||o.outHeight<=0)return null;
        o.inSampleSize=1;while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>192)o.inSampleSize*=2;
        o.inJustDecodeBounds=false;
        try(java.io.InputStream in=a.getContentResolver().openInputStream(Uri.parse(uri))){Bitmap b=BitmapFactory.decodeStream(in,null,o);if(b!=null&&canRead())photoCache.put(uri,b);return b;}
    }
    private Button card(Person p,Runnable click){
        Button b=a.button(p.name()+"\n"+p.number(),a.surface,a.ink,click);
        b.setGravity(android.view.Gravity.CENTER_VERTICAL|android.view.Gravity.START);
        if(p.photo()!=null&&!p.photo().isEmpty()&&canRead())a.loadQuiet(()->contactPhoto(p.photo()),bitmap->{if(bitmap==null||!b.isAttachedToWindow()||!canRead())return;BitmapDrawable d=new BitmapDrawable(a.getResources(),bitmap);d.setBounds(0,0,a.dp(photoSize()),a.dp(photoSize()));b.setCompoundDrawablesRelative(d,null,null,null);b.setCompoundDrawablePadding(a.dp(12));});
        return b;
    }
    void addFavorite(String name,String number){if(number==null||number.trim().isEmpty())return;for(Person f:favorites())if(norm(f.number()).equals(norm(number)))return;a.prefs.edit().putString("fav_"+UUID.randomUUID(),(name==null?number:name)+"\n"+number).apply();}
    void configureQuick(){a.start("quick_settings",a.getString(R.string.ui_quick_contacts_74b175));a.action(a.getString(R.string.ui_number_on_home_58d60a)+a.prefs.getInt("quick_count",3),()->a.dialog().setTitle(a.getString(R.string.ui_how_many_contacts_da5dae)).setItems(new String[]{a.getString(R.string.ui_none_34bd5b),"1","2","3","4","5","6"},(d,w)->{a.prefs.edit().putInt("quick_count",w).apply();configureQuick();}).show());a.action(a.getString(R.string.ui_add_favorite_0c0618),()->a.pick(41));List<Person> rows=favorites();for(int i=0;i<rows.size();i++){int pos=i;Person p=rows.get(i);a.action(p.name(),()->a.dialog().setTitle(p.name()).setItems(new String[]{a.getString(R.string.ui_move_up_c3c3af),a.getString(R.string.ui_move_down_ed83b6),a.getString(R.string.ui_remove_9b4acd)},(d,w)->{if(w==2)a.prefs.edit().remove(p.lookup()).apply();else{int to=pos+(w==0?-1:1);if(to>=0&&to<rows.size())Collections.swap(rows,pos,to);List<String> ids=new ArrayList<>();for(Person x:rows)ids.add(x.lookup());a.prefs.edit().putString("fav_order",String.join(",",ids)).apply();}configureQuick();}).show());}}
    List<Person> homeFavorites(){List<Person> f=favorites();int count=Math.max(0,Math.min(6,Math.min(a.prefs.getInt("quick_count",3),f.size())));return new ArrayList<>(f.subList(0,count));}
    Button homeFavoriteButton(Person p){Button b=a.button(p.name(),a.surface,a.ink,()->a.dial(p.number()));b.setContentDescription(a.getString(R.string.ui_call_4ca746)+p.name()+", "+p.number());android.graphics.drawable.Drawable icon=ColorfulArt.icon(a,R.drawable.ic_contacts,a.accent);a.styleHomeTile(b,icon);a.design.colorful(b,R.drawable.ic_contacts);return b;}
    void fillHomePhotos(List<Person> favorites,List<Button> buttons){if(!canRead())return;List<Person> snapshot=new ArrayList<>(favorites);List<Button> targets=new ArrayList<>(buttons);a.loadQuiet(()->favoriteMatches(snapshot),rows->{for(int i=0;i<snapshot.size();i++){Person p=withPhoto(snapshot.get(i),rows);Button b=targets.get(i);if(p.photo()==null||p.photo().isEmpty()||!b.isAttachedToWindow())continue;a.loadQuiet(()->contactPhoto(p.photo()),bitmap->{if(bitmap==null||!b.isAttachedToWindow()||!canRead())return;BitmapDrawable d=new BitmapDrawable(a.getResources(),bitmap);d.setBounds(0,0,a.dp(30),a.dp(30));b.setCompoundDrawables(null,d,null,null);});}});}
    private void addFavoriteRow(LinearLayout holder,Person p){
        if(a.getResources().getConfiguration().screenWidthDp<350||a.getResources().getConfiguration().fontScale*a.scale>1.3f){a.add(holder,card(p,()->detail(p)),4);a.add(holder,a.button(a.getString(R.string.ui_call_4ca746)+p.name(),a.accent,a.onAccent,()->a.dial(p.number())),8);return;}
        LinearLayout row=a.horizontal();Button details=card(p,()->detail(p));row.addView(details,new LinearLayout.LayoutParams(0,-2,1));
        Button call=a.button(a.getString(R.string.ui_call_727b37),a.accent,a.onAccent,()->a.dial(p.number()));call.setTextSize(16*a.scale);call.setPadding(a.dp(8),a.dp(6),a.dp(8),a.dp(6));call.setContentDescription(a.getString(R.string.ui_call_4ca746)+p.name());LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.setMarginStart(a.dp(6));row.addView(call,cp);a.add(holder,row,8);
    }
    private int photoSize(){return Math.max(48,Math.min(80,a.prefs.getInt("contact_photo_size",48)));}
    private LocaleContactIndex contactIndex; private String contactQuery="",detailOrigin="contacts";private int contactFirst,contactTop;private boolean contactsReady;private final Map<String,Integer> alphabetPositions=new LinkedHashMap<>();private NativeList contactsList,favoriteList;private int favFirst,favTop;private int contactGeneration;
    void rememberLists(){rememberContacts();if(("recent".equals(a.screen)||"contact_history".equals(a.screen))&&callsList!=null&&callsReady){callFirst=callsList.first();callTop=callsList.top();}}
    private void rememberContacts(){if("contacts".equals(a.screen)&&contactsList!=null&&contactsReady){contactFirst=contactsList.first();contactTop=contactsList.top();}if("favorites".equals(a.screen)&&favoriteList!=null){favFirst=favoriteList.first();favTop=favoriteList.top();}}
    private void openDetail(Person p){rememberContacts();detailOrigin=a.screen;detail(p);}
    void backToList(){if("favorites".equals(detailOrigin))showFavorites();else show();}
    private NativeList.Row contactRow(Person p,Runnable action){return new NativeList.Row(p.name()+"\n"+p.number(),a.ink,action,()->{Bitmap b=p.photo()==null||p.photo().isEmpty()?null:contactPhoto(p.photo());return b==null?ColorfulArt.icon(a,R.drawable.ic_contacts,a.accent):new BitmapDrawable(a.getResources(),b);},photoSize());}
    private void contactOptions(){a.dialog().setTitle(a.getString(R.string.ui_manage_contacts_9e0313)).setItems(new String[]{a.getString(R.string.ui_add_favorite_0c0618),a.getString(R.string.ui_reorder_favorites_7acfba),a.getString(R.string.ui_new_contact_312b98),a.getString(R.string.ui_possible_duplicates_a0ea23),a.getString(R.string.ui_refresh_contacts_485c0c),a.getString(R.string.ui_system_contacts_d134a2)},(d,w)->{switch(w){case 0:a.pick(41);break;case 1:configureQuick();break;case 2:rememberContacts();detailOrigin=a.screen;editContact(null);break;case 3:rememberContacts();detailOrigin=a.screen;duplicates();break;case 4:show();break;case 5:a.external(new Intent(Intent.ACTION_VIEW,ContactsContract.Contacts.CONTENT_URI));break;}}).show();}
    void showFavorites(){rememberContacts();a.start("favorites",a.getString(R.string.ui_favorites_b6ac34));contactSearch=null;LinearLayout nav=a.horizontal();a.addNav(nav,a.button(a.getString(R.string.ui_contacts_d7192d),a.surface,a.ink,this::show),0);a.addNav(nav,a.button(a.getString(R.string.ui_manage_60bf39),a.surface,a.ink,this::contactOptions),6);a.add(a.body,nav,6);NativeList list=new NativeList(a,a.body);favoriteList=list;List<Person> fav=favorites();if(fav.isEmpty()){list.setRows(Collections.singletonList(new NativeList.Row(a.getString(R.string.ui_add_a_favorite_95fd70),a.accent,()->a.pick(41))),0,0);return;}java.util.function.Consumer<List<Person>> render=rows->{ArrayList<NativeList.Row> items=new ArrayList<>();for(Person raw:fav){Person p=withPhoto(raw,rows);items.add(contactRow(p,()->a.dial(p.number())));}list.setRows(items,favFirst,favTop);};render.accept(Collections.emptyList());if(canRead())a.loadQuiet(()->favoriteMatches(fav),rows->{favFirst=list.first();favTop=list.top();render.accept(rows);});}
    void show(){rememberContacts();a.start("contacts",a.getString(R.string.ui_contacts_1afd65));contactsList=null;contactsReady=false;alphabetPositions.clear();contactSearch=null;LinearLayout nav=a.horizontal();a.addNav(nav,a.button(a.getString(R.string.ui_favorites_b6ac34),a.surface,a.ink,this::showFavorites),0);a.addNav(nav,a.button(a.getString(R.string.ui_manage_60bf39),a.surface,a.ink,this::contactOptions),6);a.add(a.body,nav,6);
        if(!canRead()){a.info(a.getString(R.string.ui_allow_contact_access_to_view_your_contacts_5ebe49));a.primary(a.getString(R.string.ui_allow_access_cc99cb),()->{if(a.permit(Manifest.permission.READ_CONTACTS,201))show();});a.action(a.getString(R.string.ui_system_contacts_d134a2),()->a.external(new Intent(Intent.ACTION_VIEW,ContactsContract.Contacts.CONTENT_URI)));return;}
        EditText search=new EditText(a);search.setSingleLine(true);search.setHint(a.getString(R.string.ui_search_name_or_number_3ad478));a.styleInput(search);search.setText(contactQuery);LinearLayout searchRow=a.horizontal();searchRow.addView(search,new LinearLayout.LayoutParams(0,-2,1));Button az=a.button(a.getString(R.string.ui_az_20ec7e),a.surface,a.accent,this::alphabet);az.setContentDescription(a.getString(R.string.ui_go_to_a_contact_section_5d7b37));LinearLayout.LayoutParams azp=new LinearLayout.LayoutParams(-2,-2);azp.setMarginStart(a.dp(6));searchRow.addView(az,azp);a.add(a.body,searchRow,6);contactSearch=search;NativeList list=new NativeList(a,a.body);contactsList=list;
        final android.os.Handler debounce=new android.os.Handler(android.os.Looper.getMainLooper());Runnable refresh=()->renderContacts(list);search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int af){}public void onTextChanged(CharSequence s,int st,int b,int c){contactQuery=s.toString();contactFirst=contactTop=0;contactsReady=false;alphabetPositions.clear();contactGeneration++;debounce.removeCallbacks(refresh);debounce.postDelayed(refresh,250);}public void afterTextChanged(Editable e){}});renderContacts(list);
    }
    private void renderContacts(NativeList list){
        if(!"contacts".equals(a.screen)||contactsList!=list)return;
        int token=++contactGeneration;String q=contactQuery;contactsReady=false;alphabetPositions.clear();
        list.setRows(Collections.singletonList(new NativeList.Row(a.getString(R.string.ui_loading_contacts_f64c15),a.muted,()->{})),0,0);
        final LocaleContactIndex index=new LocaleContactIndex(a.locale());a.load(()->{List<Person> rows=contactPage(q,0,Integer.MAX_VALUE).rows;index.sort(rows,Person::name);return rows;},people->{
            if(token!=contactGeneration||list!=contactsList)return;
            ArrayList<NativeList.Row> rows=new ArrayList<>();String last="";
            contactIndex=index;for(Person p:people){String letter=index.section(p.name());if(!letter.equals(last)){alphabetPositions.put(letter,rows.size());rows.add(new NativeList.Row(letter+"   ·   "+a.getString(R.string.ui_az_20ec7e),a.accent,this::alphabet));last=letter;}rows.add(contactRow(p,()->openDetail(p)));}
            if(rows.isEmpty())rows.add(new NativeList.Row(a.getString(R.string.ui_no_contacts_found_6b7323),a.muted,()->{}));
            list.setRows(rows,contactFirst,contactTop);contactsReady=true;
        });
    }
    private void alphabet(){
        if(!"contacts".equals(a.screen)||!canRead())return;
        if(!contactsReady||alphabetPositions.isEmpty()){a.message(a.getString(R.string.ui_contact_index_374cfd),contactsReady?a.getString(R.string.ui_no_contacts_match_the_search_32683d):a.getString(R.string.ui_wait_for_contacts_to_load_then_try_again_cc407b));return;}
        final NativeList list=contactsList;final Map<String,Integer> positions=new LinkedHashMap<>(alphabetPositions);final List<String> letters=contactIndex==null?new ArrayList<>(positions.keySet()):contactIndex.labels();
        if(contactSearch!=null){android.view.inputmethod.InputMethodManager ime=a.getSystemService(android.view.inputmethod.InputMethodManager.class);if(ime!=null)ime.hideSoftInputFromWindow(contactSearch.getWindowToken(),0);contactSearch.clearFocus();}
        android.widget.ScrollView scroll=new android.widget.ScrollView(a);LinearLayout content=a.vertical();content.setPadding(a.dp(12),a.dp(8),a.dp(12),a.dp(8));scroll.addView(content);
        a.add(content,a.text(a.getString(R.string.ui_tap_the_first_letter_of_the_name_6a57d5),17,a.ink,false),8);
        android.app.AlertDialog dialog=a.dialog().setTitle(a.getString(R.string.ui_choose_a_letter_7b69ab)).setView(scroll).setNegativeButton(a.getString(R.string.ui_back_83c968),null).create();
        int cols=a.getResources().getConfiguration().screenWidthDp<350||a.scale*a.getResources().getConfiguration().fontScale>1.5f?3:4;
        for(int i=0;i<letters.size();i+=cols){LinearLayout row=a.horizontal();for(int k=0;k<cols;k++){int pos=i+k;LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMarginStart(k==0?0:a.dp(5));if(pos>=letters.size()){row.addView(new android.view.View(a),lp);continue;}String letter=letters.get(pos);Integer index=positions.get(letter);Button b=a.button(letter,index==null?a.surface:a.accent,index==null?a.muted:a.onAccent,()->{dialog.dismiss();Integer current=alphabetPositions.get(letter);if(contactsList==list&&contactsReady&&current!=null)list.jump(current);});b.setTextSize(26*a.scale);b.setPadding(a.dp(2),a.dp(4),a.dp(2),a.dp(4));b.setMinHeight(a.dp(52));b.setMinimumHeight(a.dp(52));b.setEnabled(index!=null);b.setAlpha(index==null?.48f:1f);b.setContentDescription(letter+(index==null?a.getString(R.string.ui_no_contacts_77e1f6):a.getString(R.string.ui_go_to_section_d7a7cc)));row.addView(b,lp);}a.add(content,row,5);}
        dialog.show();
    }
    void saveState(android.os.Bundle b){rememberLists();b.putString("contactQuery",contactQuery);b.putInt("contactFirst",contactFirst);b.putInt("contactTop",contactTop);b.putInt("favFirst",favFirst);b.putInt("favTop",favTop);b.putInt("callOffset",callOffset);b.putInt("callFirst",callFirst);b.putInt("callTop",callTop);b.putBoolean("onlyMissed",onlyMissed);}
    void restoreState(android.os.Bundle b){contactQuery=b.getString("contactQuery","");contactFirst=b.getInt("contactFirst");contactTop=b.getInt("contactTop");favFirst=b.getInt("favFirst");favTop=b.getInt("favTop");callOffset=0;callFirst=b.getInt("callFirst");callTop=b.getInt("callTop");onlyMissed=b.getBoolean("onlyMissed");}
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
    void refreshIfIdle(){if(contactSearch==null||!contactSearch.hasFocus())show();}

    private void editContact(Person p){
        if(p!=null&&!canRead()){a.message(a.getString(R.string.ui_contacts_unavailable_49bc8f),a.getString(R.string.ui_allow_contact_access_before_editing_the_co_089434));return;}pendingEdit=p;pendingEditor=true;if(!a.permit(Manifest.permission.WRITE_CONTACTS,215))return;pendingEditor=false;
        activeFields=null;photoLoading=false;long generation=++editorGeneration;
        a.start("contact_editor",p==null?a.getString(R.string.ui_new_contact_312b98):a.getString(R.string.ui_edit_contact_06cfca));
        a.info(a.getString(R.string.ui_edit_the_selected_contact_card_existing_ot_1128d7));
        a.action(a.getString(R.string.ui_other_fields_android_editor_548d8f),()->a.external(p==null?new Intent(Intent.ACTION_INSERT,ContactsContract.Contacts.CONTENT_URI):new Intent(Intent.ACTION_EDIT,ContentUris.withAppendedId(ContactsContract.Contacts.CONTENT_URI,p.id()))));
        LinearLayout loading=a.loading(a.getString(R.string.ui_loading_contact_bfb5bb));
        a.load(()->readFields(p),fields->{if(generation!=editorGeneration)return;loading.setVisibility(android.view.View.GONE);activeFields=fields;
            int text=android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS;
            EditText first=field(a.getString(R.string.ui_name_13030d),fields.first,text),last=field(a.getString(R.string.ui_last_name_4f8ad7),fields.last,text),number=field(a.getString(R.string.ui_selected_phone_c4fc98),p==null?"":p.number(),android.text.InputType.TYPE_CLASS_PHONE),extra=field(a.getString(R.string.ui_other_number_optional_5d2082),"",android.text.InputType.TYPE_CLASS_PHONE),email=field(a.getString(R.string.ui_email_optional_0ccc79),fields.email,android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
            photoButton=a.button(fields.photoId>=0?a.getString(R.string.ui_change_photo_9c78b0):a.getString(R.string.ui_choose_photo_b95885),a.surface,a.ink,()->{if(saving)return;try{a.startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),CONTACT_PHOTO);}catch(RuntimeException ex){a.unavailable();}});a.add(a.body,photoButton,8);
            a.action(a.getString(R.string.ui_remove_contact_photo_e26903),()->{if(saving||photoLoading)return;fields.removePhoto=true;fields.newPhoto=null;photoButton.setText(a.getString(R.string.ui_photo_to_remove_choose_another_photo_739882));});
            Button save=a.button(a.getString(R.string.ui_save_contact_921501),a.accent,a.onAccent,()->{
                if(saving||photoLoading){if(photoLoading)a.message(a.getString(R.string.ui_wait_for_the_photo_f0dadb),a.getString(R.string.ui_the_photo_is_still_loading_3027e2));return;}String f=first.getText().toString().trim(),l=last.getText().toString().trim(),tel=number.getText().toString().trim(),other=extra.getText().toString().trim(),mail=email.getText().toString().trim();
                if((f.isEmpty()&&l.isEmpty())||!NativeLogic.validPhone(tel)||(!other.isEmpty()&&(!NativeLogic.validPhone(other)||norm(other).equals(norm(tel))))||(!mail.isEmpty()&&!android.util.Patterns.EMAIL_ADDRESS.matcher(mail).matches())){a.message(a.getString(R.string.ui_check_the_details_8b876b),a.getString(R.string.ui_enter_a_name_and_valid_number_an_optional_83c132));return;}
                saving=true;byte[] photo=fields.newPhoto;boolean remove=fields.removePhoto;photoButton.setEnabled(false);
                a.load(()->{try{return saveContact(p,fields,f,l,tel,mail,other,photo,remove);}catch(Exception ex){return false;}finally{saving=false;}},ok->{photoButton.setEnabled(true);if(ok){if(p!=null)for(Person favorite:favorites())if(norm(favorite.number()).equals(norm(p.number()))&&favorite.name().equals(p.name()))a.prefs.edit().putString(favorite.lookup(),(f+" "+l).trim()+"\n"+tel).apply();clearPhotos();backToList();}else a.message(a.getString(R.string.ui_save_failed_77ca39),a.getString(R.string.ui_the_contact_card_may_have_changed_or_be_re_287540));});
            });a.add(a.body,save,12);
        });
    }
    void photoResult(int result,Intent data){
        if(result!=android.app.Activity.RESULT_OK||data==null||data.getData()==null||!"contact_editor".equals(a.screen)||activeFields==null)return;
        EditData fields=activeFields;Uri uri=data.getData();photoLoading=true;photoButton.setEnabled(false);
        a.load(()->{try{return decodePhoto(uri);}catch(Exception e){return null;}},bytes->{if(activeFields!=fields)return;photoLoading=false;photoButton.setEnabled(true);if(bytes==null){a.message(a.getString(R.string.ui_photo_unavailable_f33215),a.getString(R.string.ui_could_not_read_the_selected_image_96d70c));return;}fields.newPhoto=bytes;fields.removePhoto=false;photoButton.setText(a.getString(R.string.ui_new_photo_selected_change_e73cd5));});
    }
    private byte[] decodePhoto(Uri uri)throws Exception{
        BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
        try(java.io.InputStream in=a.getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(in,null,o);}
        if(o.outWidth<=0||o.outHeight<=0)return null;o.inSampleSize=1;while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>768)o.inSampleSize*=2;o.inJustDecodeBounds=false;
        Bitmap bitmap;try(java.io.InputStream in=a.getContentResolver().openInputStream(uri)){bitmap=BitmapFactory.decodeStream(in,null,o);}if(bitmap==null)return null;
        Bitmap oriented=bitmap;
        try(java.io.InputStream in=a.getContentResolver().openInputStream(uri)){
            int orientation=new android.media.ExifInterface(in).getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION,1);
            android.graphics.Matrix matrix=new android.graphics.Matrix();
            switch(orientation){case 2:matrix.setScale(-1,1);break;case 3:matrix.setRotate(180);break;case 4:matrix.setScale(1,-1);break;case 5:matrix.setRotate(90);matrix.postScale(-1,1);break;case 6:matrix.setRotate(90);break;case 7:matrix.setRotate(-90);matrix.postScale(-1,1);break;case 8:matrix.setRotate(-90);break;default:break;}
            if(!matrix.isIdentity())oriented=Bitmap.createBitmap(bitmap,0,0,bitmap.getWidth(),bitmap.getHeight(),matrix,true);
        }catch(Exception ignored){/* Invalid or absent EXIF: retain original orientation. */}
        Bitmap small=oriented;try{int max=Math.max(oriented.getWidth(),oriented.getHeight());if(max>384)small=Bitmap.createScaledBitmap(oriented,Math.max(1,oriented.getWidth()*384/max),Math.max(1,oriented.getHeight()*384/max),true);java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();return small.compress(Bitmap.CompressFormat.JPEG,85,out)?out.toByteArray():null;}finally{if(small!=oriented)small.recycle();if(oriented!=bitmap)oriented.recycle();bitmap.recycle();}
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
        a.load(()->{try(Cursor c=a.getContentResolver().query(CallLog.Calls.CONTENT_URI,new String[]{CallLog.Calls._ID},CallLog.Calls.TYPE+"=? AND "+CallLog.Calls.NEW+"=1",new String[]{String.valueOf(CallLog.Calls.MISSED_TYPE)},null)){return c==null?-1:c.getCount();}catch(RuntimeException e){return -1;}},n->{missed=n;a.missedLabel();});
    }
    private void detail(Person p){a.start("contact_detail",p.name());Button profile=card(p,()->{});profile.setClickable(false);profile.setFocusable(false);profile.setOnTouchListener(null);a.add(a.body,profile,14);a.primary(a.getString(R.string.ui_call_727b37),()->a.dial(p.number()));a.action(a.getString(R.string.ui_send_sms_76877a),()->a.external(new Intent(Intent.ACTION_SENDTO,Uri.fromParts("smsto",p.number(),null))));a.action(a.getString(R.string.ui_open_whatsapp_chat_b05cb2),()->{String number=norm(p.number());if(!number.startsWith("+")){a.info(a.getString(R.string.ui_whatsapp_needs_a_number_with_an_internatio_b17b5e));return;}Intent i=new Intent(Intent.ACTION_VIEW,Uri.parse("https://wa.me/"+number.substring(1))).setPackage("com.whatsapp");if(!a.launch(i))a.external(new Intent(Intent.ACTION_VIEW,i.getData()).setPackage("com.whatsapp.w4b"));});
        if(p.lookup()!=null&&p.lookup().startsWith("fav_"))a.action(a.getString(R.string.ui_remove_from_favorites_7f61db),()->{a.prefs.edit().remove(p.lookup()).apply();backToList();});else a.action(a.getString(R.string.ui_add_to_favorites_b5037a),()->{for(Person f:favorites())if(norm(f.number()).equals(norm(p.number()))){backToList();return;}addFavorite(p.name(),p.number());backToList();});
        if(p.id()>=0){a.action(a.getString(R.string.ui_edit_contact_06cfca),()->editContact(p));if(canRead())a.load(()->numbersFor(p.id()),rows->{List<Person> numbers=new ArrayList<>();Set<String> used=new HashSet<>();for(Person q:rows)if(q.id()==p.id()&&used.add(norm(q.number())))numbers.add(q);if(numbers.size()>1){a.heading(a.getString(R.string.ui_other_numbers_71e379));for(Person q:numbers)if(!norm(q.number()).equals(norm(p.number())))a.action(q.number(),()->detail(q));}});}a.action(a.getString(R.string.ui_call_history_for_this_contact_6174b1),()->history(p));
    }
    private void duplicates(){a.start("duplicates",a.getString(R.string.ui_possible_duplicates_a0ea23));if(!canRead()){a.info(a.getString(R.string.ui_allow_read_access_from_contacts_46d1cc));a.action(a.getString(R.string.ui_contacts_1afd65),this::show);return;}a.load(this::all,rows->{Map<String,List<Person>> groups=new LinkedHashMap<>();for(Person p:rows){String key=norm(p.number());if(!key.isEmpty())groups.computeIfAbsent(key,k->new ArrayList<>()).add(p);}int count=0;for(List<Person> group:groups.values()){Set<Long> ids=new HashSet<>();for(Person p:group)ids.add(p.id());if(ids.size()<2)continue;count++;a.heading(group.get(0).number());for(Person p:group)a.add(a.body,card(p,()->detail(p)),8);List<Person> distinct=new ArrayList<>();Set<Long> found=new HashSet<>();for(Person p:group)if(p.rawId>=0&&found.add(p.id()))distinct.add(p);if(distinct.size()>1)a.action(a.getString(R.string.ui_link_two_contact_cards_6910d3),()->choosePair(distinct));}if(count==0)a.info(a.getString(R.string.ui_no_number_shared_by_multiple_contacts_6c58bf));else a.info(a.getString(R.string.ui_check_the_contact_cards_before_editing_you_e6d396));});}
    private List<Person> pendingPair;
    void linkPermissionResult(boolean granted){List<Person> rows=pendingPair;pendingPair=null;if(granted&&rows!=null&&"duplicates".equals(a.screen))choosePair(rows);else if(!granted)a.info(a.getString(R.string.ui_permission_denied_no_contacts_were_changed_908218));}
    private void choosePair(List<Person> rows){pendingPair=rows;if(!a.permit(Manifest.permission.WRITE_CONTACTS,218))return;pendingPair=null;String[] labels=rows.stream().map(p->p.name()+" · "+p.number()).toArray(String[]::new);a.dialog().setTitle(a.getString(R.string.ui_first_card_57557e)).setItems(labels,(d,i)->a.dialog().setTitle(a.getString(R.string.ui_second_card_d4b864)).setItems(labels,(dd,j)->{if(i==j){a.info(a.getString(R.string.ui_select_two_different_cards_4d2a7c));return;}Person x=rows.get(i),y=rows.get(j);a.dialog().setTitle(a.getString(R.string.ui_link_contacts_a112be)).setMessage(x.name()+" + "+y.name()+a.getString(R.string.ui_android_will_combine_the_display_without_d_b3bf78)).setNegativeButton(a.getString(R.string.ui_cancel_6c3de5),null).setPositiveButton(a.getString(R.string.ui_link_2671bb),(ddd,w)->a.load(()->link(x,y),ok->{if(ok)duplicates();else a.info(a.getString(R.string.ui_linking_failed_contact_cards_may_have_chan_a7404c));})).show();}).show()).show();}
    private boolean link(Person x,Person y){try{if(x.rawId<0||y.rawId<0||x.rawId==y.rawId||!stillContact(x)||!stillContact(y))return false;ContentValues values=new ContentValues();values.put(ContactsContract.AggregationExceptions.TYPE,ContactsContract.AggregationExceptions.TYPE_KEEP_TOGETHER);values.put(ContactsContract.AggregationExceptions.RAW_CONTACT_ID1,x.rawId);values.put(ContactsContract.AggregationExceptions.RAW_CONTACT_ID2,y.rawId);return a.getContentResolver().update(ContactsContract.AggregationExceptions.CONTENT_URI,values,null,null)>0;}catch(RuntimeException e){return false;}}
    private boolean stillContact(Person p){try(Cursor c=a.getContentResolver().query(ContentUris.withAppendedId(ContactsContract.RawContacts.CONTENT_URI,p.rawId),new String[]{"contact_id","deleted"},null,null,null)){return c!=null&&c.moveToFirst()&&c.getLong(0)==p.id()&&c.getInt(1)==0;}}
    private static final class CallRow{final String label,number;final boolean missed;final int type;CallRow(String l,String n,int t){label=l;number=n;type=t;missed=t==CallLog.Calls.MISSED_TYPE;}}
    private static final class CallPage{final List<CallRow> rows;final boolean more;CallPage(List<CallRow> r,boolean m){rows=r;more=m;}}
    private CallPage recentRows(int offset,Person person,boolean onlyMissed){List<CallRow> rows=new ArrayList<>();Set<String> numbers=new HashSet<>();if(person!=null){numbers.add(norm(person.number()));if(person.id()>=0&&canRead())for(Person p:numbersFor(person.id()))if(p.id()==person.id())numbers.add(norm(p.number()));}int skipped=0;
        try(Cursor c=a.getContentResolver().query(CallLog.Calls.CONTENT_URI,new String[]{CallLog.Calls.NUMBER,CallLog.Calls.CACHED_NAME,CallLog.Calls.TYPE,CallLog.Calls.DATE},onlyMissed?CallLog.Calls.TYPE+"=?":null,onlyMissed?new String[]{String.valueOf(CallLog.Calls.MISSED_TYPE)}:null,CallLog.Calls.DATE+" DESC, "+CallLog.Calls._ID+" DESC")){if(c!=null)while(c.moveToNext()){String number=c.getString(0),name=c.getString(1);if(person!=null&&(number==null||!numbers.contains(norm(number))))continue;if(skipped<offset){skipped++;continue;}int t=c.getInt(2);String type=t==CallLog.Calls.INCOMING_TYPE?a.getString(R.string.ui_incoming_96421c):t==CallLog.Calls.OUTGOING_TYPE?a.getString(R.string.ui_outgoing_04fc33):t==CallLog.Calls.MISSED_TYPE?a.getString(R.string.ui_missed_0b6ad3):a.getString(R.string.ui_other_2cfd1e);String when=java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.MEDIUM,java.text.DateFormat.SHORT,a.locale()).format(new Date(c.getLong(3)));rows.add(new CallRow((name==null?Objects.toString(number,a.getString(R.string.ui_unknown_number_33052e)):name)+"\n"+type+" · "+when,number,t));}}return new CallPage(rows,false);}
    private Person historyPerson;private int callOffset,callFirst,callTop;private boolean onlyMissed;private NativeList callsList;private int callGeneration;private boolean callsReady;
    void refreshRecent(){if(callsList!=null&&callsReady){callFirst=callsList.first();callTop=callsList.top();renderCalls(callsList);}}
    void recent(){openCalls(null,false);}
    void recentMissed(){openCalls(null,true);}
    private void history(Person p){openCalls(p,false);}
    private void openCalls(Person p,boolean filter){if(historyPerson!=p||onlyMissed!=filter){callsList=null;callOffset=callFirst=callTop=0;}historyPerson=p;onlyMissed=filter;showCalls(p,filter);}
    private void showCalls(Person p,boolean filter){historyPerson=p;onlyMissed=filter;a.start(p==null?"recent":"contact_history",p==null?(filter?a.getString(R.string.ui_missed_calls_d578d2):a.getString(R.string.ui_recent_calls_7b4daf)):a.getString(R.string.ui_calls_e305cd)+p.name());
        if(!a.permissions.has(Manifest.permission.READ_CALL_LOG)){callsList=null;a.info(a.getString(R.string.ui_to_view_calls_allow_essentia_to_read_the_c_aa6792));a.primary(a.getString(R.string.ui_allow_access_cc99cb),()->{if(a.permit(Manifest.permission.READ_CALL_LOG,202))showCalls(p,filter);});a.action(a.getString(R.string.ui_open_phone_5f3bbc),()->{if(p==null)a.openSystemCalls();else a.dial(p.number());});return;}
        if(p==null){LinearLayout nav=a.horizontal();a.addNav(nav,a.button(filter?a.getString(R.string.ui_all_f89ce8):a.getString(R.string.ui_missed_b558b2),a.surface,a.ink,()->openCalls(null,!filter)),0);a.addNav(nav,a.button(a.getString(R.string.ui_phone_398dc6),a.surface,a.ink,a::openSystemCalls),6);a.add(a.body,nav,6);}
        if(p==null)a.action(a.getString(R.string.ess_clear_calls),this::confirmClearCalls);
        NativeList list=new NativeList(a,a.body);callsList=list;callsReady=false;renderCalls(list);
    }
    void confirmClearCalls(){a.dialog().setTitle(a.getString(R.string.ess_clear_calls)).setMessage(a.getString(R.string.ess_clear_calls_confirm)).setNegativeButton(a.getString(R.string.ui_cancel_6c3de5),null).setPositiveButton(a.getString(R.string.ess_clear_calls),(d,w)->{if(a.permit(Manifest.permission.WRITE_CALL_LOG,220)){a.load(()->a.getContentResolver().delete(CallLog.Calls.CONTENT_URI,null,null),n->{callFirst=callTop=0;refreshRecent();refreshMissed();});}}).show();}
    void callsPermissionResult(){showCalls(historyPerson,onlyMissed);}
    void backFromHistory(){if(historyPerson!=null)detail(historyPerson);else show();}
    private void renderCalls(NativeList list){boolean keep=callsReady;callsReady=false;int token=++callGeneration;Person p=historyPerson;boolean filter=onlyMissed;if(!keep)list.setRows(Collections.singletonList(new NativeList.Row(a.getString(R.string.ui_loading_calls_fac978),a.muted,()->{})),0,0);a.load(()->recentRows(0,p,filter),page->{if(token!=callGeneration||callsList!=list)return;ArrayList<NativeList.Row> rows=new ArrayList<>();for(CallRow row:page.rows)rows.add(new NativeList.Row(row.label,row.missed?a.danger:a.ink,()->{if(row.number!=null&&NativeLogic.validPhone(row.number))a.dial(row.number);else a.message(a.getString(R.string.ui_number_unavailable_8285b7),a.getString(R.string.ui_you_cannot_call_back_this_number_from_the_6f8c81));},()->a.highContrast()?ColorfulArt.icon(a,R.drawable.ic_recent,row.missed?a.danger:a.accent):a.getDrawable(row.missed?R.drawable.art_call_missed:row.type==CallLog.Calls.INCOMING_TYPE?R.drawable.art_call_incoming:row.type==CallLog.Calls.OUTGOING_TYPE?R.drawable.art_call_outgoing:R.drawable.art_recent).mutate(),36));if(rows.isEmpty())rows.add(new NativeList.Row(filter?a.getString(R.string.ui_no_missed_calls_5bddbf):a.getString(R.string.ui_no_calls_5a9069),a.muted,()->{}));list.setRows(rows,callFirst,callTop);callsReady=true;});}


}
