package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenRewardDialog576$Answer implements Opcodes {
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
  classWriter.visit(V17, ACC_ABSTRACT | ACC_INTERFACE, "de/maxzwo/tpodcore/RewardDialog576$Answer", null, "java/lang/Object", null);
  classWriter.visitSource("RewardDialog576.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/RewardDialog576");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/RewardDialog576$Answer", "de/maxzwo/tpodcore/RewardDialog576", "Answer", ACC_STATIC | ACC_ABSTRACT | ACC_INTERFACE);
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_ABSTRACT, "accept", "(Ljava/lang/String;)V", null, new String[] { "java/lang/Exception" });
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
