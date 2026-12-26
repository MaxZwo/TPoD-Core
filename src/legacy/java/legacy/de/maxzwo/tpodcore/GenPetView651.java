package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenPetView651 implements Opcodes {
 private final ClassWriter classWriter=new ClassWriter(0);
 private MethodVisitor methodVisitor;
 private FieldVisitor fieldVisitor;
 private RecordComponentVisitor recordComponentVisitor;
 private AnnotationVisitor annotationVisitor0;
 private Label label0;
 private Label label1;
 private Label label2;
 public byte[] assemble(){
  part0();
  return classWriter.toByteArray();
 }
 private void part0(){
  classWriter.visit(V17, ACC_FINAL | ACC_SUPER, "de/maxzwo/tpodcore/PetView651", null, "java/lang/Object", null);
  classWriter.visitSource("PetView651.java", null);
  classWriter.visitInnerClass("de/maxzwo/tpodcore/PetVisual608$Body", "de/maxzwo/tpodcore/PetVisual608", "Body", ACC_STATIC);
  methodVisitor = classWriter.visitMethod(0, "<init>", "()V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(2, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_STATIC, "offset", "(Ljava/lang/String;)F", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(3, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitLdcInsn("mr_blop");
  methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "java/lang/String", "equals", "(Ljava/lang/Object;)Z", false);
  label1 = new Label();
  methodVisitor.visitJumpInsn(IFEQ, label1);
  methodVisitor.visitLdcInsn(Float.valueOf("-90.0"));
  label2 = new Label();
  methodVisitor.visitJumpInsn(GOTO, label2);
  methodVisitor.visitLabel(label1);
  methodVisitor.visitFrame(Opcodes.F_SAME, 0, null, 0, null);
  methodVisitor.visitInsn(FCONST_0);
  methodVisitor.visitLabel(label2);
  methodVisitor.visitFrame(Opcodes.F_SAME1, 0, null, 1, new Object[] {Opcodes.FLOAT});
  methodVisitor.visitInsn(FRETURN);
  methodVisitor.visitMaxs(2, 1);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_STATIC, "logicalYaw", "(Lde/maxzwo/tpodcore/PetVisual608$Body;)F", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(4, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitFieldInsn(GETFIELD, "de/maxzwo/tpodcore/PetVisual608$Body", "item", "Lorg/bukkit/entity/ItemDisplay;");
  methodVisitor.visitMethodInsn(INVOKEINTERFACE, "org/bukkit/entity/ItemDisplay", "getLocation", "()Lorg/bukkit/Location;", true);
  methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "org/bukkit/Location", "getYaw", "()F", false);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitFieldInsn(GETFIELD, "de/maxzwo/tpodcore/PetVisual608$Body", "id", "Ljava/lang/String;");
  methodVisitor.visitMethodInsn(INVOKESTATIC, "de/maxzwo/tpodcore/PetView651", "offset", "(Ljava/lang/String;)F", false);
  methodVisitor.visitInsn(FSUB);
  methodVisitor.visitInsn(FRETURN);
  methodVisitor.visitMaxs(2, 1);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
