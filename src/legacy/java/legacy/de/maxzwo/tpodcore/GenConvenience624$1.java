package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenConvenience624$1 implements Opcodes {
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
  classWriter.visit(V17, ACC_SUPER, "de/maxzwo/tpodcore/Convenience624$1", "Ljava/util/ArrayList<Ljava/lang/String;>;", "java/util/ArrayList", null);
  classWriter.visitSource("Convenience624.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/Convenience624");
  classWriter.visitOuterClass("de/maxzwo/tpodcore/Convenience624", "install", "(Lorg/bukkit/plugin/java/JavaPlugin;)V");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/Convenience624$1", null, null, 0);
  fieldVisitor = classWriter.visitField(ACC_FINAL | ACC_SYNTHETIC, "val$name", "Ljava/lang/String;", null, null);
  fieldVisitor.visitEnd();
  fieldVisitor = classWriter.visitField(ACC_FINAL | ACC_SYNTHETIC, "val$cmd", "Lorg/bukkit/command/PluginCommand;", null, null);
  fieldVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(0, "<init>", "(Ljava/lang/String;Lorg/bukkit/command/PluginCommand;)V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(17, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 1);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/Convenience624$1", "val$name", "Ljava/lang/String;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 2);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/Convenience624$1", "val$cmd", "Lorg/bukkit/command/PluginCommand;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/util/ArrayList", "<init>", "()V", false);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitFieldInsn(GETFIELD, "de/maxzwo/tpodcore/Convenience624$1", "val$name", "Ljava/lang/String;");
  methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "de/maxzwo/tpodcore/Convenience624$1", "add", "(Ljava/lang/Object;)Z", false);
  methodVisitor.visitInsn(POP);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitFieldInsn(GETFIELD, "de/maxzwo/tpodcore/Convenience624$1", "val$cmd", "Lorg/bukkit/command/PluginCommand;");
  methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "org/bukkit/command/PluginCommand", "getAliases", "()Ljava/util/List;", false);
  methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "de/maxzwo/tpodcore/Convenience624$1", "addAll", "(Ljava/util/Collection;)Z", false);
  methodVisitor.visitInsn(POP);
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(2, 3);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
