package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenSafeProxy329 implements Opcodes {
 private final ClassWriter classWriter=new ClassWriter(0);
 private MethodVisitor methodVisitor;
 private FieldVisitor fieldVisitor;
 private RecordComponentVisitor recordComponentVisitor;
 private AnnotationVisitor annotationVisitor0;
 private Label label0;
 private Label label1;
 public byte[] assemble(){
  part0();
  return classWriter.toByteArray();
 }
 private void part0(){
  classWriter.visit(V21, ACC_PUBLIC | ACC_FINAL | ACC_SUPER, "de/maxzwo/tpodcore/SafeProxy329", null, "java/lang/Object", null);
  classWriter.visitSource("SafeProxy329.java", null);
  classWriter.visitNestMember("de/maxzwo/tpodcore/SafeProxy329$1");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/SafeProxy329$1", null, null, 0);
  methodVisitor = classWriter.visitMethod(ACC_PRIVATE, "<init>", "()V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(8, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_STATIC, "newProxyInstance", "(Ljava/lang/ClassLoader;[Ljava/lang/Class;Ljava/lang/reflect/InvocationHandler;)Ljava/lang/Object;", "(Ljava/lang/ClassLoader;[Ljava/lang/Class<*>;Ljava/lang/reflect/InvocationHandler;)Ljava/lang/Object;", null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(11, label0);
  methodVisitor.visitTypeInsn(NEW, "de/maxzwo/tpodcore/SafeProxy329$1");
  methodVisitor.visitInsn(DUP);
  methodVisitor.visitVarInsn(ALOAD, 2);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "de/maxzwo/tpodcore/SafeProxy329$1", "<init>", "(Ljava/lang/reflect/InvocationHandler;)V", false);
  methodVisitor.visitVarInsn(ASTORE, 3);
  label1 = new Label();
  methodVisitor.visitLabel(label1);
  methodVisitor.visitLineNumber(29, label1);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 1);
  methodVisitor.visitVarInsn(ALOAD, 3);
  methodVisitor.visitMethodInsn(INVOKESTATIC, "de/maxzwo/tpodcore/ProxyGuard497", "create", "(Ljava/lang/ClassLoader;[Ljava/lang/Class;Ljava/lang/reflect/InvocationHandler;)Ljava/lang/Object;", false);
  methodVisitor.visitInsn(ARETURN);
  methodVisitor.visitMaxs(3, 4);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
