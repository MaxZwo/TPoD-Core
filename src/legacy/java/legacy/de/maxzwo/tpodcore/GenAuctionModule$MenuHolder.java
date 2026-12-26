package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenAuctionModule$MenuHolder implements Opcodes {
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
  classWriter.visit(V21, ACC_FINAL | ACC_SUPER, "de/maxzwo/tpodcore/AuctionModule$MenuHolder", null, "java/lang/Object", new String[] { "org/bukkit/inventory/InventoryHolder" });
  classWriter.visitSource("AuctionModule.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/AuctionModule");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/AuctionModule$MenuHolder", "de/maxzwo/tpodcore/AuctionModule", "MenuHolder", ACC_PRIVATE | ACC_FINAL | ACC_STATIC);
  fieldVisitor = classWriter.visitField(ACC_FINAL, "id", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_FINAL, "state", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "inventory", "Lorg/bukkit/inventory/Inventory;", null, null);
  fieldVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(0, "<init>", "(Ljava/lang/String;Ljava/lang/String;)V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(318, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 1);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/AuctionModule$MenuHolder", "id", "Ljava/lang/String;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 2);
  label1 = new Label();
  methodVisitor.visitJumpInsn(IFNONNULL, label1);
  methodVisitor.visitLdcInsn("");
  label2 = new Label();
  methodVisitor.visitJumpInsn(GOTO, label2);
  methodVisitor.visitLabel(label1);
  methodVisitor.visitFrame(Opcodes.F_FULL, 3, new Object[] {"de/maxzwo/tpodcore/AuctionModule$MenuHolder", "java/lang/String", "java/lang/String"}, 1, new Object[] {"de/maxzwo/tpodcore/AuctionModule$MenuHolder"});
  methodVisitor.visitVarInsn(ALOAD, 2);
  methodVisitor.visitLabel(label2);
  methodVisitor.visitFrame(Opcodes.F_FULL, 3, new Object[] {"de/maxzwo/tpodcore/AuctionModule$MenuHolder", "java/lang/String", "java/lang/String"}, 2, new Object[] {"de/maxzwo/tpodcore/AuctionModule$MenuHolder", "java/lang/String"});
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/AuctionModule$MenuHolder", "state", "Ljava/lang/String;");
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(2, 3);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC, "getInventory", "()Lorg/bukkit/inventory/Inventory;", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(319, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitFieldInsn(GETFIELD, "de/maxzwo/tpodcore/AuctionModule$MenuHolder", "inventory", "Lorg/bukkit/inventory/Inventory;");
  methodVisitor.visitInsn(ARETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
