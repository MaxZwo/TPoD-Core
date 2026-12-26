package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenChatSystem169$Fn implements Opcodes {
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
  classWriter.visit(V21, ACC_ABSTRACT | ACC_INTERFACE, "de/maxzwo/tpodcore/ChatSystem169$Fn", null, "java/lang/Object", null);
  classWriter.visitSource("ChatSystem169.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/ChatSystem169");
  annotationVisitor0 = classWriter.visitAnnotation("Ljava/lang/FunctionalInterface;", true);
  annotationVisitor0.visitEnd();
  classWriter.visitInnerClass("de/maxzwo/tpodcore/ChatSystem169$Fn", "de/maxzwo/tpodcore/ChatSystem169", "Fn", ACC_PRIVATE | ACC_STATIC | ACC_ABSTRACT | ACC_INTERFACE);
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_ABSTRACT, "run", "(Ljava/lang/Object;)V", null, new String[] { "java/lang/Exception" });
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
