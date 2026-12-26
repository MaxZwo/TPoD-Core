package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenVoteMenus549$Action implements Opcodes {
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
  classWriter.visit(V17, ACC_ABSTRACT | ACC_INTERFACE, "de/maxzwo/tpodcore/VoteMenus549$Action", null, "java/lang/Object", null);
  classWriter.visitSource("VoteMenus549.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/VoteMenus549");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/VoteMenus549$Action", "de/maxzwo/tpodcore/VoteMenus549", "Action", ACC_STATIC | ACC_ABSTRACT | ACC_INTERFACE);
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_ABSTRACT, "run", "()V", null, new String[] { "java/lang/Exception" });
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
