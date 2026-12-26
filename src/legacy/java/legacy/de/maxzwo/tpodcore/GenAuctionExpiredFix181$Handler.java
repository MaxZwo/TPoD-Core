package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenAuctionExpiredFix181$Handler implements Opcodes {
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
  classWriter.visit(V21, ACC_ABSTRACT | ACC_INTERFACE, "de/maxzwo/tpodcore/AuctionExpiredFix181$Handler", null, "java/lang/Object", null);
  classWriter.visitSource("AuctionExpiredFix181.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/AuctionExpiredFix181");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/AuctionExpiredFix181$Handler", "de/maxzwo/tpodcore/AuctionExpiredFix181", "Handler", ACC_PRIVATE | ACC_STATIC | ACC_ABSTRACT | ACC_INTERFACE);
  methodVisitor = classWriter.visitMethod(ACC_PUBLIC | ACC_ABSTRACT, "handle", "(Ljava/lang/Object;)V", null, new String[] { "java/lang/Exception" });
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
