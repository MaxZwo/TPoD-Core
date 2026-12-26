package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenDiscordForum649$TagWriter implements Opcodes {
 private final ClassWriter classWriter=new ClassWriter(0);
 private MethodVisitor methodVisitor;
 private FieldVisitor fieldVisitor;
 private RecordComponentVisitor recordComponentVisitor;
 private AnnotationVisitor annotationVisitor0;
 public byte[] assemble(){
  part0();
  return classWriter.toByteArray();
 }
 private void part0(){
  classWriter.visit(V17, ACC_ABSTRACT | ACC_INTERFACE, "de/maxzwo/tpodcore/DiscordForum649$TagWriter", null, "java/lang/Object", null);
  classWriter.visitSource("DiscordForum649.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/DiscordForum649");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/DiscordForum649$TagWriter", "de/maxzwo/tpodcore/DiscordForum649", "TagWriter", ACC_STATIC | ACC_ABSTRACT | ACC_INTERFACE);
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_ABSTRACT, "write", "(Lcom/google/gson/JsonObject;)Lcom/google/gson/JsonObject;", null, null);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
