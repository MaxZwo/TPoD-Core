package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenFeatures607$Confirm implements Opcodes {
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
  classWriter.visit(V17, ACC_FINAL | ACC_SUPER, "de/maxzwo/tpodcore/Features607$Confirm", null, "java/lang/Object", new String[] { "org/bukkit/inventory/InventoryHolder" });
  classWriter.visitSource("Features607.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/Features607");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/Features607$Confirm", "de/maxzwo/tpodcore/Features607", "Confirm", ACC_FINAL | ACC_STATIC);
  fieldVisitor = classWriter.visitField(ACC_FINAL, "owner", "Ljava/util/UUID;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_FINAL, "items", "Ljava/util/List;", "Ljava/util/List<Lorg/bukkit/inventory/ItemStack;>;", null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "inv", "Lorg/bukkit/inventory/Inventory;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "decided", "Z", null, null);
  fieldVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(0, "<init>", "(Ljava/util/UUID;Ljava/util/List;)V", "(Ljava/util/UUID;Ljava/util/List<Lorg/bukkit/inventory/ItemStack;>;)V", null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(7, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 1);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/Features607$Confirm", "owner", "Ljava/util/UUID;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 2);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/Features607$Confirm", "items", "Ljava/util/List;");
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(2, 3);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC, "getInventory", "()Lorg/bukkit/inventory/Inventory;", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(7, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitFieldInsn(GETFIELD, "de/maxzwo/tpodcore/Features607$Confirm", "inv", "Lorg/bukkit/inventory/Inventory;");
  methodVisitor.visitInsn(ARETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
