package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenChatPatch$CommandHandler implements Opcodes {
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
  classWriter.visit(V21, ACC_ABSTRACT | ACC_INTERFACE, "de/maxzwo/tpodcore/ChatPatch$CommandHandler", null, "java/lang/Object", null);
  classWriter.visitSource("ChatPatch.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/ChatPatch");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/ChatPatch$CommandHandler", "de/maxzwo/tpodcore/ChatPatch", "CommandHandler", ACC_PRIVATE | ACC_STATIC | ACC_ABSTRACT | ACC_INTERFACE);
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_ABSTRACT, "handle", "(Ljava/lang/Object;[Ljava/lang/Object;)Z", null, new String[] { "java/lang/Exception" });
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
