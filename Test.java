package io.github.aleksandardanailov.savetovault;
import java.time.*;
public class Test {
 public static void main(String[] args){
  LocalDateTime dt=LocalDateTime.of(2026,12,27,10,35);
  for(String host:new String[]{"www.instagram.com","m.facebook.com","youtu.be","example.org"}){
   String link="https://"+host+"/reel/123/?a=21&k=%20#top";
   String u=Note.url("Example post\n"+link+"\nmore");
   if(!u.equals(link)||!Note.url("file:///abc").isEmpty())throw new AssertionError();
   for(String cat:new String[]{"Inbox","Reader’s Notes","Reader's Notes","Learning"}){
    System.out.println(Note.name("A # \"Title\" / test :?",u,dt));
    System.out.println(Note.content(u,cat,"Quote \"x\"\n---\nnew: no",dt));
   }
  }
 }
}
