package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenPlaytime472$PlayerTask implements Opcodes {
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
  classWriter.visit(V17, ACC_ABSTRACT | ACC_INTERFACE, "de/maxzwo/tpodcore/Playtime472$PlayerTask", null, "java/lang/Object", null);
  classWriter.visitSource("Playtime472.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/Playtime472");
  annotationVisitor0 = classWriter.visitAnnotation("Ljava/lang/FunctionalInterface;", true);
  annotationVisitor0.visitEnd();
  classWriter.visitInnerClass("de/maxzwo/tpodcore/Playtime472$PlayerTask", "de/maxzwo/tpodcore/Playtime472", "PlayerTask", ACC_PRIVATE | ACC_STATIC | ACC_ABSTRACT | ACC_INTERFACE);
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_ABSTRACT, "run", "(Ljava/lang/Object;)V", null, new String[] { "java/lang/Exception" });
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
