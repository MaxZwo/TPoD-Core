package legacy.de.maxzwo.befehleregeln.util;
import org.objectweb.asm.*;
public final class GenHeadUtil implements Opcodes {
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
  classWriter.visit(V21, ACC_PUBLIC | ACC_FINAL | ACC_SUPER, "de/maxzwo/befehleregeln/util/HeadUtil", null, "java/lang/Object", null);
  classWriter.visitSource("HeadUtil.java", null);
  classWriter.visitInnerClass("java/util/Base64$Encoder", "java/util/Base64", "Encoder", ACC_PUBLIC | ACC_STATIC);
  classWriter.visitInnerClass("java/util/Base64$Decoder", "java/util/Base64", "Decoder", ACC_PUBLIC | ACC_STATIC);
  classWriter.visitInnerClass("java/lang/invoke/MethodHandles$Lookup", "java/lang/invoke/MethodHandles", "Lookup", ACC_PUBLIC | ACC_FINAL | ACC_STATIC);
  methodVisitor = classWriter.visitMethod(ACC_PRIVATE, "<init>", "()V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(4, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_STATIC, "createHeadFromTextureUrl", "(Ljava/lang/String;)Lorg/bukkit/inventory/ItemStack;", null, null);
  methodVisitor.visitCode();
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESTATIC, "de/maxzwo/tpodcore/Ui501", "head", "(Ljava/lang/String;)Ljava/lang/Object;", false);
  methodVisitor.visitTypeInsn(CHECKCAST, "org/bukkit/inventory/ItemStack");
  methodVisitor.visitInsn(ARETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
