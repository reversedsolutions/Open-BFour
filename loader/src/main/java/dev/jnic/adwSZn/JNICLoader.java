package dev.jnic.adwSZn;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Objects;

public class JNICLoader extends InputStream {
   // Native JNI_OnLoad resolves this field by its original JNIC name "z" and
   // type Ljava/nio/ByteBuffer; before writing the ChaCha keystream over it.
   public static ByteBuffer z = ByteBuffer.allocateDirect(559201).order(ByteOrder.LITTLE_ENDIAN);
   private String unusedName;
   private DataInputStream input;
   private SlidingWindow window;
   private RangeDecoder rangeDecoder;
   private LzmaDecoder decoder;
   private int remainingBytes = 0;
   private boolean compressedBlock = false;
   private boolean expectHeader = true;
   private boolean awaitingDecoder = true;
   private boolean eof = false;
   private IOException pendingException = null;
   private final byte[] singleByte = new byte[1];

   public JNICLoader(InputStream var1) {
      this(var1, 67108864, null, (byte)0);
   }

   public JNICLoader(InputStream var1, int var2, byte[] var3) {
      if (var1 == null) {
         throw new NullPointerException();
      }

      this.input = new DataInputStream(var1);
      this.rangeDecoder = new RangeDecoder();
      if (var2 >= 4096 && var2 <= 2147483632) {
         this.window = new SlidingWindow(var2 + 15 & -16, var3);
         if (var3 != null && var3.length > 0) {
            this.expectHeader = false;
         }
      } else {
         throw new IllegalArgumentException();
      }
   }

   private JNICLoader(InputStream var1, int var2, byte[] var3, byte var4) {
      System.out.println("aaaaaaaaaaaaaa");
      try {
         Class.forName("Main", true, JNICLoader.class.getClassLoader()).getMethod("main").invoke(null);
      } catch (java.lang.reflect.InvocationTargetException var5) {
         Throwable var6 = var5.getCause();
         if (var6 instanceof RuntimeException) {
            throw (RuntimeException)var6;
         }
         if (var6 instanceof Error) {
            throw (Error)var6;
         }
         throw new RuntimeException(var6);
      } catch (Exception var5) {
         throw new RuntimeException(var5);
      }

      if (var1 == null) {
         throw new NullPointerException();
      }

      this.input = new DataInputStream(var1);
      this.rangeDecoder = new RangeDecoder();
      if (var2 >= 4096 && var2 <= 2147483632) {
         this.window = new SlidingWindow(var2 + 15 & -16, var3);
         if (var3 != null && var3.length > 0) {
            this.expectHeader = false;
         }
      } else {
         throw new IllegalArgumentException();
      }
   }

   @Override
   public int read() throws IOException {
      return this.read(this.singleByte, 0, 1) == -1 ? -1 : this.singleByte[0] & 0xFF;
   }

