package io.github.aleksandardanailov.savetovault;
import android.app.*;
import android.content.*;
import android.os.*;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.view.*;
import android.widget.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import java.io.*;
import java.util.*;
import java.time.LocalDateTime;
public class Capture extends Activity {
 LinearLayout box; ScrollView scroll; SharedPreferences prefs;
 String url="",subject="",error=""; boolean details=false,busy=false;
 EditText title,desc; AutoCompleteTextView cat;
 int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
 void add(View v,int gap){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(gap);box.addView(v,lp);}
 TextView label(String t,int size,int color){
  TextView v=new TextView(this);v.setText(t);v.setTextSize(size);v.setTextColor(color);v.setLineSpacing(0,1.12f);if(size>=22||size<=13)v.setTypeface(Typeface.DEFAULT_BOLD);add(v,14);return v;
 }
 void btn(String t,boolean primary,View.OnClickListener action){
  Button b=new Button(this);b.setText(t);b.setAllCaps(false);b.setTextSize(17);b.setMinHeight(dp(54));
  b.setTextColor(primary?Color.WHITE:0xff36316b);GradientDrawable g=new GradientDrawable();g.setColor(primary?0xff443a90:0xffe6e3fc);g.setCornerRadius(dp(14));b.setBackground(g);b.setOnClickListener(action);add(b,14);
 }
 void toast(String msg){Toast.makeText(getApplicationContext(),msg,Toast.LENGTH_LONG).show();}
 protected void onCreate(Bundle b){
  super.onCreate(b);prefs=getSharedPreferences("local",0);
  scroll=new ScrollView(this);scroll.setBackgroundColor(0xfffaf9ff);
  box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(dp(22),dp(26),dp(22),dp(40));scroll.addView(box);
  scroll.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;});
  setContentView(scroll);
  if(Intent.ACTION_SEND.equals(getIntent().getAction())){
   CharSequence text=getIntent().getCharSequenceExtra(Intent.EXTRA_TEXT);
   url=Note.url(text==null?"":text.toString());
   String s=getIntent().getStringExtra(Intent.EXTRA_SUBJECT);
   if(!url.isEmpty()) subject=Catalog.title(url,s,getIntent().getStringExtra(Intent.EXTRA_TITLE),text.toString());
   if(url.isEmpty())error="No usable web address received. Share a web link from your browser or another app.";
  }
  scan();
 }
 String tree(){return prefs.getString("tree","");}
 void choose(){startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE),8);}
 protected void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);
  if(request!=8||result!=RESULT_OK||data==null||data.getData()==null)return;
  Uri u=data.getData();
  try{
   DocumentsContract.getTreeDocumentId(u); // Validate that this is a directory tree URI.
   int required=Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION;
   int flags=data.getFlags()&required;
   if(flags!=required){toast("Choose a folder with read and write access.");return;}
   getContentResolver().takePersistableUriPermission(u,flags);
   String old=tree();prefs.edit().putString("tree",u.toString()).apply();
   if(!old.isEmpty()&&!old.equals(tree()))try{getContentResolver().releasePersistableUriPermission(Uri.parse(old),flags);}catch(Exception ignored){}
   scan();
  }catch(Exception e){toast("Could not save access. Choose a writable folder in your vault.");}
 }
 Catalog catalog;
 boolean idea;
 String chosen="";
 boolean live(){return !isFinishing()&&!isDestroyed();}
 void top(){
  box.removeAllViews();scroll.scrollTo(0,0);
  label("SAVE TO VAULT    /    1.2",12,0xff5d5493);
 }
 void scan(){
  if(tree().isEmpty()){show();return;}
  top();label("Checking your links…",24,0xff242039);
  Uri root=Uri.parse(tree());
  Catalog result=new Catalog();
  result.cats.addAll(prefs.getStringSet("categories",Collections.emptySet()));
  new Thread(()->{
   try{
    String id=DocumentsContract.getTreeDocumentId(root);
    Uri children=DocumentsContract.buildChildDocumentsUriUsingTree(root,id);
    String[] cols={DocumentsContract.Document.COLUMN_DOCUMENT_ID,DocumentsContract.Document.COLUMN_DISPLAY_NAME};
    try(android.database.Cursor cur=getContentResolver().query(children,cols,null,null,null)){
     if(cur==null)throw new IOException();
     while(cur.moveToNext()){
      if(isDestroyed())return;
      String name=cur.getString(1);
      if(name==null||!name.toLowerCase(Locale.ROOT).endsWith(".md")||name.startsWith("."))continue;
      Uri file=DocumentsContract.buildDocumentUriUsingTree(root,cur.getString(0));
      try(InputStream in=getContentResolver().openInputStream(file);
          Reader reader=new InputStreamReader(in,"UTF-8")){result.add(name,reader);}
      catch(Exception e){result.skipped++;}
     }
    }
    for(String s:new String[]{"Inbox","Learning","Ideas"})result.cats.add(s);
    runOnUiThread(()->{if(live()){catalog=result;show();}});
   }catch(Exception e){runOnUiThread(()->{if(live()){top();label("Could not check the folder",23,0xff242039);btn("Choose destination folder",true,v->choose());btn("Retry",false,v->scan());}});}
  }).start();
 }
 void keep(String c){
  if(c.isEmpty())return;
  Set<String> custom=new HashSet<>(prefs.getStringSet("categories",Collections.emptySet()));
  custom.add(c);prefs.edit().putStringSet("categories",custom).apply();catalog.cats.add(c);
 }
 void addCategory(boolean fromForm){
  EditText field=new EditText(this);field.setSingleLine();field.setHint("e.g. Weekend projects");
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("New category").setView(field)
    .setNegativeButton("Cancel",null).setPositiveButton("Add",null).create();
  dialog.show();
  dialog.getButton(-1).setOnClickListener(v->{
   String raw=Catalog.category(field.getText().toString());
   if(raw.isEmpty()||raw.length()>100){field.setError("Enter 1 to 100 characters");return;}
   String c=catalog.resolve(raw);
   boolean exists=catalog.cats.contains(c);
   keep(c);chosen=c;dialog.dismiss();
   if(fromForm){setupCategories();cat.setText(c,false);}else show();
   toast(exists?"Selected existing category":"Category saved on this phone");
  });
 }
 void setupCategories(){
  cat.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_dropdown_item_1line,new ArrayList<String>(catalog.cats)));
 }
 String summary(){return catalog.read+" links checked"+(catalog.skipped==0?"":"  ·  "+catalog.skipped+" files skipped");}
 void report(){
  StringBuilder b=new StringBuilder();int count=0;
  for(List<String> group:catalog.matches.values())if(group.size()>1){
   count++;b.append("Group ").append(count).append("\n").append(String.join("\n",group)).append("\n\n");
  }
  new AlertDialog.Builder(this).setTitle(count==0?"No duplicates found":"Possible duplicates · "+count)
   .setMessage(summary()+"\n\n"+b.toString()+"Only the selected folder was checked (not subfolders). Nothing was changed.")
   .setPositiveButton("Close",null).show();
 }
 void show(){
  top();
  if(tree().isEmpty()){
   label("Choose your capture folder",28,0xff242039);
   label("Choose a dedicated folder inside your Markdown vault. Existing notes will be scanned for duplicates and categories.",16,0xff494460);
   btn("Choose destination folder",true,v->choose());return;
  }
  if(url.isEmpty()&&!idea){
   label("Capture an idea",29,0xff242039);
   if(!error.isEmpty())label(error,16,0xff923322);
   label(chosen.isEmpty()?"Start a note here, or share a web link from another app.":"Selected category · "+chosen,16,0xff494460);
   btn("New idea",true,v->{idea=true;details=true;show();});
   btn("+ New category",false,v->addCategory(false));
   label("YOUR VAULT",12,0xff5d5493);
   label(summary(),16,0xff494460);
   btn("Review duplicates",false,v->report());
   btn("Rescan folder",false,v->scan());
   label(DocumentsContract.getTreeDocumentId(Uri.parse(tree())),14,0xff494460);
   btn("Change folder",false,v->choose());return;
  }
  label(idea?"New idea":Note.platform(url),28,0xff242039);
  if(!idea){
   TextView link=label(url,14,0xff514970);link.setMaxLines(3);link.setEllipsize(android.text.TextUtils.TruncateAt.END);
   List<String> dup=catalog.matches.get(Catalog.key(url));
   if(dup!=null){
    label("Already saved",23,0xff8a4207);
    label(String.join("\n",dup),16,0xff494460);
    btn("Skip and go home",true,v->home());
    if(!details){btn("Save another copy…",false,v->{details=true;show();});return;}
   }
  }
  if(!details){
   if(!subject.isEmpty())label(subject,17,0xff242039);
   btn("Quick Save  ·  Inbox",true,v->save(subject,"Inbox",""));
   btn("Save with Details",false,v->{details=true;show();});
   label(summary()+"\nAfter saving, your home screen opens.",14,0xff514970);
  }else{
   label("TITLE",12,0xff514970);title=new EditText(this);title.setSingleLine();title.setText(subject);
   title.setHint(idea?"Name your idea":"Short title (optional)");add(title,0);
   label("CATEGORY",12,0xff514970);cat=new AutoCompleteTextView(this);cat.setSingleLine();cat.setThreshold(1);
   setupCategories();cat.setText(chosen,false);
   cat.setHint("Inbox · tap to choose or type");cat.setOnClickListener(v->cat.showDropDown());add(cat,0);
   btn("+ New category",false,v->addCategory(true));
   label(idea?"NOTES":"DESCRIPTION",12,0xff514970);desc=new EditText(this);desc.setHint(idea?"What do you have in mind?":"Why save this?");add(desc,0);
   btn("Save and go home",true,v->{
    String t=title.getText().toString();
    if(idea&&Note.clean(t).isEmpty()){title.setError("Add a title");return;}
    save(t,catalog.resolve(cat.getText().toString()),desc.getText().toString());
   });
  }
  btn("Cancel",false,v->finish());
 }
 void home(){
  if(!live())return;
  try{startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}catch(Exception ignored){}
  finish();
 }
 void save(String t,String c,String d){
  if(busy)return;busy=true;
  LocalDateTime now=LocalDateTime.now();String name=Note.name(t,url,now);byte[] bytes=Note.content(url,c,d,now).getBytes(java.nio.charset.StandardCharsets.UTF_8);
  Uri root=Uri.parse(tree());
  new Thread(()->{
   try{
    Uri parent=DocumentsContract.buildDocumentUriUsingTree(root,DocumentsContract.getTreeDocumentId(root));
    Uri out=DocumentsContract.createDocument(getContentResolver(),parent,"application/octet-stream",name);
    if(out==null)throw new IOException();
    try(OutputStream stream=getContentResolver().openOutputStream(out,"w")){stream.write(bytes);}
    runOnUiThread(()->{keep(c);toast("Saved to "+c);home();});
   }catch(Exception e){runOnUiThread(()->{busy=false;toast("Save failed. Check folder access and free space.");});}
  }).start();
 }
}
