package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenSettingsMenu503$Task implements Opcodes {
 private final ClassWriter classWriter=new ClassWriter(0);
 private MethodVisitor methodVisitor;
 private FieldVisitor fieldVisitor;
 private RecordComponentVisitor recordComponentVisitor;
 private AnnotationVisitor annotationVisitor0;
 public byte[] assemble(){
  part0();
  return classWriter.toByteArray();
 }
 private void part0(){
  classWriter.visit(V17, ACC_ABSTRACT | ACC_INTERFACE, "de/maxzwo/tpodcore/SettingsMenu503$Task", null, "java/lang/Object", null);
  classWriter.visitSource("SettingsMenu503.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/SettingsMenu503");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/SettingsMenu503$Task", "de/maxzwo/tpodcore/SettingsMenu503", "Task", ACC_STATIC | ACC_ABSTRACT | ACC_INTERFACE);
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_ABSTRACT, "run", "()V", null, new String[] { "java/lang/Exception" });
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
