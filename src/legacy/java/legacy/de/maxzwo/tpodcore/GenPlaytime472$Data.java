package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenPlaytime472$Data implements Opcodes {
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
  classWriter.visit(V17, ACC_FINAL | ACC_SUPER, "de/maxzwo/tpodcore/Playtime472$Data", null, "java/lang/Object", null);
  classWriter.visitSource("Playtime472.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/Playtime472");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/Playtime472$Data", "de/maxzwo/tpodcore/Playtime472", "Data", ACC_PRIVATE | ACC_FINAL | ACC_STATIC);
  fieldVisitor = classWriter.visitField(ACC_FINAL, "id", "Ljava/util/UUID;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "total", "J", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "first", "J", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "dirty", "Z", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_FINAL, "areas", "Ljava/util/Map;", "Ljava/util/Map<Ljava/lang/String;Ljava/lang/Long;>;", null);
  fieldVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(0, "<init>", "(Ljava/util/UUID;)V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(115, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitTypeInsn(NEW, "java/util/LinkedHashMap");
  methodVisitor.visitInsn(DUP);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/util/LinkedHashMap", "<init>", "()V", false);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/Playtime472$Data", "areas", "Ljava/util/Map;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 1);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/Playtime472$Data", "id", "Ljava/util/UUID;");
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(3, 2);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
