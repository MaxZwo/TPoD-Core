package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenCrateLinks558$Set558 implements Opcodes {
 private final ClassWriter classWriter=new ClassWriter(0);
 private MethodVisitor methodVisitor;
 private FieldVisitor fieldVisitor;
 private RecordComponentVisitor recordComponentVisitor;
 private AnnotationVisitor annotationVisitor0;
 private Label label0;
 private Label label1;
 private Label label2;
 private Label label3;
 public byte[] assemble(){
  part0();
  return classWriter.toByteArray();
 }
 private void part0(){
  classWriter.visit(V17, ACC_FINAL | ACC_SUPER, "de/maxzwo/tpodcore/CrateLinks558$Set558", null, "java/lang/Object", null);
  classWriter.visitSource("CrateLinks558.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/CrateLinks558");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/CrateLinks558$Set558", "de/maxzwo/tpodcore/CrateLinks558", "Set558", ACC_FINAL | ACC_STATIC);
  methodVisitor = classWriter.visitMethod(0, "<init>", "()V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(7, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_STATIC, "valid", "(Ljava/net/URI;)Z", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(7, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "java/net/URI", "getHost", "()Ljava/lang/String;", false);
  label1 = new Label();
  methodVisitor.visitJumpInsn(IFNULL, label1);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "java/net/URI", "getScheme", "()Ljava/lang/String;", false);
  methodVisitor.visitLdcInsn("https");
  methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "java/lang/String", "equalsIgnoreCase", "(Ljava/lang/String;)Z", false);
  label2 = new Label();
  methodVisitor.visitJumpInsn(IFNE, label2);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "java/net/URI", "getScheme", "()Ljava/lang/String;", false);
  methodVisitor.visitLdcInsn("http");
  methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "java/lang/String", "equalsIgnoreCase", "(Ljava/lang/String;)Z", false);
  methodVisitor.visitJumpInsn(IFEQ, label1);
  methodVisitor.visitLabel(label2);
  methodVisitor.visitFrame(Opcodes.F_SAME, 0, null, 0, null);
  methodVisitor.visitInsn(ICONST_1);
  label3 = new Label();
  methodVisitor.visitJumpInsn(GOTO, label3);
  methodVisitor.visitLabel(label1);
  methodVisitor.visitFrame(Opcodes.F_SAME, 0, null, 0, null);
  methodVisitor.visitInsn(ICONST_0);
  methodVisitor.visitLabel(label3);
  methodVisitor.visitFrame(Opcodes.F_SAME1, 0, null, 1, new Object[] {Opcodes.INTEGER});
  methodVisitor.visitInsn(IRETURN);
  methodVisitor.visitMaxs(2, 1);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
