package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenPresentation606 implements Opcodes {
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
  classWriter.visit(V17, ACC_PUBLIC | ACC_FINAL | ACC_SUPER, "de/maxzwo/tpodcore/Presentation606", null, "java/lang/Object", null);
  classWriter.visitSource("Presentation606.java", null);
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC, "<init>", "()V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(2, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_STATIC, "directDrop", "(Lorg/bukkit/event/player/PlayerDropItemEvent;)Z", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(2, label0);
  methodVisitor.visitInsn(ICONST_0);
  methodVisitor.visitInsn(IRETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_STATIC, "worldName", "(Ljava/lang/String;)Ljava/lang/String;", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(2, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  label1 = new Label();
  methodVisitor.visitJumpInsn(IFNULL, label1);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitLdcInsn("PVP");
  methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "java/lang/String", "equalsIgnoreCase", "(Ljava/lang/String;)Z", false);
  methodVisitor.visitJumpInsn(IFEQ, label1);
  methodVisitor.visitLdcInsn("PvP");
  label2 = new Label();
  methodVisitor.visitJumpInsn(GOTO, label2);
  methodVisitor.visitLabel(label1);
  methodVisitor.visitFrame(Opcodes.F_SAME, 0, null, 0, null);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitLabel(label2);
  methodVisitor.visitFrame(Opcodes.F_SAME1, 0, null, 1, new Object[] {"java/lang/String"});
  methodVisitor.visitInsn(ARETURN);
  methodVisitor.visitMaxs(2, 1);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
