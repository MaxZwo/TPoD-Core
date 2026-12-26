package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenRuntimeFix99$Request implements Opcodes {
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
  classWriter.visit(V21, ACC_FINAL | ACC_SUPER, "de/maxzwo/tpodcore/RuntimeFix99$Request", null, "java/lang/Object", null);
  classWriter.visitSource("RuntimeFix99.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/RuntimeFix99");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/RuntimeFix99$Request", "de/maxzwo/tpodcore/RuntimeFix99", "Request", ACC_PRIVATE | ACC_FINAL | ACC_STATIC);
  fieldVisitor = classWriter.visitField(ACC_FINAL, "requester", "Ljava/util/UUID;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_FINAL, "target", "Ljava/util/UUID;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_FINAL, "type", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_FINAL, "created", "J", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_FINAL, "requesterName", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_FINAL, "targetName", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(0, "<init>", "(Ljava/util/UUID;Ljava/util/UUID;Ljava/lang/String;JLjava/lang/String;Ljava/lang/String;)V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(242, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 1);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/RuntimeFix99$Request", "requester", "Ljava/util/UUID;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 2);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/RuntimeFix99$Request", "target", "Ljava/util/UUID;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 3);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/RuntimeFix99$Request", "type", "Ljava/lang/String;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(LLOAD, 4);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/RuntimeFix99$Request", "created", "J");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 6);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/RuntimeFix99$Request", "requesterName", "Ljava/lang/String;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 7);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/RuntimeFix99$Request", "targetName", "Ljava/lang/String;");
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(3, 8);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
