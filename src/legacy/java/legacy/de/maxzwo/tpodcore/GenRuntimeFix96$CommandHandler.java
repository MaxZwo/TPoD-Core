package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenRuntimeFix96$CommandHandler implements Opcodes {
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
  classWriter.visit(V17, ACC_ABSTRACT | ACC_INTERFACE, "de/maxzwo/tpodcore/RuntimeFix96$CommandHandler", null, "java/lang/Object", null);
  classWriter.visitSource("RuntimeFix96.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/RuntimeFix96");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/RuntimeFix96$CommandHandler", "de/maxzwo/tpodcore/RuntimeFix96", "CommandHandler", ACC_PRIVATE | ACC_STATIC | ACC_ABSTRACT | ACC_INTERFACE);
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_ABSTRACT, "handle", "(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;[Ljava/lang/String;)Z", null, new String[] { "java/lang/Exception" });
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
