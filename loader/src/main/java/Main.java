import fi.iki.elonen.NanoHTTPD;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class Main extends NanoHTTPD {
   int ran = 0;

   public Main() throws IOException {
      super(1337);
      this.start(5000, false);
      System.out.println("\n[t.me/PlutoSolutions] raven server emulator started on localhost:1337 \n");
   }

   private static void loadNativeLibrary(String var0) throws Exception {
      File var1 = File.createTempFile("ravenhook", ".dll");
      var1.deleteOnExit();

      try (
         InputStream var2 = Main.class.getClassLoader().getResourceAsStream(var0);
         FileOutputStream var4 = new FileOutputStream(var1);
      ) {
         if (var2 == null) {
            throw new IllegalArgumentException("Cannot find DLL: " + var0);
         }

         byte[] var6 = new byte[1024];

         int var7;
         while ((var7 = var2.read(var6)) != -1) {
            var4.write(var6, 0, var7);
         }
      }

      System.load(var1.getAbsolutePath());
   }

   public static void main() {
      // Offline build: ravenhook.dll (the old JVMTI agent) is intentionally not
      // loaded. It crashes on newer Java 8 builds while hooking jvm.dll, and the
      // offline build no longer needs its URL/Cipher/RuntimeImpl patches.
   }

   public static byte[] toByteArray(InputStream var0) {
      try {
         ByteArrayOutputStream var1 = new ByteArrayOutputStream();
         byte[] var2 = new byte[1024];

         int var3;
         while ((var3 = var0.read(var2, 0, var2.length)) != -1) {
            var1.write(var2, 0, var3);
         }

         return var1.toByteArray();
      } catch (IOException var4) {
         throw new RuntimeException(var4);
      }
   }

   @Override
   public NanoHTTPD.Response serve(NanoHTTPD.IHTTPSession var1) {
      this.ran++;
      System.out.println(var1.getMethod() + " " + var1.getUri());
      if (this.ran == 1) {
         return newFixedLengthResponse("https://daikirai.xyz/raven/_?uuid=%uuid");
      }

      if (this.ran == 2) {
         try {
            InputStream var6 = Main.class.getClassLoader().getResourceAsStream("raven_dump.jar");
            byte[] var3 = toByteArray(var6);
            NanoHTTPD.Response var4 = newFixedLengthResponse(
               NanoHTTPD.Response.Status.OK, "application/octet-stream", new ByteArrayInputStream(var3), var3.length
            );
            var4.addHeader("Content-Disposition", "attachment; filename=\"raven.jar\"");
            var4.addHeader("Date", "Sat, 02 Nov 2024 02:12:18 GMT");
            System.out.println("serving jar");
            return var4;
         } catch (Exception var5) {
            var5.printStackTrace();
            return newFixedLengthResponse(NanoHTTPD.Response.Status.NOT_FOUND, "text/plain", "ERROR");
         }
      } else if (this.ran == 3) {
         NanoHTTPD.Response var2 = newFixedLengthResponse(new String("UGx1dG9Tb2x1dGlvbnM="));
         var2.addHeader("Date", "Sat, 02 Nov 2024 00:12:52 GMT");
         return var2;
      } else {
         return newFixedLengthResponse("ayy nigga this a cracked ver of raven b4 by t.me/PlutoSolutions so dis assistant sh dont work");
      }
   }

   private static void lambda$main$0() {
      try {
         new Main();
      } catch (IOException var1) {
         throw new RuntimeException(var1);
      }
   }
}
