package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenProfile471$Holder implements Opcodes {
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
  classWriter.visit(V17, ACC_FINAL | ACC_SUPER, "de/maxzwo/tpodcore/Profile471$Holder", null, "java/lang/Object", new String[] { "java/lang/reflect/InvocationHandler" });
  classWriter.visitSource("Profile471.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/Profile471");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/Profile471$Holder", "de/maxzwo/tpodcore/Profile471", "Holder", ACC_PRIVATE | ACC_FINAL | ACC_STATIC);
  fieldVisitor = classWriter.visitField(0, "inventory", "Ljava/lang/Object;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "target", "Ljava/lang/Object;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "viewer", "Ljava/util/UUID;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "name", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "pending", "Z", null, null);
  fieldVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PRIVATE, "<init>", "()V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(134, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC, "invoke", "(Ljava/lang/Object;Ljava/lang/reflect/Method;[Ljava/lang/Object;)Ljava/lang/Object;", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(136, label0);
  methodVisitor.visitVarInsn(ALOAD, 2);
  methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "java/lang/reflect/Method", "getName", "()Ljava/lang/String;", false);
  methodVisitor.visitLdcInsn("getInventory");
  methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "java/lang/String", "equals", "(Ljava/lang/Object;)Z", false);
  label1 = new Label();
  methodVisitor.visitJumpInsn(IFEQ, label1);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitFieldInsn(GETFIELD, "de/maxzwo/tpodcore/Profile471$Holder", "inventory", "Ljava/lang/Object;");
  label2 = new Label();
  methodVisitor.visitJumpInsn(GOTO, label2);
  methodVisitor.visitLabel(label1);
  methodVisitor.visitFrame(Opcodes.F_SAME, 0, null, 0, null);
  methodVisitor.visitVarInsn(ALOAD, 1);
  methodVisitor.visitVarInsn(ALOAD, 2);
  methodVisitor.visitVarInsn(ALOAD, 3);
  methodVisitor.visitMethodInsn(INVOKESTATIC, "de/maxzwo/tpodcore/Profile471", "objectMethod", "(Ljava/lang/Object;Ljava/lang/reflect/Method;[Ljava/lang/Object;)Ljava/lang/Object;", false);
  methodVisitor.visitLabel(label2);
  methodVisitor.visitFrame(Opcodes.F_SAME1, 0, null, 1, new Object[] {"java/lang/Object"});
  methodVisitor.visitInsn(ARETURN);
  methodVisitor.visitMaxs(3, 4);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
