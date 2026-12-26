package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenBannerSecurePatch$Session implements Opcodes {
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
  classWriter.visit(V21, ACC_FINAL | ACC_SUPER, "de/maxzwo/tpodcore/BannerSecurePatch$Session", null, "java/lang/Object", null);
  classWriter.visitSource("BannerSecurePatch.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/BannerSecurePatch");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/BannerSecurePatch$Session", "de/maxzwo/tpodcore/BannerSecurePatch", "Session", ACC_PRIVATE | ACC_FINAL | ACC_STATIC);
  fieldVisitor = classWriter.visitField(ACC_FINAL, "inventory", "Ljava/lang/Object;", null, null);
  fieldVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(0, "<init>", "(Ljava/lang/Object;)V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(28, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 1);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/BannerSecurePatch$Session", "inventory", "Ljava/lang/Object;");
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(2, 2);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
