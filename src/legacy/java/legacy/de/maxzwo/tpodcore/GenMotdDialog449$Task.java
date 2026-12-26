package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenMotdDialog449$Task implements Opcodes {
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
  classWriter.visit(V17, ACC_ABSTRACT | ACC_INTERFACE, "de/maxzwo/tpodcore/MotdDialog449$Task", null, "java/lang/Object", null);
  classWriter.visitSource("MotdDialog449.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/MotdDialog449");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/MotdDialog449$Task", "de/maxzwo/tpodcore/MotdDialog449", "Task", ACC_PRIVATE | ACC_STATIC | ACC_ABSTRACT | ACC_INTERFACE);
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_ABSTRACT, "run", "(Ljava/lang/Object;)V", null, new String[] { "java/lang/Exception" });
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
