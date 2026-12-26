package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenHomes637$Menu implements Opcodes {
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
  classWriter.visit(V17, ACC_SUPER, "de/maxzwo/tpodcore/Homes637$Menu", null, "java/lang/Object", new String[] { "org/bukkit/inventory/InventoryHolder" });
  classWriter.visitSource("Homes637.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/Homes637");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/Homes637$Menu", "de/maxzwo/tpodcore/Homes637", "Menu", ACC_STATIC);
  fieldVisitor = classWriter.visitField(0, "inv", "Lorg/bukkit/inventory/Inventory;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "owner", "Ljava/util/UUID;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "mode", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "id", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "filter", "I", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "page", "I", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "revision", "J", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "decided", "Z", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "actions", "Ljava/util/Map;", "Ljava/util/Map<Ljava/lang/Integer;Ljava/lang/String;>;", null);
  fieldVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(0, "<init>", "()V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(8, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitLdcInsn("");
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/Homes637$Menu", "id", "Ljava/lang/String;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitTypeInsn(NEW, "java/util/HashMap");
  methodVisitor.visitInsn(DUP);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/util/HashMap", "<init>", "()V", false);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/Homes637$Menu", "actions", "Ljava/util/Map;");
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(3, 1);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC, "getInventory", "()Lorg/bukkit/inventory/Inventory;", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(8, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitFieldInsn(GETFIELD, "de/maxzwo/tpodcore/Homes637$Menu", "inv", "Lorg/bukkit/inventory/Inventory;");
  methodVisitor.visitInsn(ARETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
