package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenPlaytime472$Snapshot implements Opcodes {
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
  classWriter.visit(V17, ACC_FINAL | ACC_SUPER, "de/maxzwo/tpodcore/Playtime472$Snapshot", null, "java/lang/Object", null);
  classWriter.visitSource("Playtime472.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/Playtime472");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/Playtime472$Snapshot", "de/maxzwo/tpodcore/Playtime472", "Snapshot", ACC_FINAL | ACC_STATIC);
  fieldVisitor = classWriter.visitField(ACC_FINAL, "total", "J", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_FINAL, "session", "J", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_FINAL, "first", "J", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_FINAL, "areas", "Ljava/util/Map;", "Ljava/util/Map<Ljava/lang/String;Ljava/lang/Long;>;", null);
  fieldVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(0, "<init>", "(JJJLjava/util/Map;)V", "(JJJLjava/util/Map<Ljava/lang/String;Ljava/lang/Long;>;)V", null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(117, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(LLOAD, 1);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/Playtime472$Snapshot", "total", "J");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(LLOAD, 3);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/Playtime472$Snapshot", "session", "J");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(LLOAD, 5);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/Playtime472$Snapshot", "first", "J");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 7);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/Playtime472$Snapshot", "areas", "Ljava/util/Map;");
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(3, 8);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
