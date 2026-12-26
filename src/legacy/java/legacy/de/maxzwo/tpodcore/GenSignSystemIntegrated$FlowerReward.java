package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenSignSystemIntegrated$FlowerReward implements Opcodes {
 private final ClassWriter classWriter=new ClassWriter(0);
 private MethodVisitor methodVisitor;
 private FieldVisitor fieldVisitor;
 private RecordComponentVisitor recordComponentVisitor;
 private AnnotationVisitor annotationVisitor0;
 private Label label0;
 public byte[] assemble(){
  part0();
  return classWriter.toByteArray();
 }
 private void part0(){
  classWriter.visit(V21, ACC_FINAL | ACC_SUPER, "de/maxzwo/tpodcore/SignSystemIntegrated$FlowerReward", null, "java/lang/Object", null);
  classWriter.visitSource("SignSystemIntegrated.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/SignSystemIntegrated");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/SignSystemIntegrated$FlowerReward", "de/maxzwo/tpodcore/SignSystemIntegrated", "FlowerReward", ACC_PRIVATE | ACC_FINAL | ACC_STATIC);
  fieldVisitor = classWriter.visitField(ACC_FINAL, "displayName", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_FINAL, "material", "Lorg/bukkit/Material;", null, null);
  fieldVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(0, "<init>", "(Ljava/lang/String;Lorg/bukkit/Material;)V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(659, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 1);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/SignSystemIntegrated$FlowerReward", "displayName", "Ljava/lang/String;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 2);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/SignSystemIntegrated$FlowerReward", "material", "Lorg/bukkit/Material;");
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(2, 3);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
