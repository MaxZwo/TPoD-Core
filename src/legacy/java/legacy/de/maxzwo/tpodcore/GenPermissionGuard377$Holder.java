package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenPermissionGuard377$Holder implements Opcodes {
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
  classWriter.visit(V21, ACC_FINAL | ACC_SUPER, "de/maxzwo/tpodcore/PermissionGuard377$Holder", null, "java/lang/Object", null);
  classWriter.visitSource("PermissionGuard377.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/PermissionGuard377");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/PermissionGuard377$Holder", "de/maxzwo/tpodcore/PermissionGuard377", "Holder", ACC_PRIVATE | ACC_FINAL | ACC_STATIC);
  fieldVisitor = classWriter.visitField(ACC_STATIC, "PLUGIN", "Lorg/bukkit/plugin/Plugin;", null, null);
  fieldVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PRIVATE, "<init>", "()V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(278, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
