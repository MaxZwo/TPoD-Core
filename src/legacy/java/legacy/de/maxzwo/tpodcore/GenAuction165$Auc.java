package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenAuction165$Auc implements Opcodes {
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
  classWriter.visit(V21, ACC_FINAL | ACC_SUPER, "de/maxzwo/tpodcore/Auction165$Auc", null, "java/lang/Object", null);
  classWriter.visitSource("Auction165.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/Auction165");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/Auction165$Auc", "de/maxzwo/tpodcore/Auction165", "Auc", ACC_PRIVATE | ACC_FINAL | ACC_STATIC);
  fieldVisitor = classWriter.visitField(0, "id", "I", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "ownerUuid", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "ownerName", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "ownerColor", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "category", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "status", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "buyerUuid", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "buyerName", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "buyerColor", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "price", "J", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "created", "J", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "expires", "J", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "soldAt", "J", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "tax", "J", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "netRevenue", "J", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "payoutAt", "J", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "payoutCollected", "Z", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "item", "Ljava/lang/Object;", null, null);
  fieldVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PRIVATE, "<init>", "()V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(626, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
