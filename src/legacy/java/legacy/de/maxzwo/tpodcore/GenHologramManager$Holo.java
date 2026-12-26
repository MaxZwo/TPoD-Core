package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenHologramManager$Holo implements Opcodes {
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
  classWriter.visit(V21, ACC_FINAL | ACC_SUPER, "de/maxzwo/tpodcore/HologramManager$Holo", null, "java/lang/Object", null);
  classWriter.visitSource("HologramManager.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/HologramManager");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/HologramManager$Holo", "de/maxzwo/tpodcore/HologramManager", "Holo", ACC_PRIVATE | ACC_FINAL | ACC_STATIC);
  fieldVisitor = classWriter.visitField(ACC_FINAL, "name", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_FINAL, "world", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_FINAL, "x", "D", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_FINAL, "y", "D", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_FINAL, "z", "D", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_FINAL, "pages", "Ljava/util/List;", "Ljava/util/List<Ljava/util/List<Ljava/lang/String;>;>;", null);
  fieldVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(0, "<init>", "(Ljava/lang/String;Ljava/lang/String;DDDLjava/util/List;)V", "(Ljava/lang/String;Ljava/lang/String;DDDLjava/util/List<Ljava/util/List<Ljava/lang/String;>;>;)V", null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(208, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 1);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/HologramManager$Holo", "name", "Ljava/lang/String;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 2);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/HologramManager$Holo", "world", "Ljava/lang/String;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(DLOAD, 3);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/HologramManager$Holo", "x", "D");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(DLOAD, 5);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/HologramManager$Holo", "y", "D");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(DLOAD, 7);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/HologramManager$Holo", "z", "D");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 9);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/HologramManager$Holo", "pages", "Ljava/util/List;");
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(3, 10);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
