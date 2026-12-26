package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenDiscord640$Bridge implements Opcodes {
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
  classWriter.visit(V17, ACC_ABSTRACT | ACC_INTERFACE, "de/maxzwo/tpodcore/Discord640$Bridge", null, "java/lang/Object", new String[] { "java/lang/AutoCloseable" });
  classWriter.visitSource("Discord640.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/Discord640");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/Discord640$Bridge", "de/maxzwo/tpodcore/Discord640", "Bridge", ACC_STATIC | ACC_ABSTRACT | ACC_INTERFACE);
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_ABSTRACT, "ready", "()Z", null, null);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_ABSTRACT, "linked", "(Ljava/util/UUID;)Ljava/lang/String;", null, null);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_ABSTRACT, "unlink", "(Ljava/util/UUID;)V", null, null);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_ABSTRACT, "refresh", "(Ljava/util/Map;)V", "(Ljava/util/Map<Ljava/util/UUID;Ljava/lang/String;>;)V", null);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC, "linkedPlayers", "()Ljava/util/Set;", "()Ljava/util/Set<Ljava/util/UUID;>;", null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(5, label0);
  methodVisitor.visitMethodInsn(INVOKESTATIC, "java/util/Set", "of", "()Ljava/util/Set;", true);
  methodVisitor.visitInsn(ARETURN);
  methodVisitor.visitMaxs(1, 1);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_ABSTRACT, "close", "()V", null, null);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
