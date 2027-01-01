// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;
import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.util.Size;
import android.view.*;
import android.widget.*;
import java.util.*;

/** Local media browser. Trash ownership is recorded only for confirmed Essentia operations. */
final class GalleryModule {
    private final MainActivity a;
    private final java.util.concurrent.ThreadPoolExecutor thumbnails=new java.util.concurrent.ThreadPoolExecutor(2,2,30,java.util.concurrent.TimeUnit.SECONDS,new java.util.concurrent.LinkedBlockingQueue<>());
    private final android.util.LruCache<String,Bitmap> thumbCache;
    private ListView grid; private Button shareSelection,deleteSelection;private TextView selectionCount;private LinearLayout selectionBar,toolBar;
    private int firstRow,firstTop,trashFirst,trashTop;private volatile long cacheGeneration;private long mediaGeneration=-1;private String mediaVersion="";private final Set<MediaCell> pendingCells=new HashSet<>();
    private static final int RESTORE=219, DELETE=211, LEGACY_DELETE=212, MOVE=217, LEGACY_PURGE=223;
    
    private Uri pendingDelete;
    private boolean liveRequest, requestPaused, recovering, recoveryWarning;
    private boolean videoFilter=false, fromAlbum=false, showingTrash=false, requesting=false;
    private int sortMode; private boolean selecting; private final Set<Uri> selected=new LinkedHashSet<>(); private String albumFilter=null;
    private List<Item> currentItems=Collections.emptyList();
    GalleryModule(MainActivity a){this.a=a;int bytes=MediaRows.cacheBytes(Runtime.getRuntime().maxMemory());thumbnails.allowCoreThreadTimeOut(true);thumbCache=new android.util.LruCache<String,Bitmap>(bytes){@Override protected int sizeOf(String key,Bitmap b){return b.getByteCount();}};}
    static final class Item {private final Uri uri;private final String name,album;private final boolean video;private final long date,duration;Item(Uri u,String n,String a,boolean v,long d){this(u,n,a,v,d,0);}Item(Uri u,String n,String a,boolean v,long d,long duration){uri=u;name=n;album=a;video=v;date=d;this.duration=duration;}Uri uri(){return uri;}String name(){return name;}String album(){return album;}boolean video(){return video;}long date(){return date;}long duration(){return duration;}}
    private boolean has(String p){return a.checkSelfPermission(p)==PackageManager.PERMISSION_GRANTED;}
    boolean allowed(){return Build.VERSION.SDK_INT>=33?(has(Manifest.permission.READ_MEDIA_IMAGES)||has(Manifest.permission.READ_MEDIA_VIDEO)||(Build.VERSION.SDK_INT>=34&&has(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED))):has(Manifest.permission.READ_EXTERNAL_STORAGE);}
    private boolean trashEnabled(){return Build.VERSION.SDK_INT>=30&&a.prefs.getBoolean("gallery_trash",true);}
    private Set<String> tracked(){return new HashSet<>(a.prefs.getStringSet("gallery_trash_uris",Collections.emptySet()));}
    private Set<String> pending(){return new HashSet<>(a.prefs.getStringSet("gallery_pending_uris",Collections.emptySet()));}
    // A single commit keeps the owned journal and pending state consistent.
    private boolean finishOperation(Set<String> owned){
        SharedPreferences.Editor e=a.prefs.edit().remove("gallery_pending_uris").remove("gallery_pending_code");
        if(owned!=null)e.putStringSet("gallery_trash_uris",new HashSet<>(owned));
        return e.commit();
    }
    void pauseRequest(){if(liveRequest)requestPaused=true;}
    /** A lost Activity result is resolved by reading MediaStore, never by deleting files. */
    void recoverPending(){
        if(Build.VERSION.SDK_INT<30||!a.isResumed()||!a.hasWindowFocus()||recovering)return;
        if(liveRequest){if(!requestPaused)return;liveRequest=false;requestPaused=false;}
        int code=a.prefs.getInt("gallery_pending_code",0);
        if(code==0){recoveryWarning=false;return;}
        if(!allowed())return;
        Set<String> ids=pending(), owned=tracked();
        recovering=true;
        a.load(()->{
            Set<String> reconciled=null;
            try{reconciled=reconcilePending(code,ids,owned);}catch(RuntimeException ignored){}
            final Set<String> result=reconciled;
            a.runOnUiThread(()->{
                recovering=false;
                if(a.isDestroyed()||a.isFinishing()||a.prefs.getInt("gallery_pending_code",0)!=code||!pending().equals(ids)||!tracked().equals(owned))return;
                if(result!=null&&finishOperation(result)){
                    recoveryWarning=false;
                    if(!a.isResumed())return;
                    if("photo".equals(a.screen)){rememberGrid();reload();}
                    else if("trash".equals(a.screen)){if(trashEnabled()||!tracked().isEmpty())trash();else reload();}
                    else if("gallery_settings".equals(a.screen))settings();
                }else if(!recoveryWarning&&a.isResumed()&&("photo".equals(a.screen)||"trash".equals(a.screen)||"gallery_settings".equals(a.screen))){
                    recoveryWarning=true;journalError();
                }
            });
            return null;
        },unused->{});
    }
    @android.annotation.TargetApi(30)
    private Set<String> reconcilePending(int code,Set<String> ids,Set<String> owned){
        if(Build.VERSION.SDK_INT<30||ids.isEmpty()||(code!=MOVE&&code!=RESTORE&&code!=LEGACY_PURGE))return null;
        Set<String> result=new HashSet<>(owned);
        for(String id:ids){
            Uri uri=Uri.parse(TrashIdentity.uri(id));
            if(!mediaUri(uri))return null;
            android.os.Bundle args=new android.os.Bundle();
            args.putInt(MediaStore.QUERY_ARG_MATCH_TRASHED,MediaStore.MATCH_INCLUDE);
            try(Cursor c=a.getContentResolver().query(uri,new String[]{"date_added","generation_added","is_trashed"},args,null)){
                // A missing row can mean limited access or an unmounted volume, not deletion.
                if(c==null)return null;
                if(!c.moveToFirst()){
                    // Full read access on a mounted, explicit volume: absence can be reconciled
                    // without touching any file. Keep existing owned identities conservatively.
                    List<String> segments=uri.getPathSegments();
                    if(segments.size()<4||!MediaStore.getExternalVolumeNames(a).contains(segments.get(0)))return null;
                    boolean full=Build.VERSION.SDK_INT>=33?has("video".equals(segments.get(1))?Manifest.permission.READ_MEDIA_VIDEO:Manifest.permission.READ_MEDIA_IMAGES):has(Manifest.permission.READ_EXTERNAL_STORAGE);
                    if(!full)return null;
                    continue;
                }
                long added=c.getLong(0), generation=c.getLong(1);
                boolean trashed=c.getInt(2)==1;
                TrashIdentity.reconcileObserved(result,id,uri.toString(),added,generation,trashed,code==MOVE);
            }
        }
        return result;
    }
    private void journalError(){a.message(a.getString(R.string.ui_operation_failed_try_again_ca1d91),a.getString(R.string.ui_operation_not_allowed_on_these_items_b94abd));}
    private void ask(){if(requesting)return;requesting=true;String[] ps=Build.VERSION.SDK_INT>=34?new String[]{Manifest.permission.READ_MEDIA_IMAGES,Manifest.permission.READ_MEDIA_VIDEO,Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED}:Build.VERSION.SDK_INT>=33?new String[]{Manifest.permission.READ_MEDIA_IMAGES,Manifest.permission.READ_MEDIA_VIDEO}:new String[]{Manifest.permission.READ_EXTERNAL_STORAGE};try{a.requestPermissions(ps,203);}catch(RuntimeException ex){requesting=false;a.unavailable();}}
    void permissionResult(String[] permissions){requesting=false;if(!"photo".equals(a.screen))return;if(allowed())reload();else a.permissions.denied(203,permissions);}
    void open(){recoverPending();boolean entering=!"photo".equals(a.screen);if(entering){resetAlbum();videoFilter=false;albumFilter=null;firstRow=firstTop=0;}if(!allowed()){a.start("photo",a.getString(R.string.ui_photos_and_videos_501fcb));if(entering)ask();return;}reload();}
    void resetAlbum(){selecting=false;selected.clear();fromAlbum=false;showingTrash=false;currentItems=Collections.emptyList();firstRow=firstTop=0;grid=null;thumbnails.getQueue().clear();}
    void invalidateCache(){thumbnails.getQueue().clear();markChanged();resetAlbum();}
    void close(){
        // Revoke outstanding bindings and provider requests before shutting
        // down workers. Invalidate the generation so late results cannot
        // repopulate the cache after eviction.
        suspendThumbnails();
        thumbnails.shutdownNow();
        markChanged();
    }
    synchronized void markChanged(){cacheGeneration++;thumbCache.evictAll();}
    private synchronized boolean cacheThumbnail(String key,Bitmap bitmap,long generation){if(generation!=cacheGeneration)return false;thumbCache.put(key,bitmap);return true;}
    void trimCache(){markChanged();}
    void suspendThumbnails(){for(MediaCell cell:new ArrayList<>(pendingCells))cell.cancelLoad();pendingCells.clear();thumbnails.getQueue().clear();thumbnails.purge();}
    private static boolean mediaScreen(String screen){return "photo".equals(screen)||"album".equals(screen)||"trash".equals(screen)||"photo_view".equals(screen)||"video".equals(screen);}
    void screenChange(String from,String to){
        if(!mediaScreen(from))return;
        // Detached grid views can otherwise retain their full-size thumbnails. Keep only
        // the item list and position while the user browses an individual photo/video.
        if("photo".equals(from)||"trash".equals(from)){grid=null;toolBar=null;selectionBar=null;selectionCount=null;shareSelection=null;deleteSelection=null;}
        if(!mediaScreen(to)){resetAlbum();available=Collections.emptyList();}
    }
    void resumeGrid(){if(!allowed()||requesting||a.prefs.getInt("gallery_pending_code",0)!=0)return;rememberGrid();reload();}
    private void checkMediaGeneration(){try{if(Build.VERSION.SDK_INT>=30){StringBuilder versions=new StringBuilder();long generation=0;List<String> volumes=new ArrayList<>(MediaStore.getExternalVolumeNames(a));Collections.sort(volumes);for(String volume:volumes){versions.append(volume).append(':').append(MediaStore.getVersion(a,volume)).append(';');generation=31*generation+MediaStore.getGeneration(a,volume);}String v=versions.toString();if(mediaGeneration!=generation||!v.equals(mediaVersion)){mediaGeneration=generation;mediaVersion=v;markChanged();}}else markChanged();}catch(RuntimeException e){markChanged();}}
    void refreshIfIdle(){markChanged();if(allowed()&&!requesting&&a.prefs.getInt("gallery_pending_code",0)==0&&"photo".equals(a.screen)){rememberGrid();reload();}}
    private void rememberGrid(){if(grid!=null&&grid.isAttachedToWindow()){int first=grid.getFirstVisiblePosition();View child=grid.getChildAt(0);int top=child==null?0:child.getTop();if(showingTrash){trashFirst=first;trashTop=top;}else{firstRow=first;firstTop=top;}}}
    void saveGrid(android.os.Bundle b){if("photo".equals(a.screen)){rememberGrid();b.putInt("galleryFirst",firstRow);b.putInt("galleryTop",firstTop);b.putBoolean("galleryVideo",videoFilter);b.putString("galleryAlbum",albumFilter);b.putInt("gallerySort",sortMode);}}
    void restoreGrid(android.os.Bundle b){firstRow=b.getInt("galleryFirst");firstTop=b.getInt("galleryTop");videoFilter=b.getBoolean("galleryVideo");albumFilter=b.getString("galleryAlbum");sortMode=Math.max(0,Math.min(2,b.getInt("gallerySort")));reload();}
    private void resetPosition(){firstRow=firstTop=0;}
    private Button control(LinearLayout row,int label,int icon,boolean active,Runnable task){Button b=a.button(a.getString(label),active?a.accent:a.surface,active?a.onAccent:a.ink,task);a.compactControl(b,icon,a.getString(label),false);row.addView(b,a.navParams(row.getChildCount()==0?0:4));return b;}
    private void switchType(boolean video){if(videoFilter==video)return;videoFilter=video;albumFilter=null;resetPosition();selected.clear();reload();}
    private void reload(){if(!allowed())return;showingTrash=false;grid=null;a.start("photo",a.getString(R.string.ui_photos_and_videos_501fcb));
        toolBar=a.vertical();
        boolean compact=a.getResources().getConfiguration().screenHeightDp<480&&a.getResources().getConfiguration().screenWidthDp>=288;
        LinearLayout filters=a.horizontal();
        Button photos=control(filters,R.string.ui_photos_0f5e4f,R.drawable.ic_image,!videoFilter,()->switchType(false));
        Button videos=control(filters,R.string.ui_videos_bc17c1,R.drawable.ic_video,videoFilter,()->switchType(true));
        a.compactControl(photos,R.drawable.ic_image,a.getString(R.string.ui_photos_0f5e4f),false);
        a.compactControl(videos,R.drawable.ic_video,a.getString(R.string.ui_videos_bc17c1),false);
        photos.setSelected(!videoFilter);videos.setSelected(videoFilter);a.add(toolBar,filters,8);
        LinearLayout tools=compact?filters:a.horizontal();Button albums=control(tools,R.string.gallery_albums,R.drawable.ic_folder,false,this::chooseAlbum);albums.setEnabled(false);
        if(Build.VERSION.SDK_INT>=30&&(trashEnabled()||!tracked().isEmpty()))control(tools,R.string.ui_trash_c5f731,R.drawable.ic_trash,false,this::trash);
        Button select=control(tools,R.string.ui_select_multiple_items_4e141c,R.drawable.ic_select,false,()->setSelecting(!selecting));select.setEnabled(false);
        control(tools,R.string.ui_sort_items_b26da8,R.drawable.ic_sort,false,this::chooseSort);
        if(!compact)a.add(toolBar,tools,8);
        String album=albumFilter==null?a.getString(R.string.ui_all_items_8d6302):albumFilter;
        TextView albumLabel=a.text((compact?a.getString(videoFilter?R.string.ui_videos_bc17c1:R.string.ui_photos_0f5e4f)+" · ":"")+album,Typography.SECONDARY,a.ink,true);a.add(toolBar,albumLabel,4);a.add(a.body,toolBar,3);
        selectionBar=a.horizontal();control(selectionBar,R.string.ui_cancel_6c3de5,R.drawable.ic_close,false,()->setSelecting(false));selectionCount=a.text("0",20,a.ink,true);selectionCount.setGravity(Gravity.CENTER);selectionCount.setMinHeight(a.dp(52));selectionBar.addView(selectionCount,new LinearLayout.LayoutParams(0,-2,1));shareSelection=control(selectionBar,R.string.ui_share_525fa6,R.drawable.ic_share,false,this::shareSelected);deleteSelection=Build.VERSION.SDK_INT>=30?control(selectionBar,R.string.ui_delete_6b177b,R.drawable.ic_delete,false,this::deleteSelected):null;a.add(a.body,selectionBar,3);updateSelectionBar();
        boolean video=videoFilter;int sort=sortMode;String filter=albumFilter;LinearLayout loading=a.loading(a.getString(R.string.ui_loading_album_7d0e29));a.loadRead(()->{checkMediaGeneration();List<Item> all=new ArrayList<>();read(all,video);all.sort(sort==2?Comparator.comparing(i->Objects.toString(i.name(),""),String.CASE_INSENSITIVE_ORDER):sort==1?Comparator.comparingLong(Item::date):Comparator.comparingLong(Item::date).reversed());return all;},items->{a.body.removeView(loading);available=items;albums.setEnabled(true);List<Item> visible=new ArrayList<>();for(Item i:items)if(filter==null||filter.equals(i.album()))visible.add(i);currentItems=visible;selected.retainAll(visible.stream().map(Item::uri).collect(java.util.stream.Collectors.toSet()));fromAlbum=true;renderGrid(visible,0,false);select.setEnabled(grid!=null&&!visible.isEmpty());updateSelectionBar();});}
    private void updateSelectionBar(){if(selectionBar==null)return;selectionBar.setVisibility(selecting?View.VISIBLE:View.GONE);toolBar.setVisibility(selecting?View.GONE:View.VISIBLE);String count=java.text.NumberFormat.getIntegerInstance(a.locale()).format(selected.size());selectionCount.setText(count);selectionCount.setContentDescription(a.getString(R.string.ui_finish_selection_67b8a2)+count+")");shareSelection.setEnabled(!selected.isEmpty());if(deleteSelection!=null)deleteSelection.setEnabled(!selected.isEmpty());}
    boolean exitSelection(){if(!selecting)return false;setSelecting(false);return true;}
    private void setSelecting(boolean value){selecting=value;selected.clear();updateSelectionBar();if(grid!=null)for(int i=0;i<grid.getChildCount();i++){View row=grid.getChildAt(i);if(row instanceof LinearLayout)for(int j=0;j<((LinearLayout)row).getChildCount();j++){View cell=((LinearLayout)row).getChildAt(j);if(cell instanceof MediaCell)((MediaCell)cell).updateCheck();}}}
    private List<Item> available=Collections.emptyList();
    private void chooseAlbum(){TreeSet<String> names=new TreeSet<>(String.CASE_INSENSITIVE_ORDER);for(Item i:available)names.add(i.album());List<String> choices=new ArrayList<>(names);choices.add(0,a.getString(R.string.ui_all_items_8d6302));a.dialog().setTitle(a.getString(R.string.gallery_albums)).setItems(choices.toArray(new String[0]),(d,w)->{albumFilter=w==0?null:choices.get(w);resetPosition();selected.clear();reload();}).show();}
    private void chooseSort(){a.dialog().setTitle(a.getString(R.string.ui_sort_items_b26da8)).setItems(new String[]{a.getString(R.string.ui_newest_first_a56cf1),a.getString(R.string.ui_oldest_first_9f703b),a.getString(R.string.ui_name_13030d)},(d,index)->{sortMode=index;resetPosition();reload();}).show();}
    private void shareSelected(){ArrayList<Uri> list=new ArrayList<>(selected);if(list.isEmpty())return;ClipData clips=ClipData.newRawUri(a.getString(R.string.ui_photos_and_videos_501fcb),list.get(0));for(int i=1;i<list.size();i++)clips.addItem(new ClipData.Item(list.get(i)));Intent intent=new Intent(Intent.ACTION_SEND_MULTIPLE).setType(videoFilter?"video/*":"image/*").putParcelableArrayListExtra(Intent.EXTRA_STREAM,list);intent.setClipData(clips);intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);a.external(Intent.createChooser(intent,a.getString(R.string.ui_share_525fa6)));}
    private void deleteSelected(){if(selected.isEmpty()||Build.VERSION.SDK_INT<30)return;ArrayList<Uri> ids=new ArrayList<>(selected);if(ids.size()>500){a.message(a.getString(R.string.ui_operation_failed_try_again_ca1d91),a.getString(R.string.ui_operation_not_allowed_on_these_items_b94abd));return;}boolean bin=trashEnabled();a.dialog().setTitle(a.getString(bin?R.string.ui_move_to_trash_c2aa83:R.string.ui_delete_permanently_e2b13e)).setMessage(ids.size()+a.getString(bin?R.string.ui_items_will_be_moved_to_the_trash_and_can_b_d5e4a2:R.string.ui_items_will_be_permanently_deleted_you_cann_ad30e8)).setNegativeButton(a.getString(R.string.ui_keep_08be33),null).setPositiveButton(a.getString(R.string.ui_delete_6b177b),(d,w)->{if(bin)operation(MOVE,ids);else try{PendingIntent pi=MediaStore.createDeleteRequest(a.getContentResolver(),ids);a.startIntentSenderForResult(pi.getIntentSender(),DELETE,null,0,0,0);}catch(Exception ex){a.unavailable();}}).show();}
    private void renderGrid(List<Item> items,int ignored,boolean bin){
        thumbnails.getQueue().clear();if(items.isEmpty()){TextView empty=a.text(a.getString(R.string.ui_no_items_0afbcf),Typography.LABEL,a.muted,false);empty.setGravity(Gravity.CENTER);android.graphics.drawable.Drawable symbol=ColorfulArt.command(a,bin?R.drawable.ic_trash:videoFilter?R.drawable.ic_video:R.drawable.ic_image,a.muted);symbol.setBounds(0,0,a.dp(72),a.dp(72));empty.setCompoundDrawables(null,symbol,null,null);empty.setCompoundDrawablePadding(a.dp(12));a.body.addView(empty,new LinearLayout.LayoutParams(-1,0,1));return;}
        int widthDp=a.getResources().getConfiguration().screenWidthDp;int availableDp=NativeLogic.contentWidth(widthDp,false);if(availableDp==0)availableDp=widthDp;
        int availablePx=a.body.getWidth()>0?a.body.getWidth()-a.body.getPaddingStart()-a.body.getPaddingEnd():a.dp(availableDp-16);
        int innerDp=Math.max(48,Math.round(availablePx/a.getResources().getDisplayMetrics().density));
        final int cols=NativeLogic.adaptiveColumns(innerDp>=344?3:2,innerDp,96);
        final int size=Math.max(a.dp(48),(availablePx-a.dp(8*(cols-1)))/cols);
        java.text.DateFormat dates=java.text.DateFormat.getDateInstance(java.text.DateFormat.MEDIUM,a.locale());
        final List<MediaRows.Row<Item>> rows=MediaRows.group(items,cols,bin||sortMode!=2,i->dates.format(new Date(i.date()*1000)));
        ListView list=new ListView(a);grid=list;list.setDivider(null);list.setDividerHeight(0);list.setSelector(android.R.color.transparent);list.setCacheColorHint(android.graphics.Color.TRANSPARENT);list.setClipToPadding(false);list.setPadding(0,0,0,a.dp(4));list.setMotionEventSplittingEnabled(false);list.setItemsCanFocus(true);
        list.setRecyclerListener(view->{if(view instanceof LinearLayout){LinearLayout row=(LinearLayout)view;for(int j=0;j<row.getChildCount();j++)if(row.getChildAt(j) instanceof MediaCell)((MediaCell)row.getChildAt(j)).unbind();}});
        list.setAdapter(new BaseAdapter(){public int getCount(){return rows.size();}public Object getItem(int i){return rows.get(i);}public long getItemId(int i){return i;}public int getViewTypeCount(){return 2;}public int getItemViewType(int i){return rows.get(i).header!=null?0:1;}public boolean areAllItemsEnabled(){return false;}public boolean isEnabled(int i){return false;}
            public View getView(int i,View old,ViewGroup parent){MediaRows.Row<Item> r=rows.get(i);if(r.header!=null){TextView date=old instanceof TextView?(TextView)old:a.text("",15,a.ink,true);date.setText(r.header);date.setPadding(a.dp(4),a.dp(6),0,a.dp(4));date.setLayoutParams(new AbsListView.LayoutParams(-1,-2));return date;}
                LinearLayout row;if(old instanceof LinearLayout)row=(LinearLayout)old;else{row=a.horizontal();row.setPadding(0,0,0,a.dp(8));row.setLayoutParams(new AbsListView.LayoutParams(-1,-2));for(int j=0;j<cols;j++){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,size,1);lp.setMarginStart(j==0?0:a.dp(8));row.addView(new MediaCell(bin),lp);}}
                for(int j=0;j<cols;j++){MediaCell cell=(MediaCell)row.getChildAt(j);cell.bind(j<r.items.size()?r.items.get(j):null,size);}return row;}});
        a.body.addView(list,new LinearLayout.LayoutParams(-1,0,1));list.setSelectionFromTop(Math.min(bin?trashFirst:firstRow,rows.size()-1),bin?trashTop:firstTop);
    }
    private final class MediaCell extends FrameLayout {
        final ImageButton image;final TextView check,duration;final ImageView play;final boolean bin;Item item;java.util.concurrent.Future<?> task;Object token;android.os.CancellationSignal cancellation;
        MediaCell(boolean bin){super(a);this.bin=bin;image=new ImageButton(a);image.setSoundEffectsEnabled(a.prefs.getBoolean("sound",false));image.setScaleType(ImageView.ScaleType.CENTER_CROP);image.setBackground(a.design.shape(a.surface,a.line,6));image.setClipToOutline(true);image.setPadding(0,0,0,0);image.setOnClickListener(v->{Item current=item;if(current==null)return;if(a.prefs.getBoolean("haptic",true))HoldPress.feedback(v,HapticFeedbackConstants.VIRTUAL_KEY);if(bin)restore(current.uri());else if(selecting){if(!selected.add(current.uri()))selected.remove(current.uri());updateCheck();updateSelectionBar();}else{rememberGrid();a.showMedia(current.uri());}});a.installHold(image);addView(image,new FrameLayout.LayoutParams(-1,-1));
            play=new ImageView(a);play.setImageDrawable(ColorfulArt.icon(a,R.drawable.ic_play,android.graphics.Color.WHITE));play.setBackground(a.design.shape(0xcc000000,0,20));play.setPadding(a.dp(6),a.dp(6),a.dp(6),a.dp(6));play.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);addView(play,new FrameLayout.LayoutParams(a.dp(32),a.dp(32),Gravity.CENTER));
            duration=a.text("",12,android.graphics.Color.WHITE,true);duration.setPadding(a.dp(4),a.dp(2),a.dp(4),a.dp(2));duration.setBackground(a.design.shape(0xcc000000,0,4));duration.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);addView(duration,new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.END));check=a.text("",22,android.graphics.Color.WHITE,true);check.setGravity(Gravity.CENTER);check.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);addView(check,new FrameLayout.LayoutParams(a.dp(30),a.dp(30),Gravity.TOP|Gravity.END));}
        void cancelLoad(){token=null;if(cancellation!=null){cancellation.cancel();cancellation=null;}if(task!=null){task.cancel(true);task=null;}pendingCells.remove(this);}
        void unbind(){HoldPress.cancel(image);cancelLoad();item=null;image.setImageDrawable(null);}
        void bind(Item value,int size){if(item==value&&token!=null){updateCheck();return;}unbind();item=value;setVisibility(value==null?View.INVISIBLE:View.VISIBLE);if(value==null)return;image.setContentDescription((value.video()?a.getString(R.string.ui_videos_bc17c1):a.getString(R.string.ui_photos_0f5e4f))+" · "+Objects.toString(value.name(),""));image.setImageDrawable(ColorfulArt.icon(a,value.video()?R.drawable.ic_play:R.drawable.ic_photo,a.accent));play.setVisibility(value.video()?View.VISIBLE:View.GONE);long sec=value.duration()/1000;duration.setVisibility(value.video()&&sec>0?View.VISIBLE:View.GONE);duration.setText(sec>=3600?String.format(a.locale(),"%d:%02d:%02d",sec/3600,(sec/60)%60,sec%60):String.format(a.locale(),"%d:%02d",sec/60,sec%60));updateCheck();final Object binding=new Object();token=binding;final long gen=cacheGeneration;String key=value.uri()+"@"+MediaRows.thumbnailPixels(size)+"@"+gen;Bitmap cached=thumbCache.get(key);if(cached!=null){image.setImageBitmap(cached);return;}thumbnails.purge();if(thumbnails.isShutdown())return;final android.os.CancellationSignal signal=new android.os.CancellationSignal();cancellation=signal;pendingCells.add(this);task=thumbnails.submit(()->{try{Bitmap bmp=thumbnail(value,size,signal);if(bmp!=null&&!signal.isCanceled()&&!Thread.currentThread().isInterrupted()&&cacheThumbnail(key,bmp,gen)){a.runOnUiThread(()->{if(token==binding&&gen==cacheGeneration&&allowed())image.setImageBitmap(bmp);});}}catch(Exception ignored){}finally{a.runOnUiThread(()->{if(token==binding){pendingCells.remove(this);task=null;cancellation=null;}});}});}
        void updateCheck(){boolean on=item!=null&&selected.contains(item.uri());check.setVisibility(selecting&&!bin?View.VISIBLE:View.GONE);check.setText(on?"✓":"○");check.setBackground(a.design.shape(on?0xff18773C:0xaa000000,0,16));image.setSelected(on);}
        @Override protected void onDetachedFromWindow(){super.onDetachedFromWindow();HoldPress.cancel(image);if(task!=null)cancelLoad();}
    }
    void backToGallery(){reload();}
    void back(){if(fromAlbum){reload();}else open();}
    void move(Uri uri,int direction){if(!fromAlbum)return;for(int i=0;i<currentItems.size();i++)if(currentItems.get(i).uri().equals(uri)){int next=i+direction;if(next>=0&&next<currentItems.size())a.showMedia(currentItems.get(next).uri());return;}}
    void navigation(Uri uri){if(!fromAlbum)return;for(int i=0;i<currentItems.size();i++)if(currentItems.get(i).uri().equals(uri)){a.mediaNavigation(i>0?()->move(uri,-1):null,i+1<currentItems.size()?()->move(uri,1):null);break;}}
    private boolean mediaUri(Uri uri){return MediaStore.AUTHORITY.equals(uri.getAuthority())&&uri.getPath()!=null&&!uri.getPath().contains("/picker/");}
    void actions(Uri uri,LinearLayout row){Button share=a.button(R.string.ui_share_525fa6,a.surface,a.ink,()->{String type=a.getContentResolver().getType(uri);Intent i=new Intent(Intent.ACTION_SEND).setType(type==null?"application/octet-stream":type).putExtra(Intent.EXTRA_STREAM,uri);i.setClipData(ClipData.newRawUri(a.getString(R.string.ui_item_fd1904),uri));i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);a.external(Intent.createChooser(i,a.getString(R.string.ui_share_525fa6)));});a.compactControl(share,R.drawable.ic_share,a.getString(R.string.ui_share_525fa6),false);row.addView(share,a.navParams(row.getChildCount()==0?0:4));boolean bin=trashEnabled()&&mediaUri(uri);Button del=a.button(R.string.ui_delete_6b177b,a.surface,a.ink,()->a.dialog().setTitle(a.getString(R.string.ui_delete_this_item_548847)).setMessage(a.getString(bin?R.string.ui_you_can_recover_the_item_from_trash_while_a4b3ea:R.string.ui_this_item_may_be_permanently_deleted_your_013902)).setNegativeButton(a.getString(R.string.ui_keep_08be33),null).setPositiveButton(a.getString(R.string.ui_delete_6b177b),(d,w)->{if(bin)operation(MOVE,Collections.singletonList(uri));else delete(uri);}).show());a.compactControl(del,R.drawable.ic_delete,a.getString(R.string.ui_delete_6b177b),false);row.addView(del,a.navParams(4));}
    @android.annotation.TargetApi(30)
    private List<Item> trackedTrash() {if(Build.VERSION.SDK_INT<30)throw new IllegalStateException("Trash requires Android 11");List<Item> items=new ArrayList<>();for(String id:tracked()){Uri uri=Uri.parse(TrashIdentity.uri(id));if(!mediaUri(uri))throw new IllegalStateException("Invalid media URI");android.os.Bundle args=new android.os.Bundle();args.putInt(MediaStore.QUERY_ARG_MATCH_TRASHED,MediaStore.MATCH_INCLUDE);try(Cursor c=a.getContentResolver().query(uri,new String[]{"_display_name","bucket_display_name","date_added","is_trashed","generation_added"},args,null)){if(c==null)throw new IllegalStateException("No cursor");if(c.moveToFirst()&&c.getInt(3)==1&&TrashIdentity.matches(id,uri.toString(),c.getLong(2),c.getLong(4)))items.add(new Item(uri,c.getString(0),c.getString(1),String.valueOf(uri.getPath()).contains("/video/"),c.getLong(2)));}}items.sort(Comparator.comparingLong(Item::date).reversed());return items;}
    private void trash(){rememberGrid();if(Build.VERSION.SDK_INT<30||(!trashEnabled()&&tracked().isEmpty()))return;if(!allowed()){open();return;}selecting=false;selected.clear();if(!showingTrash)trashFirst=trashTop=0;showingTrash=true;a.start("trash",a.getString(R.string.ui_trash_c5f731));a.loadRead(this::trackedTrash,items->{renderGrid(items,0,true);});}
    private void restore(Uri uri){a.dialog().setTitle(a.getString(R.string.ui_restore_items_8b883a)).setNegativeButton(a.getString(R.string.ui_cancel_6c3de5),null).setPositiveButton(a.getString(R.string.ui_restore_2f4de6),(d,w)->operation(RESTORE,Collections.singletonList(uri))).show();}
    void settings(){recoverPending();a.start("gallery_settings",a.getString(R.string.ui_photos_and_videos_501fcb));if(Build.VERSION.SDK_INT<30){a.info(a.getString(R.string.ui_trash_is_unavailable_for_this_content_75bccc));return;}Switch toggle=new Switch(a);toggle.setText(a.getString(R.string.gallery_trash_option));toggle.setTextColor(a.ink);toggle.setTextSize(Typography.LABEL*a.scale);toggle.setMinHeight(a.dp(64));toggle.setPadding(a.dp(12),a.dp(8),a.dp(12),a.dp(8));a.design.background(toggle,a.surface,a.line,14);Drawable icon=ColorfulArt.command(a,R.drawable.ic_trash,a.accent);icon.setBounds(0,0,a.dp(24),a.dp(24));toggle.setCompoundDrawablesRelative(icon,null,null,null);toggle.setCompoundDrawablePadding(a.dp(12));toggle.setChecked(trashEnabled());toggle.setOnClickListener(v->{if(toggle.isChecked()){a.prefs.edit().putBoolean("gallery_trash",true).apply();settings();}else{toggle.setChecked(true);disableTrash();}});a.installHold(toggle);a.add(a.body,toggle,8);}
    private void disableTrash(){
        if(a.prefs.getInt("gallery_pending_code",0)!=0){journalError();return;}
        if(!a.prefs.edit().putBoolean("gallery_trash",false).commit()){journalError();return;}
        settings();
    }
    @android.annotation.TargetApi(30)
    private String mediaIdentity(Uri uri){if(Build.VERSION.SDK_INT<30)throw new IllegalStateException("Trash requires Android 11");android.os.Bundle args=new android.os.Bundle();args.putInt(MediaStore.QUERY_ARG_MATCH_TRASHED,MediaStore.MATCH_INCLUDE);try(Cursor c=a.getContentResolver().query(uri,new String[]{"date_added","generation_added","is_trashed"},args,null)){if(c==null||!c.moveToFirst()||c.getInt(2)!=0)throw new IllegalStateException("Media unavailable");return TrashIdentity.record(uri.toString(),c.getLong(0),c.getLong(1));}}
    private void operation(int code,List<Uri> uris){if(Build.VERSION.SDK_INT<30||uris.isEmpty())return;if(recovering||a.prefs.getInt("gallery_pending_code",0)!=0){recoverPending();journalError();return;}try{PendingIntent pi=MediaStore.createTrashRequest(a.getContentResolver(),uris,code==MOVE);Set<String> pending=new HashSet<>();for(Uri uri:uris)pending.add(code==MOVE?mediaIdentity(uri):uri.toString());if(!a.prefs.edit().putStringSet("gallery_pending_uris",pending).putInt("gallery_pending_code",code).commit())throw new IllegalStateException("Cannot record operation");liveRequest=true;requestPaused=false;a.startIntentSenderForResult(pi.getIntentSender(),code,null,0,0,0);}catch(Exception e){liveRequest=false;requestPaused=false;if(!finishOperation(null)){journalError();return;}a.message(a.getString(R.string.ui_operation_failed_try_again_ca1d91),a.getString(R.string.ui_operation_not_allowed_on_these_items_b94abd));}}
    boolean result(int request,int result){
        if(request==MOVE||request==RESTORE||request==LEGACY_PURGE){
            liveRequest=false;requestPaused=false;
            if(a.prefs.getInt("gallery_pending_code",0)!=request)return true;
            Set<String> owned=null;
            if(result==Activity.RESULT_OK){
                Set<String> ids=pending();owned=tracked();
                if(request==MOVE)owned.addAll(ids);else owned.removeIf(record->ids.contains(TrashIdentity.uri(record)));
            }
            if(!finishOperation(owned)){journalError();return true;}
            if(request==RESTORE)trash();else if(request==LEGACY_PURGE)settings();else if(result==Activity.RESULT_OK){selected.clear();selecting=false;reload();}
            return true;
        }
        if(request!=DELETE&&request!=LEGACY_DELETE)return false;if(result==Activity.RESULT_OK){if(request==LEGACY_DELETE&&pendingDelete!=null){Uri uri=pendingDelete;pendingDelete=null;delete(uri);}else{selected.clear();selecting=false;reload();}}else pendingDelete=null;return true;}
    private void read(List<Item> list,boolean video){Uri base=video?MediaStore.Video.Media.EXTERNAL_CONTENT_URI:MediaStore.Images.Media.EXTERNAL_CONTENT_URI;String[] projection=Build.VERSION.SDK_INT>=29?new String[]{"_id","_display_name","bucket_display_name","date_added","volume_name"}:new String[]{"_id","_display_name","bucket_display_name","date_added"};if(video){projection=Arrays.copyOf(projection,projection.length+1);projection[projection.length-1]="duration";}try(Cursor c=a.getContentResolver().query(base,projection,null,null,"date_added DESC",a.readSignal())){if(c!=null)while(c.moveToNext()){a.checkRead();String album=c.getString(2);String volume=Build.VERSION.SDK_INT>=29?c.getString(4):null;Uri actual=volume==null?base:video?MediaStore.Video.Media.getContentUri(volume):MediaStore.Images.Media.getContentUri(volume);list.add(new Item(ContentUris.withAppendedId(actual,c.getLong(0)),c.getString(1),album==null?a.getString(R.string.ui_other_ef204e):album,video,c.getLong(3),video?c.getLong(projection.length-1):0));}}catch(SecurityException ignored){/* Other media type may still be accessible. */}}
    private Bitmap thumbnail(Item item,int pixels,android.os.CancellationSignal signal)throws Exception {
        int size=MediaRows.thumbnailPixels(pixels);
        signal.throwIfCanceled();
        if(Build.VERSION.SDK_INT>=29)
            return a.getContentResolver().loadThumbnail(item.uri(),new Size(size,size),signal);
        if(!item.video()) {
            if(Build.VERSION.SDK_INT>=28) {
                try {
                    Bitmap result=android.graphics.ImageDecoder.decodeBitmap(
                            android.graphics.ImageDecoder.createSource(a.getContentResolver(),item.uri()),
                            (decoder,info,source)->{
                                signal.throwIfCanceled();
                                int w=info.getSize().getWidth(),h=info.getSize().getHeight();
                                int[] target=MediaRows.fitSize(w,h,size);
                                decoder.setAllocator(android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE);
                                if(target[0]!=w||target[1]!=h)decoder.setTargetSize(target[0],target[1]);
                            });
                    if(signal.isCanceled()){result.recycle();signal.throwIfCanceled();}
                    return result; // ImageDecoder has already applied orientation.
                }catch(java.io.IOException|IllegalArgumentException ex){signal.throwIfCanceled();} // Legacy decoder fallback.
            }
            android.graphics.BitmapFactory.Options o=new android.graphics.BitmapFactory.Options();
            o.inJustDecodeBounds=true;
            try(java.io.InputStream input=a.getContentResolver().openInputStream(item.uri())){android.graphics.BitmapFactory.decodeStream(input,null,o);}
            if(o.outWidth<=0||o.outHeight<=0)return null;
            o.inSampleSize=1;while(Math.max(o.outWidth,o.outHeight)/(o.inSampleSize*2)>=size)o.inSampleSize*=2;
            o.inJustDecodeBounds=false;
            signal.throwIfCanceled();
            try(java.io.InputStream input=a.getContentResolver().openInputStream(item.uri())){
                Bitmap bitmap=android.graphics.BitmapFactory.decodeStream(input,null,o);
                if(signal.isCanceled()){if(bitmap!=null)bitmap.recycle();signal.throwIfCanceled();}
                return MediaOrientation.apply(a,item.uri(),bitmap);
            }
        }
        // Provider-generated video thumbnails may already be rotated. Do not rotate twice.
        long id=ContentUris.parseId(item.uri());
        return MediaStore.Video.Thumbnails.getThumbnail(a.getContentResolver(),id,MediaStore.Video.Thumbnails.MINI_KIND,null);
    }
    private void delete(Uri uri){try{if(Build.VERSION.SDK_INT>=30&&MediaStore.AUTHORITY.equals(uri.getAuthority())&&uri.getPath()!=null&&!uri.getPath().contains("/picker/")){PendingIntent pi=MediaStore.createDeleteRequest(a.getContentResolver(),Collections.singletonList(uri));a.startIntentSenderForResult(pi.getIntentSender(),DELETE,null,0,0,0);return;}if(android.provider.DocumentsContract.isDocumentUri(a,uri)){if(android.provider.DocumentsContract.deleteDocument(a.getContentResolver(),uri)){reload();return;}}else if(MediaStore.AUTHORITY.equals(uri.getAuthority())&&!String.valueOf(uri.getPath()).contains("/picker/")){if(Build.VERSION.SDK_INT<=28&&!has(Manifest.permission.WRITE_EXTERNAL_STORAGE)){a.info(a.getString(R.string.ui_to_delete_on_this_android_version_allow_wr_48fc1e));pendingDelete=uri;a.requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},213);return;}if(a.getContentResolver().delete(uri,null,null)>0){reload();return;}}a.info(a.getString(R.string.ui_this_item_cannot_be_deleted_here_open_it_f_04d0a0));}catch(SecurityException e){if(Build.VERSION.SDK_INT==29&&e instanceof RecoverableSecurityException){try{pendingDelete=uri;a.startIntentSenderForResult(((RecoverableSecurityException)e).getUserAction().getActionIntent().getIntentSender(),LEGACY_DELETE,null,0,0,0);return;}catch(Exception ignored){}}a.info(a.getString(R.string.ui_deletion_not_authorized_select_the_item_fr_614d19));}catch(Exception e){a.info(a.getString(R.string.ui_deletion_unavailable_for_this_item_8c4eda));}}
    void retryLegacy(){if(pendingDelete!=null){Uri uri=pendingDelete;pendingDelete=null;delete(uri);}}
}
