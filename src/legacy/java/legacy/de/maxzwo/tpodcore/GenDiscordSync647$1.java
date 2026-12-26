package legacy.de.maxzwo.tpodcore;
import org.objectweb.asm.*;
public final class GenDiscordSync647$1 implements Opcodes {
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
  classWriter.visit(V17, ACC_SUPER, "de/maxzwo/tpodcore/DiscordSync647$1", "Lgithub/scarsz/discordsrv/dependencies/jda/internal/requests/RestActionImpl<Ljava/lang/Void;>;", "github/scarsz/discordsrv/dependencies/jda/internal/requests/RestActionImpl", null);
  classWriter.visitSource("DiscordSync647.java", null);
  classWriter.visitNestHost("de/maxzwo/tpodcore/DiscordSync647");
  classWriter.visitOuterClass("de/maxzwo/tpodcore/DiscordSync647", "order", "(Lde/maxzwo/tpodcore/DiscordBoards646;)V");
  classWriter.visitInnerClass("de/maxzwo/tpodcore/DiscordSync647$1", null, null, 0);
  classWriter.visitInnerClass("github/scarsz/discordsrv/dependencies/jda/internal/requests/Route$CompiledRoute", "github/scarsz/discordsrv/dependencies/jda/internal/requests/Route", "CompiledRoute", ACC_PUBLIC);
  fieldVisitor = classWriter.visitField(ACC_FINAL | ACC_SYNTHETIC, "val$out", "Lcom/google/gson/JsonArray;", null, null);
  fieldVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(0, "<init>", "(Lgithub/scarsz/discordsrv/dependencies/jda/api/JDA;Lgithub/scarsz/discordsrv/dependencies/jda/internal/requests/Route$CompiledRoute;Lcom/google/gson/JsonArray;)V", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(17, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 3);
  methodVisitor.visitFieldInsn(PUTFIELD, "de/maxzwo/tpodcore/DiscordSync647$1", "val$out", "Lcom/google/gson/JsonArray;");
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 1);
  methodVisitor.visitVarInsn(ALOAD, 2);
  methodVisitor.visitMethodInsn(INVOKESPECIAL, "github/scarsz/discordsrv/dependencies/jda/internal/requests/RestActionImpl", "<init>", "(Lgithub/scarsz/discordsrv/dependencies/jda/api/JDA;Lgithub/scarsz/discordsrv/dependencies/jda/internal/requests/Route$CompiledRoute;)V", false);
  methodVisitor.visitInsn(RETURN);
  methodVisitor.visitMaxs(3, 4);
  methodVisitor.visitEnd();
  methodVisitor = classWriter.visitMethod(ACC_PROTECTED, "finalizeData", "()Lgithub/scarsz/discordsrv/dependencies/okhttp3/RequestBody;", null, null);
  methodVisitor.visitCode();
  label0 = new Label();
  methodVisitor.visitLabel(label0);
  methodVisitor.visitLineNumber(18, label0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitVarInsn(ALOAD, 0);
  methodVisitor.visitFieldInsn(GETFIELD, "de/maxzwo/tpodcore/DiscordSync647$1", "val$out", "Lcom/google/gson/JsonArray;");
  methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "com/google/gson/JsonArray", "toString", "()Ljava/lang/String;", false);
  methodVisitor.visitMethodInsn(INVOKESTATIC, "github/scarsz/discordsrv/dependencies/jda/api/utils/data/DataArray", "fromJson", "(Ljava/lang/String;)Lgithub/scarsz/discordsrv/dependencies/jda/api/utils/data/DataArray;", false);
  methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "de/maxzwo/tpodcore/DiscordSync647$1", "getRequestBody", "(Lgithub/scarsz/discordsrv/dependencies/jda/api/utils/data/DataArray;)Lgithub/scarsz/discordsrv/dependencies/okhttp3/RequestBody;", false);
  methodVisitor.visitInsn(ARETURN);
  methodVisitor.visitMaxs(2, 1);
  methodVisitor.visitEnd();
  classWriter.visitEnd();
 }
}
