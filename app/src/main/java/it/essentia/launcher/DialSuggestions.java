// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;
import android.Manifest;
import android.database.Cursor;
import android.graphics.drawable.Drawable;
import android.provider.CallLog;
import android.telephony.PhoneNumberUtils;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;
/** Local contact snapshot, contextual results after the dialing controls, explicit completion only. */
final class DialSuggestions {
    private final MainActivity a;private final EditText number;private LinearLayout panel;private List<Entry> entries=Collections.emptyList();private Runnable onUpdate;
    private static final class Entry {final PeopleModule.Person person;final Set<String> variants;final boolean favorite;final int frequency;Entry(PeopleModule.Person p,Set<String> v,boolean f,int c){person=p;variants=v;favorite=f;frequency=c;}}
    DialSuggestions(MainActivity a,EditText number){this.a=a;this.number=number;if(!a.prefs.getBoolean("dial_suggestions",true))return;
        panel=a.vertical();a.add(a.body,panel,8);render();
        number.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int af){}public void onTextChanged(CharSequence s,int st,int before,int count){}public void afterTextChanged(Editable e){render();}});
        reload();
    }
    void setOnUpdate(Runnable task){onUpdate=task;}
    boolean visible(){return panel!=null&&panel.getVisibility()==View.VISIBLE;}
    PeopleModule.Person exactMatch(){
        if(!a.people.canRead())return null;
        String q=number.getText().toString();
        if(DialMatchLogic.key(q).replace("+","").length()<2)return null;
        Entry best=null;
        for(Entry e:entries)if(DialMatchLogic.score(q,e.variants)==2&&(best==null||(e.favorite&&!best.favorite)||(e.favorite==best.favorite&&e.frequency>best.frequency)))best=e;
        return best==null?null:best.person;
    }
    void invalidate(){boolean changed=!entries.isEmpty();entries=Collections.emptyList();if(panel!=null&&a.isResumed()&&(changed||!a.people.canRead()))render();}
    void reload(){
        if(panel==null)return;
        if(!a.people.canRead()){entries=Collections.emptyList();render();return;}
        render(); // Restore visibility and clear invalidated rows immediately on resume.
        String region=a.people.phoneRegion();
        a.loadQuiet("dial_contacts",()->read(region),data->{if(a.people.canRead()){entries=data;render();}});
    }
    private Set<String> variants(String value,String region){Set<String> out=new LinkedHashSet<>();String raw=DialMatchLogic.key(value);if(raw.isEmpty())return out;out.add(raw);try{String e=PhoneIdentity.international(raw,region,PhoneNumberUtils::formatNumberToE164);if(e!=null)out.add(e);if(raw.startsWith("+")){for(int n=2;n<=4&&n<raw.length();n++){String tail=raw.substring(n);for(String candidate:new String[]{tail,"0"+tail}){String round=PhoneIdentity.international(candidate,region,PhoneNumberUtils::formatNumberToE164);if(raw.equals(round))out.add(candidate);}}}}catch(RuntimeException ignored){}return out;}
    private List<Entry> read(String region){
        Map<String,Set<String>> memo=new LinkedHashMap<String,Set<String>>(64,.75f,true){
            @Override protected boolean removeEldestEntry(Map.Entry<String,Set<String>> e){return size()>256;}
        };
        java.util.function.Function<String,Set<String>> keys=value->memo.computeIfAbsent(DialMatchLogic.key(value),raw->variants(value,region));
        List<PeopleModule.Person> people=a.people.all();Set<String> favorites=new HashSet<>();for(PeopleModule.Person f:a.people.favorites())favorites.addAll(keys.apply(f.number()));Map<String,Integer> frequencies=new HashMap<>();
        if(a.permissions.has(Manifest.permission.READ_CALL_LOG))try(Cursor c=a.getContentResolver().query(CallLog.Calls.CONTENT_URI,new String[]{CallLog.Calls.NUMBER},CallLog.Calls.TYPE+"=?",new String[]{Integer.toString(CallLog.Calls.OUTGOING_TYPE)},CallLog.Calls.DATE+" DESC",a.readSignal())){if(c!=null)while(c.moveToNext()){a.checkRead();for(String v:keys.apply(c.getString(0)))frequencies.merge(v,1,Integer::sum);}}catch(RuntimeException ignored){}
        List<Entry> out=new ArrayList<>();Set<String> seen=new HashSet<>();for(PeopleModule.Person p:people){a.checkRead();Set<String> v=keys.apply(p.number());if(v.isEmpty()||!seen.add(p.id()+":"+canonical(v)))continue;boolean favorite=false;int count=0;for(String k:v){favorite|=favorites.contains(k);count=Math.max(count,frequencies.getOrDefault(k,0));}out.add(new Entry(p,v,favorite,count));}return out;
    }
    private String canonical(Set<String> values){for(String v:values)if(v.startsWith("+"))return v;return values.iterator().next();}
    private List<Entry> matches(){String q=number.getText().toString();List<Entry> out=new ArrayList<>();if(!a.people.canRead()||DialMatchLogic.key(q).replace("+","").length()<3)return out;for(Entry e:entries)if(DialMatchLogic.score(q,e.variants)>0)out.add(e);java.text.Collator collator=java.text.Collator.getInstance(a.locale());out.sort(Comparator.<Entry>comparingInt(e->DialMatchLogic.score(q,e.variants)).reversed().thenComparing(e->!e.favorite).thenComparing(Comparator.comparingInt((Entry e)->e.frequency).reversed()).thenComparing(e->e.person.name(),collator).thenComparing(e->e.person.number()));return out;}
    private void render(){
        renderRows();
        if(onUpdate!=null)onUpdate.run();
    }
    private void renderRows(){
        if(panel==null)return;
        panel.removeAllViews();
        if(!a.people.canRead()){panel.setVisibility(View.GONE);return;}
        List<Entry> results=matches();
        panel.setVisibility(results.isEmpty()?View.GONE:View.VISIBLE);
        for(int i=0;i<Math.min(2,results.size());i++){
            LinearLayout row=a.horizontal();
            Entry e=results.get(i);
            Button contact=contact(e,()->{if(!a.people.canRead())return;number.setText(e.person.number());number.setSelection(number.length());});
            row.addView(contact,new LinearLayout.LayoutParams(0,-2,1));
            if(i==1&&results.size()>2){
                int remaining=results.size()-2;
                Button more=a.button("+"+java.text.NumberFormat.getIntegerInstance(a.locale()).format(remaining),a.surface,a.ink,()->showAll(results));
                more.setContentDescription(a.getResources().getQuantityString(R.plurals.dial_more,remaining,remaining));
                more.setTextSize(Typography.LABEL*a.scale);
                more.setPadding(a.dp(8),a.dp(8),a.dp(8),a.dp(8));
                more.setMinHeight(a.dp(64));more.setMinimumHeight(a.dp(64));
                more.setMinWidth(a.dp(56));more.setMinimumWidth(a.dp(56));
                LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(-2,-2);
                mp.setMarginStart(a.dp(8));row.addView(more,mp);
            }
            a.add(panel,row,i==0&&results.size()>1?8:0);
        }
    }
    private Button contact(Entry e,Runnable action){String label=e.person.name()+"\n"+e.person.number()+(e.person.phoneLabel().isEmpty()?"":" · "+e.person.phoneLabel());Button b=a.button(label,a.surface,a.ink,action);b.setTextSize(Typography.SECONDARY*a.scale);b.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);if(DialMatchLogic.score(number.getText().toString(),e.variants)==2)b.setTextColor(a.accent);b.setPadding(a.dp(12),a.dp(8),a.dp(12),a.dp(8));b.setSingleLine(false);b.setMaxLines(Integer.MAX_VALUE);b.setEllipsize(null);b.setContentDescription(label);Drawable d=a.people.contactPlaceholder();d.setBounds(0,0,a.dp(28),a.dp(28));b.setCompoundDrawablesRelative(d,null,null,null);b.setCompoundDrawablePadding(a.dp(6));if(e.person.photo()!=null&&!e.person.photo().isEmpty())a.loadQuiet(()->a.people.contactPhoto(e.person.photo()),bmp->{if(bmp!=null&&b.isAttachedToWindow()&&a.people.canRead()){Drawable photo=a.people.contactAvatar(bmp);photo.setBounds(0,0,a.dp(28),a.dp(28));b.setCompoundDrawablesRelative(photo,null,null,null);}});return b;}
    private void showAll(List<Entry> results){if(!a.people.canRead())return;a.dialMatchReturn=number.getText().toString();a.start("dial_matches",a.getString(R.string.dial_suggestions));NativeList list=new NativeList(a,a.body);List<NativeList.Row> rows=new ArrayList<>();for(Entry e:results){PeopleModule.Person p=e.person;String label=p.name()+"\n"+p.number()+(p.phoneLabel().isEmpty()?"":" · "+p.phoneLabel());rows.add(new NativeList.Row(label,a.ink,()->{if(a.people.canRead())a.returnDial(p.number());},()->a.people.contactAvatar(p),48));}list.setRows(rows,0,0);}
}
