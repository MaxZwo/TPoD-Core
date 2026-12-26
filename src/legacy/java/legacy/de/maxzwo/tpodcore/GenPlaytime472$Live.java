package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenPlaytime472$Live implements Opcodes {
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
  classWriter.visit(V17, ACC_FINAL | ACC_SUPER, "de/maxzwo/tpodcore/Playtime472$Live", null, "java/lang/Object", null);
  classWriter.visitSource("Playtime472.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/Playtime472");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/Playtime472$Data", "de/maxzwo/tpodcore/Playtime472", "Data", ACC_PRIVATE | ACC_FINAL | ACC_STATIC);
  classWriter.visitInnerClass("de/maxzwo/tpodcore/Playtime472$Live", "de/maxzwo/tpodcore/Playtime472", "Live", ACC_PRIVATE | ACC_FINAL | ACC_STATIC);
  fieldVisitor = classWriter.visitField(ACC_FINAL, "player", "Ljava/lang/Object;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_FINAL, "data", "Lde/maxzwo/tpodcore/Playtime472$Data;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_FINAL, "sessionStart", "J", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "last", "J", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "area", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(0, "<init>", "(Ljava/lang/Object;Lde/maxzwo/tpodcore/Playtime472$Data;JJLjava/lang/String;)V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(116, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 1);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/Playtime472$Live", "player", "Ljava/lang/Object;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 2);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/Playtime472$Live", "data", "Lde/maxzwo/tpodcore/Playtime472$Data;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(LLOAD, 3);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/Playtime472$Live", "last", "J");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(LLOAD, 5);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/Playtime472$Live", "sessionStart", "J");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 7);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/Playtime472$Live", "area", "Ljava/lang/String;");
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(3, 8);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
