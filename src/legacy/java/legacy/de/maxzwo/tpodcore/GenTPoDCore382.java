package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenTPoDCore382 implements Opcodes {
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
  classWriter.visit(V21, ACC_PUBLIC | ACC_SUPER, "de/maxzwo/tpodcore/TPoDCore382", null, "de/maxzwo/tpodcore/TPoDCore381", null);
  classWriter.visitSource("TPoDCore382.java", null);
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC, "<init>", "()V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(3, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "de/maxzwo/tpodcore/TPoDCore381", "<init>", "()V", false);
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC, "onEnable", "()V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(6, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "de/maxzwo/tpodcore/TPoDCore381", "onEnable", "()V", false);
  label1 = new Label();
  methodVisitor.visitLabel(label1);
  methodVisitor.visitLineNumber(7, label1);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESTATIC, "de/maxzwo/tpodcore/Modify382", "install", "(Ljava/lang/Object;)V", false);
  label2 = new Label();
  methodVisitor.visitLabel(label2);
  methodVisitor.visitLineNumber(8, label2);
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