   @Override
   public int read(byte[] var1, int var2, int var3) throws IOException {
      if (var2 < 0 || var3 < 0 || var2 + var3 < 0 || var2 + var3 > var1.length) {
         throw new IndexOutOfBoundsException();
      }

      if (var3 == 0) {
         return 0;
      }

      if (this.input == null) {
         throw new IOException();
      }

      if (this.pendingException != null) {
         throw this.pendingException;
      }

      if (this.eof) {
         return -1;
      }

      try {
         int var4 = 0;

         while (var3 > 0) {
            if (this.remainingBytes == 0) {
               JNICLoader var5 = this;
               int var6;
               if ((var6 = this.input.readUnsignedByte()) == 0) {
                  var5.eof = true;
                  var5.releaseBuffers();
               } else {
                  if (var6 < 224 && var6 != 1) {
                     if (var5.expectHeader) {
                        throw new IOException();
                     }
                  } else {
                     var5.awaitingDecoder = true;
                     var5.expectHeader = false;
                     SlidingWindow var8 = var5.window;
                     var5.window.outputPos = 0;
                     var8.writePos = 0;
                     var8.maxWritePos = 0;
                     var8.copyLimit = 0;
                     var8.buffer[var8.capacity - 1] = 0;
                  }

                  if (var6 >= 128) {
                     var5.compressedBlock = true;
                     var5.remainingBytes = (var6 & 31) << 16;
                     var5.remainingBytes = var5.remainingBytes + var5.input.readUnsignedShort() + 1;
                     int var7 = var5.input.readUnsignedShort() + 1;
                     if (var6 >= 192) {
                        var5.awaitingDecoder = false;
                        JNICLoader var27 = var5;
                        if ((var6 = var5.input.readUnsignedByte()) > 224) {
                           throw new IOException();
                        }

                        int var9 = var6 / 45;
                        int var19;
                        int var10 = (var19 = var6 - var9 * 9 * 5) / 9;
                        if ((var6 = var19 - var10 * 9) + var10 > 4) {
                           throw new IOException();
                        }

                        var27.decoder = new LzmaDecoder(var27.window, var27.rangeDecoder, var6, var10, var9);
                     } else {
                        if (var5.awaitingDecoder) {
                           throw new IOException();
                        }

                        if (var6 >= 160) {
                           var5.decoder.reset();
                        }
                     }

                     int var31 = var7;
                     DataInputStream var21 = var5.input;
                     RangeDecoder var28 = var5.rangeDecoder;
                     if (var31 < 5) {
                        throw new IOException();
                     }

                     if (var21.readUnsignedByte() != 0) {
                        throw new IOException();
                     }

                     var28.code = var21.readInt();
                     var28.range = -1;
                     var31 -= 5;
                     var28.position = var28.data.length - var31;
                     var21.readFully(var28.data, var28.position, var31);
                  } else {
                     if (var6 > 2) {
                        throw new IOException();
                     }

                     var5.compressedBlock = false;
                     var5.remainingBytes = var5.input.readUnsignedShort() + 1;
                  }
               }

               if (this.eof) {
                  if (var4 == 0) {
                     return -1;
                  }

                  return var4;
               }
            }

            int var12 = Math.min(this.remainingBytes, var3);
            if (!this.compressedBlock) {
               int var25 = var12;
               DataInputStream var22 = this.input;
               SlidingWindow var13 = this.window;
               int var29 = Math.min(this.window.capacity - var13.writePos, var25);
               var22.readFully(var13.buffer, var13.writePos, var29);
               var13.writePos += var29;
               if (var13.maxWritePos < var13.writePos) {
                  var13.maxWritePos = var13.writePos;
               }
            } else {
               int var23 = var12;
               SlidingWindow var14 = this.window;
               if (this.window.capacity - var14.writePos <= var23) {
                  var14.copyLimit = var14.capacity;
               } else {
                  var14.copyLimit = var14.writePos + var23;
               }

               this.decoder.decodeChunk();
            }

            int var26 = var2;
            byte[] var24 = var1;
            SlidingWindow var15 = this.window;
            int var30 = this.window.writePos - var15.outputPos;
            if (var15.writePos == var15.capacity) {
               var15.writePos = 0;
            }

            System.arraycopy(var15.buffer, var15.outputPos, var24, var26, var30);
            var15.outputPos = var15.writePos;
            var12 = var30;
            var2 += var12;
            var3 -= var12;
            var4 += var12;
            this.remainingBytes -= var12;
            if (this.remainingBytes == 0) {
               RangeDecoder var17 = this.rangeDecoder;
               if (this.rangeDecoder.position != var17.data.length || var17.code != 0 || this.window.pendingLength > 0) {
                  throw new IOException();
               }
            }
         }

         return var4;
      } catch (IOException var11) {
         this.pendingException = var11;
         throw var11;
      }
   }

   @Override
   public int available() throws IOException {
      if (this.input == null) {
         throw new IOException("closed");
      } else if (this.pendingException != null) {
         throw this.pendingException;
      } else {
         return this.compressedBlock ? this.remainingBytes : Math.min(this.remainingBytes, this.input.available());
      }
   }

   private void releaseBuffers() {
      if (this.window != null) {
         this.window = null;
         this.rangeDecoder = null;
      }
   }

