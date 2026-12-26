package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenCooldownFormat316 implements Opcodes {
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
  classWriter.visit(V21, ACC_PUBLIC | ACC_FINAL | ACC_SUPER, "de/maxzwo/tpodcore/CooldownFormat316", null, "java/lang/Object", null);
  classWriter.visitSource("CooldownFormat316.java", null);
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
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_STATIC, "head", "(JJ)Ljava/lang/String;", null, null);
  methodVisitor.visitCode();
  methodVisitor.visitVarInsn(LLOAD, 0);
  methodVisitor.visitVarInsn(LLOAD, 2);
  methodVisitor.visitMethodInsn(INVOKESTATIC, "de/maxzwo/tpodcore/TimeFormat486", "head", "(JJ)Ljava/lang/String;", false);
  methodVisitor.visitInsn(ARETURN);
  methodVisitor.visitMaxs(4, 4);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
