package io.github.aleksandardanailov.savetovault;
import java.io.*;
import java.time.*;
public class Check {
 static int n;
 static void ok(boolean b){if(!b)throw new AssertionError(n+1);n++;}
 static void match(String a,String b,boolean expected){ok(Catalog.key(a).equals(Catalog.key(b))==expected);}
 public static void main(String[] args)throws Exception{
  String reel="https://www.instagram.com/reel/Abc/?igsh=abc";
  match(reel,"https://instagram.com/p/Abc",true);
  match(reel,"https://instagram.com/reel/abc",false);
  match("https://m.facebook.com/reel/45?mibextid=23","https://www.facebook.com/reel/45/",true);
  match("https://facebook.com/watch/?v=23","https://facebook.com/watch/?v=24",false);
  match("https://youtu.be/ABCDEFGHIJK?si=123","https://www.youtube.com/watch?v=ABCDEFGHIJK&t=123",true);
  match("https://example.org/doc?utm_source=abc&id=2","https://example.org/doc?id=2",true);
  match("https://example.org/#a","https://example.org/#b",false);
  match("https://example.org/a","https://example.org/b",false);
  Catalog c=new Catalog();
  c.add("old.md",new StringReader("\uFEFF---\r\ncategory: 'My Ideas'\r\nURL: "+reel+"\r\n---\r\n"));
  String name="Dad's \"DIY\"";
  c.add("new.md",new StringReader(Note.content(reel,name,"",LocalDateTime.now())));
  c.add("idea.md",new StringReader(Note.content("","My Plans","First\nnext",LocalDateTime.now())));
  c.add("bad.md",new StringReader("no metadata"));
  ok(c.matches.get(Catalog.key(reel)).size()==2);
  ok(c.resolve("my   ideas").equals("My Ideas"));
  ok(c.cats.contains(name)&&c.cats.contains("My Plans"));
  ok(c.read==2&&c.skipped==1);
  ok(Catalog.title(reel,"Instagram","New project "+reel).equals("New project"));
  ok(c.resolve(" ").equals("Inbox"));
  String full="https://example.org/a?utm_source=demo&id=2#section";
  String saved=Note.content(full,"Inbox","Demo",LocalDateTime.now());
  ok(saved.contains("url: "+Note.quote(full)));
  ok(saved.contains("type: bookmark"));
  ok(Note.content("","Ideas","Demo",LocalDateTime.now()).contains("type: idea"));
  String file=Note.name("A # \"Title\" / test :?",full,LocalDateTime.now());
  ok(file.endsWith(".md")&&!file.contains("/")&&!file.contains(":"));
  ok(Note.url("file:///somewhere").isEmpty());
  ok(Note.url("https://user:pass@example.org/a").isEmpty());
  System.err.println(n+" checks passed");System.out.println(Note.content("","My Plans","One\nTwo",LocalDateTime.now()));
 }
}
