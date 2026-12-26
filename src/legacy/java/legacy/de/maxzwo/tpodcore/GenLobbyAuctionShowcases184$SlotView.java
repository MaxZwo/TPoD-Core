package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenLobbyAuctionShowcases184$SlotView implements Opcodes {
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
  classWriter.visit(V21, ACC_FINAL | ACC_SUPER, "de/maxzwo/tpodcore/LobbyAuctionShowcases184$SlotView", null, "java/lang/Object", null);
  classWriter.visitSource("LobbyAuctionShowcases184.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/LobbyAuctionShowcases184");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/LobbyAuctionShowcases184$SlotView", "de/maxzwo/tpodcore/LobbyAuctionShowcases184", "SlotView", ACC_PRIVATE | ACC_FINAL | ACC_STATIC);
  fieldVisitor = classWriter.visitField(0, "auctionId", "I", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "itemEntity", "Ljava/lang/Object;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "interaction", "Ljava/lang/Object;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "nameHolo", "Ljava/lang/Object;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "timeHolo", "Ljava/lang/Object;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "priceHolo", "Ljava/lang/Object;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "itemX", "D", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "itemBaseY", "D", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "itemZ", "D", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "index", "I", null, null);
  fieldVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PRIVATE, "<init>", "()V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(30, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
