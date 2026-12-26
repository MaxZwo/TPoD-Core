package legacy.de.maxzwo.tpodcore.special.utility;
import org.objectweb.asm.*;
public final class GenUtilityLightChargeMenuHolder implements Opcodes {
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
  classWriter.visit(V21, ACC_PUBLIC | ACC_SUPER, "de/maxzwo/tpodcore/special/utility/UtilityLightChargeMenuHolder", null, "java/lang/Object", new String[] { "org/bukkit/inventory/InventoryHolder" });
  classWriter.visitSource("UtilityLightChargeMenuHolder.java", null);
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC, "<init>", "()V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(6, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitInsn(RETURN);
  label1 = new Label();
  methodVisitor.visitLabel(label1);
  methodVisitor.visitLocalVariable("this", "Lde/maxzwo/tpodcore/special/utility/UtilityLightChargeMenuHolder;", null, label0, label1, 0);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC, "getInventory", "()Lorg/bukkit/inventory/Inventory;", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(10, label0);
  methodVisitor.visitInsn(ACONST_NULL);
  methodVisitor.visitInsn(ARETURN);
  label1 = new Label();
  methodVisitor.visitLabel(label1);
  methodVisitor.visitLocalVariable("this", "Lde/maxzwo/tpodcore/special/utility/UtilityLightChargeMenuHolder;", null, label0, label1, 0);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
