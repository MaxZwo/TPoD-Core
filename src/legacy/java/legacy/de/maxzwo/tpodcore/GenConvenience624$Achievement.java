package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenConvenience624$Achievement implements Opcodes {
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
  classWriter.visit(V17, ACC_SUPER, "de/maxzwo/tpodcore/Convenience624$Achievement", null, "java/lang/Object", null);
  classWriter.visitSource("Convenience624.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/Convenience624");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/Convenience624$Achievement", "de/maxzwo/tpodcore/Convenience624", "Achievement", ACC_STATIC);
  fieldVisitor = classWriter.visitField(0, "owner", "Ljava/util/UUID;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "kind", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "expires", "J", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(0, "sent", "Ljava/util/Set;", "Ljava/util/Set<Ljava/util/UUID;>;", null);
  fieldVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(0, "<init>", "(Lorg/bukkit/entity/Player;Ljava/lang/String;)V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(5, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitTypeInsn(NEW, "java/util/HashSet");
  methodVisitor.visitInsn(DUP);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/util/HashSet", "<init>", "()V", false);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/Convenience624$Achievement", "sent", "Ljava/util/Set;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 1);
  methodVisitor.visitMethodInsn(INVOKEINTERFACE, "org/bukkit/entity/Player", "getUniqueId", "()Ljava/util/UUID;", true);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/Convenience624$Achievement", "owner", "Ljava/util/UUID;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 2);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/Convenience624$Achievement", "kind", "Ljava/lang/String;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESTATIC, "java/lang/System", "currentTimeMillis", "()J", false);
  methodVisitor.visitLdcInsn(Long.valueOf(60000L));
  methodVisitor.visitInsn(LADD);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/Convenience624$Achievement", "expires", "J");
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(5, 3);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
