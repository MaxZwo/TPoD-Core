package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenVote550$RunnableEx implements Opcodes {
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
  classWriter.visit(V17, ACC_ABSTRACT | ACC_INTERFACE, "de/maxzwo/tpodcore/Vote550$RunnableEx", null, "java/lang/Object", null);
  classWriter.visitSource("Vote550.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/Vote550");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/Vote550$RunnableEx", "de/maxzwo/tpodcore/Vote550", "RunnableEx", ACC_STATIC | ACC_ABSTRACT | ACC_INTERFACE);
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_ABSTRACT, "run", "()V", null, new String[] { "java/lang/Exception" });
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
