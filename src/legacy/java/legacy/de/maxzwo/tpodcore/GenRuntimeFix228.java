package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenRuntimeFix228 implements Opcodes {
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
  classWriter.visit(V21, ACC_PUBLIC | ACC_FINAL | ACC_SUPER, "de/maxzwo/tpodcore/RuntimeFix228", null, "java/lang/Object", null);
  classWriter.visitSource("RuntimeFix228.java", null);
  methodVisitor = classWriter.visitMethod(ACC_PRIVATE, "<init>", "()V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(3, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_STATIC, "start", "(Ljava/lang/Object;)V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(5, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESTATIC, "de/maxzwo/tpodcore/RuntimeFix226", "start", "(Ljava/lang/Object;)V", false);
  label1 = new Label();
  methodVisitor.visitLabel(label1);
  methodVisitor.visitLineNumber(6, label1);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESTATIC, "de/maxzwo/tpodcore/ClearLagModule", "start", "(Ljava/lang/Object;)V", false);
  label2 = new Label();
  methodVisitor.visitLabel(label2);
  methodVisitor.visitLineNumber(7, label2);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESTATIC, "de/maxzwo/tpodcore/RuntimeFix231", "start", "(Ljava/lang/Object;)V", false);
  label3 = new Label();
  methodVisitor.visitLabel(label3);
  methodVisitor.visitLineNumber(8, label3);
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
