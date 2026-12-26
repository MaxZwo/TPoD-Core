package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenTpaSystem168$Handler implements Opcodes {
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
  classWriter.visit(V21, ACC_ABSTRACT | ACC_INTERFACE, "de/maxzwo/tpodcore/TpaSystem168$Handler", null, "java/lang/Object", null);
  classWriter.visitSource("TpaSystem168.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/TpaSystem168");
  annotationVisitor0 = classWriter.visitAnnotation("Ljava/lang/FunctionalInterface;", true);
  annotationVisitor0.visitEnd();
  classWriter.visitInnerClass("de/maxzwo/tpodcore/TpaSystem168$Handler", "de/maxzwo/tpodcore/TpaSystem168", "Handler", ACC_STATIC | ACC_ABSTRACT | ACC_INTERFACE);
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_ABSTRACT, "run", "(Ljava/lang/Object;[Ljava/lang/String;)Z", null, new String[] { "java/lang/Exception" });
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
