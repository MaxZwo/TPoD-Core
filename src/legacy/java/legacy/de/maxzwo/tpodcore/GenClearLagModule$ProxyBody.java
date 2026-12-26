package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenClearLagModule$ProxyBody implements Opcodes {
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
  classWriter.visit(V21, ACC_ABSTRACT | ACC_INTERFACE, "de/maxzwo/tpodcore/ClearLagModule$ProxyBody", null, "java/lang/Object", null);
  classWriter.visitSource("ClearLagModule.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/ClearLagModule");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/ClearLagModule$ProxyBody", "de/maxzwo/tpodcore/ClearLagModule", "ProxyBody", ACC_PRIVATE | ACC_STATIC | ACC_ABSTRACT | ACC_INTERFACE);
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_ABSTRACT, "call", "(Ljava/lang/Object;Ljava/lang/reflect/Method;[Ljava/lang/Object;)Ljava/lang/Object;", null, new String[] { "java/lang/Throwable" });
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
