package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenAuctionSearchRunnable implements Opcodes {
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
  classWriter.visit(V17, ACC_FINAL | ACC_SUPER, "de/maxzwo/tpodcore/AuctionSearchRunnable", null, "java/lang/Object", new String[] { "java/lang/Runnable" });
  fieldVisitor = classWriter.visitField(ACC_PRIVATE | ACC_FINAL, "module", "Lde/maxzwo/tpodcore/AuctionModule;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_PRIVATE | ACC_FINAL, "player", "Lorg/bukkit/entity/Player;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_PRIVATE | ACC_FINAL, "query", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC, "<init>", "(Lde/maxzwo/tpodcore/AuctionModule;Lorg/bukkit/entity/Player;Ljava/lang/String;)V", null, null);
  methodVisitor.visitCode();
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 1);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/AuctionSearchRunnable", "module", "Lde/maxzwo/tpodcore/AuctionModule;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 2);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/AuctionSearchRunnable", "player", "Lorg/bukkit/entity/Player;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 3);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/AuctionSearchRunnable", "query", "Ljava/lang/String;");
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(2, 4);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC, "run", "()V", null, null);
  methodVisitor.visitCode();
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitFieldInsn(GETFIELD, "de/maxzwo/tpodcore/AuctionSearchRunnable", "query", "Ljava/lang/String;");
  methodVisitor.visitLdcInsn("abbruch");
  methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "java/lang/String", "equalsIgnoreCase", "(Ljava/lang/String;)Z", false);
  label0 = new Label();
  methodVisitor.visitJumpInsn(IFEQ, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitFieldInsn(GETFIELD, "de/maxzwo/tpodcore/AuctionSearchRunnable", "module", "Lde/maxzwo/tpodcore/AuctionModule;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitFieldInsn(GETFIELD, "de/maxzwo/tpodcore/AuctionSearchRunnable", "player", "Lorg/bukkit/entity/Player;");
  methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "de/maxzwo/tpodcore/AuctionModule", "cancelSearch", "(Lorg/bukkit/entity/Player;)V", false);
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitLabel(label0);
  methodVisitor.visitFrame(Opcodes.F_SAME, 0, null, 0, null);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitFieldInsn(GETFIELD, "de/maxzwo/tpodcore/AuctionSearchRunnable", "module", "Lde/maxzwo/tpodcore/AuctionModule;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitFieldInsn(GETFIELD, "de/maxzwo/tpodcore/AuctionSearchRunnable", "player", "Lorg/bukkit/entity/Player;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitFieldInsn(GETFIELD, "de/maxzwo/tpodcore/AuctionSearchRunnable", "query", "Ljava/lang/String;");
  methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "de/maxzwo/tpodcore/AuctionModule", "openSearch", "(Lorg/bukkit/entity/Player;Ljava/lang/String;)V", false);
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(3, 1);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
