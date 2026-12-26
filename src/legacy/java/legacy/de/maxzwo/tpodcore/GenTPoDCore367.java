package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenTPoDCore367 implements Opcodes {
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
  classWriter.visit(V21, ACC_PUBLIC | ACC_SUPER, "de/maxzwo/tpodcore/TPoDCore367", null, "de/maxzwo/tpodcore/TPoDCore334", null);
  classWriter.visitSource("TPoDCore367.java", null);
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC, "<init>", "()V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(2, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "de/maxzwo/tpodcore/TPoDCore334", "<init>", "()V", false);
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC, "onEnable", "()V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(3, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "de/maxzwo/tpodcore/TPoDCore334", "onEnable", "()V", false);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESTATIC, "de/maxzwo/tpodcore/GameModeSwitcher367", "start", "(Ljava/lang/Object;)V", false);
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