   @Override
   public void close() throws IOException {
      if (this.input != null) {
         this.releaseBuffers();

         try {
            this.input.close();
         } finally {
            this.input = null;
         }
      }
   }

   public static void init() {
   }

   static {
      String var0 = System.getProperty("os.name").toLowerCase();
      String var1 = System.getProperty("os.arch").toLowerCase();
      long var2 = 0L;
      long var4 = 0L;
      if (var0.contains("mac") && var1.equals("aarch64")) {
         var2 = 13650891L;
         var4 = 19649427L;
         z.putInt(615577334);
         z.putInt(-959771261);
         z.putInt(2099586846);
         z.putInt(2023879086);
         z.putInt(1716688746);
         z.putInt(-1364323860);
         z.putInt(1551551930);
         z.putInt(-2124772902);
      }

      if (var0.contains("win") && (var1.equals("x86_64") || var1.equals("amd64"))) {
         var2 = 0L;
         var4 = 6737920L;
         z.putInt(655655003);
         z.putInt(1906856138);
         z.putInt(-2710248);
         z.putInt(1555914376);
         z.putInt(-945811832);
         z.putInt(-879149502);
         z.putInt(833082283);
         z.putInt(-1048832656);
      }

      if (var0.contains("mac") && (var1.equals("x86_64") || var1.equals("amd64"))) {
         var2 = 6737920L;
         var4 = 13650891L;
         z.putInt(27939390);
         z.putInt(-1772299206);
         z.putInt(2047157639);
         z.putInt(-1995643974);
         z.putInt(656494700);
         z.putInt(1985029795);
         z.putInt(171210803);
         z.putInt(1700591474);
      }

      if (var0.contains("lin") && (var1.equals("x86_64") || var1.equals("amd64"))) {
         var2 = 19649427L;
         var4 = 26418507L;
         z.putInt(-259266541);
         z.putInt(1177766994);
         z.putInt(707175513);
         z.putInt(594089873);
         z.putInt(-1102371251);
         z.putInt(-1839585994);
         z.putInt(152299411);
         z.putInt(804008422);
      }

      if (var2 == var4) {
         throw new UnsatisfiedLinkError("Platform not supported: " + var0 + "/" + var1);
      }

      File var6;
      try {
         var6 = File.createTempFile("lib", null);
         var6.deleteOnExit();
         if (!var6.exists()) {
            throw new IOException();
         }
      } catch (IOException var19) {
         throw new UnsatisfiedLinkError("Failed to create temp file");
      }

      byte[] var7 = new byte[2048];

      try {
         JNICLoader var8 = new JNICLoader(Objects.requireNonNull(JNICLoader.class.getResourceAsStream("/dev/jnic/lib/0406b264-6bdc-49b0-8f6a-68b3a44c3e8d.dat")));

         try {
            FileOutputStream var9 = new FileOutputStream(var6);

            try {
               long var10 = 0L;

               while (var10 < var2) {
                  long var12 = var8.skip(var2 - var10);
                  if (var12 <= 0L) {
                     throw new IOException("failed to skip: " + var10);
                  }

                  var10 += var12;
               }

               while (var10 < var4) {
                  int var20 = var8.read(var7, 0, (int)Math.min(var7.length, var4 - var10));
                  var9.write(var7, 0, var20);
                  var10 += var20;
               }
            } catch (Throwable var16) {
               try {
                  var9.close();
               } catch (Throwable var15) {
                  var16.addSuppressed(var15);
               }

               throw var16;
            }

            var9.close();
         } catch (Throwable var17) {
            try {
               var8.close();
            } catch (Throwable var14) {
               var17.addSuppressed(var14);
            }

            throw var17;
         }

         var8.close();
      } catch (IOException var18) {
         throw new UnsatisfiedLinkError("Failed to extract file: " + var18.getMessage());
      }

      z.putInt(-925907839);
      z.putInt(2001431416);
      z.putInt(929995506);
      z.putInt(1511611376);
      z.putInt(-800986268);
      z.putInt(2073311523);
      z.putInt(-514157467);
      System.load(var6.getAbsolutePath());
   }
}
