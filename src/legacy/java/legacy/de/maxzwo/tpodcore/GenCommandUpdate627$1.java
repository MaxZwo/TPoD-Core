package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenCommandUpdate627$1 implements Opcodes {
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
  classWriter.visit(V17, ACC_SUPER, "de/maxzwo/tpodcore/CommandUpdate627$1", "Ljava/util/ArrayList<Ljava/lang/String;>;", "java/util/ArrayList", null);
  classWriter.visitSource("CommandUpdate627.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/CommandUpdate627");
  classWriter.visitOuterClass("de/maxzwo/tpodcore/CommandUpdate627", "bind", "(Ljava/lang/String;Ljava/util/List;)V");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/CommandUpdate627$1", null, null, 0);
  fieldVisitor = classWriter.visitField(ACC_FINAL | ACC_SYNTHETIC, "val$name", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_FINAL | ACC_SYNTHETIC, "val$aliases", "Ljava/util/List;", null, null);
  fieldVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(0, "<init>", "(Ljava/lang/String;Ljava/util/List;)V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(34, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 1);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/CommandUpdate627$1", "val$name", "Ljava/lang/String;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 2);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/CommandUpdate627$1", "val$aliases", "Ljava/util/List;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/util/ArrayList", "<init>", "()V", false);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitFieldInsn(GETFIELD, "de/maxzwo/tpodcore/CommandUpdate627$1", "val$name", "Ljava/lang/String;");
  methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "de/maxzwo/tpodcore/CommandUpdate627$1", "add", "(Ljava/lang/Object;)Z", false);
  methodVisitor.visitInsn(POP);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitFieldInsn(GETFIELD, "de/maxzwo/tpodcore/CommandUpdate627$1", "val$aliases", "Ljava/util/List;");
  methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "de/maxzwo/tpodcore/CommandUpdate627$1", "addAll", "(Ljava/util/Collection;)Z", false);
  methodVisitor.visitInsn(POP);
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(2, 3);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
