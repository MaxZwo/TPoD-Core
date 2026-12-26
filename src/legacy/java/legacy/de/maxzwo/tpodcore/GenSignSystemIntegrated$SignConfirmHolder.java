package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenSignSystemIntegrated$SignConfirmHolder implements Opcodes {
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
  classWriter.visit(V21, ACC_FINAL | ACC_SUPER, "de/maxzwo/tpodcore/SignSystemIntegrated$SignConfirmHolder", null, "java/lang/Object", new String[] { "org/bukkit/inventory/InventoryHolder" });
  classWriter.visitSource("SignSystemIntegrated.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/SignSystemIntegrated");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/SignSystemIntegrated$SignConfirmHolder", "de/maxzwo/tpodcore/SignSystemIntegrated", "SignConfirmHolder", ACC_PRIVATE | ACC_FINAL | ACC_STATIC);
  fieldVisitor = classWriter.visitField(ACC_FINAL, "playerId", "Ljava/util/UUID;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_FINAL, "customText", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "inventory", "Lorg/bukkit/inventory/Inventory;", null, null);
  fieldVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(0, "<init>", "(Ljava/util/UUID;Ljava/lang/String;)V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(664, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 1);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/SignSystemIntegrated$SignConfirmHolder", "playerId", "Ljava/util/UUID;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 2);
  label1 = new Label();
  methodVisitor.visitJumpInsn(IFNONNULL, label1);
  methodVisitor.visitLdcInsn("");
  label2 = new Label();
  methodVisitor.visitJumpInsn(GOTO, label2);
  methodVisitor.visitLabel(label1);
  methodVisitor.visitFrame(Opcodes.F_FULL, 3, new Object[] {"de/maxzwo/tpodcore/SignSystemIntegrated$SignConfirmHolder", "java/util/UUID", "java/lang/String"}, 1, new Object[] {"de/maxzwo/tpodcore/SignSystemIntegrated$SignConfirmHolder"});
  methodVisitor.visitVarInsn(ALOAD, 2);
  methodVisitor.visitLabel(label2);
  methodVisitor.visitFrame(Opcodes.F_FULL, 3, new Object[] {"de/maxzwo/tpodcore/SignSystemIntegrated$SignConfirmHolder", "java/util/UUID", "java/lang/String"}, 2, new Object[] {"de/maxzwo/tpodcore/SignSystemIntegrated$SignConfirmHolder", "java/lang/String"});
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/SignSystemIntegrated$SignConfirmHolder", "customText", "Ljava/lang/String;");
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(2, 3);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC, "getInventory", "()Lorg/bukkit/inventory/Inventory;", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(665, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitFieldInsn(GETFIELD, "de/maxzwo/tpodcore/SignSystemIntegrated$SignConfirmHolder", "inventory", "Lorg/bukkit/inventory/Inventory;");
  methodVisitor.visitInsn(ARETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
