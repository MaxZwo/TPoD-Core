package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenDrillCharge585$Menu implements Opcodes {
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
  classWriter.visit(V17, ACC_SUPER, "de/maxzwo/tpodcore/DrillCharge585$Menu", null, "java/lang/Object", new String[] { "org/bukkit/inventory/InventoryHolder" });
  classWriter.visitSource("DrillCharge585.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/DrillCharge585");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/DrillCharge585$Menu", "de/maxzwo/tpodcore/DrillCharge585", "Menu", ACC_STATIC);
  classWriter.visitInnerClass("de/maxzwo/tpodcore/LuxurySystems582$DrillMenu", "de/maxzwo/tpodcore/LuxurySystems582", "DrillMenu", ACC_STATIC);
  fieldVisitor = classWriter.visitField(0, "inv", "Lorg/bukkit/inventory/Inventory;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "tool", "Lde/maxzwo/tpodcore/LuxurySystems582$DrillMenu;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "material", "Lorg/bukkit/Material;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "gain", "I", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "amount", "I", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "label", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(0, "<init>", "()V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(5, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitInsn(ICONST_1);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/DrillCharge585$Menu", "amount", "I");
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(2, 1);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC, "getInventory", "()Lorg/bukkit/inventory/Inventory;", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(5, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitFieldInsn(GETFIELD, "de/maxzwo/tpodcore/DrillCharge585$Menu", "inv", "Lorg/bukkit/inventory/Inventory;");
  methodVisitor.visitInsn(ARETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
