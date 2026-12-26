package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenLuxurySystems582$DrillMenu implements Opcodes {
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
  classWriter.visit(V17, ACC_SUPER, "de/maxzwo/tpodcore/LuxurySystems582$DrillMenu", null, "java/lang/Object", new String[] { "org/bukkit/inventory/InventoryHolder" });
  classWriter.visitSource("LuxurySystems582.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/LuxurySystems582");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/LuxurySystems582$DrillMenu", "de/maxzwo/tpodcore/LuxurySystems582", "DrillMenu", ACC_STATIC);
  fieldVisitor = classWriter.visitField(0, "inv", "Lorg/bukkit/inventory/Inventory;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_FINAL, "player", "Ljava/util/UUID;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_FINAL, "slot", "I", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "token", "Lorg/bukkit/inventory/ItemStack;", null, null);
  fieldVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(0, "<init>", "(Lorg/bukkit/entity/Player;)V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(35, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 1);
  methodVisitor.visitMethodInsn(INVOKEINTERFACE, "org/bukkit/entity/Player", "getUniqueId", "()Ljava/util/UUID;", true);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/LuxurySystems582$DrillMenu", "player", "Ljava/util/UUID;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 1);
  methodVisitor.visitMethodInsn(INVOKEINTERFACE, "org/bukkit/entity/Player", "getInventory", "()Lorg/bukkit/inventory/PlayerInventory;", true);
  methodVisitor.visitMethodInsn(INVOKEINTERFACE, "org/bukkit/inventory/PlayerInventory", "getHeldItemSlot", "()I", true);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/LuxurySystems582$DrillMenu", "slot", "I");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 1);
  methodVisitor.visitMethodInsn(INVOKEINTERFACE, "org/bukkit/entity/Player", "getInventory", "()Lorg/bukkit/inventory/PlayerInventory;", true);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitFieldInsn(GETFIELD, "de/maxzwo/tpodcore/LuxurySystems582$DrillMenu", "slot", "I");
  methodVisitor.visitMethodInsn(INVOKEINTERFACE, "org/bukkit/inventory/PlayerInventory", "getItem", "(I)Lorg/bukkit/inventory/ItemStack;", true);
  methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "org/bukkit/inventory/ItemStack", "clone", "()Lorg/bukkit/inventory/ItemStack;", false);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/LuxurySystems582$DrillMenu", "token", "Lorg/bukkit/inventory/ItemStack;");
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(3, 2);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC, "getInventory", "()Lorg/bukkit/inventory/Inventory;", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(35, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitFieldInsn(GETFIELD, "de/maxzwo/tpodcore/LuxurySystems582$DrillMenu", "inv", "Lorg/bukkit/inventory/Inventory;");
  methodVisitor.visitInsn(ARETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
