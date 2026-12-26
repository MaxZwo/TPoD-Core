package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenRuntimeFixOld$Cmd implements Opcodes {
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
  classWriter.visit(V17, ACC_ABSTRACT | ACC_INTERFACE, "de/maxzwo/tpodcore/RuntimeFixOld$Cmd", null, "java/lang/Object", null);
  classWriter.visitSource("RuntimeFixOld.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/RuntimeFixOld");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/RuntimeFixOld$Cmd", "de/maxzwo/tpodcore/RuntimeFixOld", "Cmd", ACC_PRIVATE | ACC_STATIC | ACC_ABSTRACT | ACC_INTERFACE);
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_ABSTRACT, "run", "(Ljava/lang/Object;[Ljava/lang/String;)Z", null, new String[] { "java/lang/Exception" });
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
