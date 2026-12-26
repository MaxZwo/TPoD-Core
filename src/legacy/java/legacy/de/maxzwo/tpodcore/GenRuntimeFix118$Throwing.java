package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenRuntimeFix118$Throwing implements Opcodes {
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
  classWriter.visit(V21, ACC_ABSTRACT | ACC_INTERFACE, "de/maxzwo/tpodcore/RuntimeFix118$Throwing", null, "java/lang/Object", null);
  classWriter.visitSource("RuntimeFix118.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/RuntimeFix118");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/RuntimeFix118$Throwing", "de/maxzwo/tpodcore/RuntimeFix118", "Throwing", ACC_STATIC | ACC_ABSTRACT | ACC_INTERFACE);
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_ABSTRACT, "run", "()V", null, new String[] { "java/lang/Exception" });
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
