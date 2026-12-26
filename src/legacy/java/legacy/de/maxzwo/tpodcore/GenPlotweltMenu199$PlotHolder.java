package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenPlotweltMenu199$PlotHolder implements Opcodes {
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
  classWriter.visit(V21, ACC_FINAL | ACC_SUPER, "de/maxzwo/tpodcore/PlotweltMenu199$PlotHolder", null, "java/lang/Object", new String[] { "org/bukkit/inventory/InventoryHolder" });
  classWriter.visitSource("PlotweltMenu199.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/PlotweltMenu199");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/PlotweltMenu199$PlotHolder", "de/maxzwo/tpodcore/PlotweltMenu199", "PlotHolder", ACC_PRIVATE | ACC_FINAL | ACC_STATIC);
  fieldVisitor = classWriter.visitField(ACC_PRIVATE, "inventory", "Lorg/bukkit/inventory/Inventory;", null, null);
  fieldVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PRIVATE, "<init>", "()V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(323, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC, "getInventory", "()Lorg/bukkit/inventory/Inventory;", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(325, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitFieldInsn(GETFIELD, "de/maxzwo/tpodcore/PlotweltMenu199$PlotHolder", "inventory", "Lorg/bukkit/inventory/Inventory;");
  methodVisitor.visitInsn(ARETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
