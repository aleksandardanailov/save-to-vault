package io.github.aleksandardanailov.savetovault;
import java.net.URI;
import java.util.*;
import java.util.regex.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
final class Note {
 static String url(String text) {
  Matcher m=Pattern.compile("(?i)https?://[^\\s<>\"\\p{C}]+").matcher(text);
  while(m.find()) try {
   String u=m.group(); URI parsed=URI.create(u);
   if(u.length()<=8192 && parsed.getHost()!=null && parsed.getUserInfo()==null) return u;
  } catch(IllegalArgumentException ignored){}
  return "";
 }
 static String platform(String u){
  String h=URI.create(u).getHost().toLowerCase(Locale.ROOT);
  String[][] brands={{"facebook.com","Facebook"},{"fb.watch","Facebook"},{"instagram.com","Instagram"},{"youtube.com","YouTube"},{"youtu.be","YouTube"},{"github.com","GitHub"},{"reddit.com","Reddit"},{"tiktok.com","TikTok"}};
  for(String[] b:brands) if(h.equals(b[0])||h.endsWith("."+b[0])) return b[1];
  return h;
 }
 static String clean(String s){return s.replaceAll("[\\p{C}\\p{Zl}\\p{Zp}]"," ").trim();}
 static String quote(String s){return "\""+clean(s).replace("\\","\\\\").replace("\"","\\\"")+"\"";}
 static String name(String title,String u,LocalDateTime now){
  String s=clean(title).replaceAll("[\\\\/:*?\"<>|#\\[\\]^]"," ").replaceAll("\\s+"," ").trim();
  s=s.replaceFirst("^[. ]+","");if(s.isEmpty())s=u.isEmpty()?"Idea":platform(u);
  if(s.codePointCount(0,s.length())>48)s=s.substring(0,s.offsetByCodePoints(0,48));
  return s+" - "+now.format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss",Locale.ROOT))+"-"+UUID.randomUUID().toString().substring(0,5)+".md";
 }
 static String content(String u,String category,String description,LocalDateTime now){
  if(u.isEmpty()){
   String notes=description.replace("\r","").replace("\n","\n> ");
   return "---\ntype: idea\ncategory: "+quote(category)+"\nsource: Android\ntags:\n  - idea\nadded: "+now.toLocalDate()+"\n---\n\n# "+clean(description.isEmpty()?"Idea":"My idea")+"\n\n> "+notes+"\n";
  }
  return "---\ntype: bookmark\ncategory: "+quote(category)+"\nurl: "+quote(u)+"\ndescription: "+quote(description)+"\nwatched: false\nplatform: "+quote(platform(u))+"\nfavorite: false\nsource: Android\ntags:\n  - bookmark\nadded: "+now.toLocalDate()+"\n---\n\n## 📝 My Notes\n\n\n## 💡 Key Takeaways\n\n\n## 🔗 Related Topics\n";
 }
}
