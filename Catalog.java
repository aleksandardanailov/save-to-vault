package io.github.aleksandardanailov.savetovault;
import java.util.*;
import java.net.*;
import java.io.*;
import java.util.regex.*;

final class Catalog {
 final Map<String,List<String>> matches=new LinkedHashMap<>();
 final TreeSet<String> cats=new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
 int skipped=0,read=0;
 static String category(String c){return Note.clean(c).replaceAll("\\s+"," ");}
 String resolve(String raw){
  String c=category(raw);
  if(c.isEmpty())return "Inbox";
  for(String s:cats)if(c.equalsIgnoreCase(s))return s;
  return c;
 }
 static String title(String url,String... choices){
  for(String v:choices){
   if(v==null)continue;
   String s=Note.clean(v.replace(url,"")).trim().replaceAll("^[|:–— -]+|[|:–— -]+$","");
   if(s.length()>1 && s.length()<=180 && Note.url(s).isEmpty() && !s.equalsIgnoreCase(Note.platform(url))) return s;
  }
  return "";
 }
 static String key(String u){
  URI uri=URI.create(u);
  String host=uri.getHost().toLowerCase(Locale.ROOT),path=uri.getRawPath();
  String platform=Note.platform(u);
  int port=uri.getPort();
  String scheme=uri.getScheme().toLowerCase(Locale.ROOT);
  if(("https".equals(scheme)&&port==443)||("http".equals(scheme)&&port==80))port=-1;
  if(port<0){
   if(host.matches("((www|m|mobile|web|mbasic)\\.)?facebook\\.com"))host="facebook.com";
   if(host.matches("((www|m)\\.)?instagram\\.com"))host="instagram.com";
   if(host.matches("((www|m|music)\\.)?youtube\\.com"))host="youtube.com";
  }
  String vid=null;
  List<String> q=new ArrayList<>();
  if(uri.getRawQuery()!=null)for(String pair:uri.getRawQuery().split("&")){
   String k=pair.split("=",2)[0].toLowerCase(Locale.ROOT);
   if(k.startsWith("utm_")||k.equals("fbclid")||k.equals("gclid"))continue;
   if(platform.equals("Facebook")&&k.matches("mibextid|__tn__|__cft__.*"))continue;
   if(platform.equals("Instagram")&&k.matches("igsh|igshid|utm_source"))continue;
   if(platform.equals("YouTube")&&k.matches("si|feature"))continue;
   if(pair.startsWith("v="))vid=pair.substring(2);
   if(!pair.isEmpty())q.add(pair);
  }
  if(port<0){
   if(host.equals("youtu.be"))vid=path.replaceAll("^/|/$","");
   else if(host.equals("youtube.com")&&path.matches("/(shorts|embed|live)/[\\w-]+/?"))vid=path.split("/")[2];
   else if(!host.equals("youtube.com")||!path.equals("/watch"))vid=null;
   if(vid!=null&&vid.matches("[\\w-]{11}"))return "video:"+vid;
   if(host.equals("instagram.com")||host.equals("facebook.com")){
    path=path.replaceFirst("/+$","");
    if(host.equals("instagram.com"))path=path.replaceFirst("^/(reel|reels|p|tv)/","/media/");
    if(host.equals("facebook.com"))path=path.replaceFirst("^/reels/","/reel/");
    scheme="https";
   }
  }
  String fragment=uri.getRawFragment();
  return scheme+"://"+host+(port<0?"":":"+port)+(path.isEmpty()?"/":path)+(q.isEmpty()?"":"?"+String.join("&",q))+(fragment==null?"":"#"+fragment);
 }
 static String scalar(String v){
  v=v.trim();
  if(v.length()>1 && v.startsWith("\"") && v.endsWith("\""))return v.substring(1,v.length()-1).replace("\\\"","\"").replace("\\/","/").replace("\\\\","\\");
  if(v.length()>1 && v.startsWith("'") && v.endsWith("'"))return v.substring(1,v.length()-1).replace("''","'");
  return v;
 }
 void add(String file,Reader input)throws IOException{
  BufferedReader r=new BufferedReader(input);
  String line=r.readLine();
  if(line==null||!line.replace("\uFEFF","").trim().equals("---")){skipped++;return;}
  String u="",cat="",type="";
  boolean closed=false;
  for(int n=0;n<128&&(line=r.readLine())!=null;n++){
   if(line.trim().equals("---")){closed=true;break;}
   int i=line.indexOf(':');if(i<=0)continue;
   String k=line.substring(0,i).trim(),v=scalar(line.substring(i+1));
   if(k.equalsIgnoreCase("category"))cat=category(v);
   if(k.equalsIgnoreCase("url"))u=Note.url(v);
   if(k.equalsIgnoreCase("type"))type=v;
  }
  if(!closed){skipped++;return;}
  if(!cat.isEmpty())cats.add(cat);
  if(u.isEmpty()){if(!type.equals("idea"))skipped++;return;}
  String key=key(u);
  if(!matches.containsKey(key))matches.put(key,new ArrayList<>());
  matches.get(key).add(file+(cat.isEmpty()?"":"  ·  "+cat));read++;
 }
}
