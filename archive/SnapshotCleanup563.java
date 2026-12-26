package de.maxzwo.tpodcore;
import java.nio.file.*;import java.nio.file.attribute.BasicFileAttributes;import java.io.IOException;import java.util.logging.Logger;
/** Only for retired snapshots after the replacement has been committed. Never used for rollback. */
public final class SnapshotCleanup563 {
 public static void retired(Path path){IOException failure=null;for(int attempt=0;attempt<3;attempt++)try{delete(path);return;}catch(IOException e){failure=e;}
 Logger.getLogger("TPoD-Core").warning("Neue Welt-Sicherung ist gültig. Alte Sicherung konnte nicht vollständig aufgeräumt werden und bleibt erhalten: "+path+" ("+failure.getClass().getSimpleName()+")");}
 static void delete(Path root)throws IOException{if(!Files.exists(root,LinkOption.NOFOLLOW_LINKS))return;Files.walkFileTree(root,new SimpleFileVisitor<Path>(){
  public FileVisitResult visitFile(Path file,BasicFileAttributes attrs)throws IOException{Files.deleteIfExists(file);return FileVisitResult.CONTINUE;}
  public FileVisitResult visitFileFailed(Path file,IOException e)throws IOException{if(e instanceof NoSuchFileException)return FileVisitResult.CONTINUE;throw e;}
  public FileVisitResult postVisitDirectory(Path dir,IOException e)throws IOException{if(e!=null)throw e;Files.deleteIfExists(dir);return FileVisitResult.CONTINUE;}
 });}
}
