package de.maxzwo.tpodcore;
import java.nio.file.*;import java.io.*;import java.util.*;import java.util.logging.*;import java.util.regex.*;
/** Retire redundant templates only after a verified active template and completed reset. */
public final class SnapshotRetention588 {
 static final Logger LOG=Logger.getLogger("TPoD-Core");
 static void journal(Path path,Set<String> accepted)throws IOException{WorldPaths574.safe(path);if(!Files.exists(path,LinkOption.NOFOLLOW_LINKS))return;if(!Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS))throw new IOException("Ungültiges Sicherungsjournal: "+path);String state=WorldSnapshotStore458.properties(path).getProperty("state","");if(!accepted.contains(state))throw new IOException("Sicherungsjournal ist nicht abgeschlossen: "+path+" ("+state+")");}
 static List<Path> candidates(Path snapshot,Path active)throws IOException{
  String base=snapshot.getFileName().toString();if(!Set.of("Ikea","Lobby","PVP").contains(base))throw new IOException("Unbekannte Weltvorlage: "+base);
  WorldPaths574.safe(snapshot);WorldPaths574.safe(active);Path root=snapshot.toAbsolutePath().normalize().getParent();if(!active.toAbsolutePath().normalize().getParent().equals(root))throw new IOException("Vorlagenordner stimmen nicht überein");
  Set<String> complete=Set.of("committed","recovered");journal(snapshot.resolveSibling("."+base+".capture.properties"),complete);journal(snapshot.resolveSibling("."+base+".paper26.capture.properties"),complete);
  String uuid="[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}";Pattern obsolete=Pattern.compile(Pattern.quote(base)+"(?:\\.paper26)?\\.(?:previous|new)-"+uuid);List<Path> out=new ArrayList<>();
  try(var files=Files.list(root)){for(Path p:files.toList()){if(p.equals(active)||p.toAbsolutePath().normalize().equals(active.toAbsolutePath().normalize()))continue;boolean legacy=active.getFileName().toString().equals(base+".paper26")&&p.getFileName().toString().equals(base);if(legacy||obsolete.matcher(p.getFileName().toString()).matches()){WorldPaths574.safe(p);if(!Files.isDirectory(p,LinkOption.NOFOLLOW_LINKS))throw new IOException("Unerwarteter Sicherungspfad: "+p);out.add(p);}}}
  return out;
 }
 public static int clean(Path world,Path snapshot,Path active)throws IOException{
  WorldPaths574.safe(world);journal(world.getParent().resolve(".tpod-reset-backups").resolve(world.getFileName()).resolve("transaction.properties"),Set.of("committed","rolled-back"));
  // Checks complete file list, metadata, symlinks and every SHA-256 before deleting anything.
  SnapshotBridge574.verify(active);List<Path> retired=candidates(snapshot,active);int count=0;
  for(Path p:retired)try{SnapshotCleanup563.delete(p);count++;LOG.info("Welt-Reset: Überflüssige Vorlage entfernt: "+p.getFileName());}catch(IOException ex){LOG.log(Level.WARNING,"Welt-Reset: Alte Vorlage konnte nicht vollständig entfernt werden und wird beim nächsten Start erneut geprüft: "+p.getFileName(),ex);}
  if(count>0)LOG.info("Welt-Reset: "+active.getFileName()+" geprüft; "+count+" alte Vorlagen entfernt.");return count;
 }
 static void after(Path world,Path snapshot,Path active){try{clean(world,snapshot,active);}catch(IOException ex){LOG.log(Level.WARNING,"Welt-Reset: Automatische Bereinigung übersprungen; Sicherungen bleiben erhalten: "+snapshot.getFileName()+" – "+ex.getMessage());}}
}
