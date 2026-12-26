package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenModerationStore511$Work implements Opcodes {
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
  classWriter.visit(V17, ACC_ABSTRACT | ACC_INTERFACE, "de/maxzwo/tpodcore/ModerationStore511$Work", "<T:Ljava/lang/Object;>Ljava/lang/Object;", "java/lang/Object", null);
  classWriter.visitSource("ModerationStore511.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/ModerationStore511");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/ModerationStore511$Work", "de/maxzwo/tpodcore/ModerationStore511", "Work", ACC_PRIVATE | ACC_STATIC | ACC_ABSTRACT | ACC_INTERFACE);
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_ABSTRACT, "run", "()Ljava/lang/Object;", "()TT;", new String[] { "java/lang/Exception" });
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
