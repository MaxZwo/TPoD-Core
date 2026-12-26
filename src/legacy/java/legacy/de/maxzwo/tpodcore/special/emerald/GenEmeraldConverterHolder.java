package legacy.de.maxzwo.tpodcore.special.emerald;
import org.objectweb.asm.*;
public final class GenEmeraldConverterHolder implements Opcodes {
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
  classWriter.visit(V21, ACC_PUBLIC | ACC_SUPER, "de/maxzwo/tpodcore/special/emerald/EmeraldConverterHolder", null, "java/lang/Object", new String[] { "org/bukkit/inventory/InventoryHolder" });
  classWriter.visitSource("EmeraldConverterHolder.java", null);
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC, "<init>", "()V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(7, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitInsn(RETURN);
  label1 = new Label();
  methodVisitor.visitLabel(label1);
  methodVisitor.visitLocalVariable("this", "Lde/maxzwo/tpodcore/special/emerald/EmeraldConverterHolder;", null, label0, label1, 0);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC, "getInventory", "()Lorg/bukkit/inventory/Inventory;", null, null);
  annotationVisitor0 = methodVisitor.visitAnnotation("Lorg/jetbrains/annotations/NotNull;", false);
  annotationVisitor0.visitEnd();
  annotationVisitor0 = methodVisitor.visitTypeAnnotation(335544320, null, "Lorg/jetbrains/annotations/NotNull;", false);
  annotationVisitor0.visitEnd();
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(11, label0);
  methodVisitor.visitTypeInsn(NEW, "java/lang/UnsupportedOperationException");
  methodVisitor.visitInsn(DUP);
  methodVisitor.visitLdcInsn("Dieses Inventory wird extern verwaltet.");
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/UnsupportedOperationException", "<init>", "(Ljava/lang/String;)V", false);
  methodVisitor.visitInsn(ATHROW);
  label1 = new Label();
  methodVisitor.visitLabel(label1);
  methodVisitor.visitLocalVariable("this", "Lde/maxzwo/tpodcore/special/emerald/EmeraldConverterHolder;", null, label0, label1, 0);
  methodVisitor.visitMaxs(3, 1);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
