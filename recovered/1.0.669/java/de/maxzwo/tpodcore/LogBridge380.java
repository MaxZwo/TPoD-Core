package de.maxzwo.tpodcore;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class LogBridge380 {
   private static final Logger LOG = Logger.getLogger("TPoD-Core");
   public static final PrintStream OUT = new PrintStream(new LogBridge380.LoggerStream(Level.INFO), true);
   public static final PrintStream ERR = new PrintStream(new LogBridge380.LoggerStream(Level.WARNING), true);

   private LogBridge380() {
   }

   private static final class LoggerStream extends OutputStream {
      private final Level level;
      private final StringBuilder buf = new StringBuilder();

      LoggerStream(Level var1) {
         this.level = var1;
      }

      @Override
      public synchronized void write(int var1) {
         if (var1 == 10) {
            this.flushLine();
         } else if (var1 != 13) {
            this.buf.append((char)var1);
         }
      }

      @Override
      public synchronized void flush() {
         this.flushLine();
      }

      private void flushLine() {
         if (this.buf.length() > 0) {
            LogBridge380.LOG.log(this.level, this.buf.toString());
            this.buf.setLength(0);
         }
      }
   }
}
