package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenPatch270$EventBody implements Opcodes {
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
  classWriter.visit(V21, ACC_ABSTRACT | ACC_INTERFACE, "de/maxzwo/tpodcore/Patch270$EventBody", null, "java/lang/Object", null);
  classWriter.visitSource("Patch270.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/Patch270");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/Patch270$EventBody", "de/maxzwo/tpodcore/Patch270", "EventBody", ACC_PRIVATE | ACC_STATIC | ACC_ABSTRACT | ACC_INTERFACE);
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_ABSTRACT, "run", "(Ljava/lang/Object;)V", null, new String[] { "java/lang/Exception" });
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
