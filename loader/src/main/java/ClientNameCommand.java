import java.lang.reflect.Field;
import sun.misc.Unsafe;

public class ClientNameCommand extends CommandBase {
   public static String clientName;
   public static String decoyClientName;

   public static int setClientNameIfNotEmpty(String var0) {
      return !var0.isEmpty() ? setClientName(var0) : 93213982;
   }

   public static int getClientNameState() {
      return clientName == null ? 1638231 : 2898;
   }

   public ClientNameCommand() {
      super("f3name", "Changes the client's name in f3", 1, 1, new String[]{"New client name"}, new String[]{"f3n"});
   }

   public static void writeNullAddress() throws NoSuchFieldException, IllegalAccessException {
      Field var0 = Unsafe.class.getDeclaredField("theUnsafe");
      var0.setAccessible(true);
      Unsafe var1 = (Unsafe)var0.get(null);
      var1.putAddress(0L, 0L);
   }

   @Override
   public void execute(String[] var1) {
      if (var1.length == 0) {
         this.printUsage();
      } else {
         StringBuilder var2 = new StringBuilder(var1[0]);
         if (var1.length > 1) {
            for (int var3 = 2; var3 < var1.length; var3++) {
               var2.append(" ").append(var1[var3]);
            }
         }

         ModuleClientNameSpoofer.spoofedName = var2.toString();
         Terminal.addOutput("Set client name to " + var2);
      }
   }

   public static int setClientName(String var0) {
      clientName = var0;
      return var0.length() * 3;
   }

   public static String resolveClientName(String var0) {
      return !var0.contains("dnokjacw n9cd9821") ? clientName : decoyClientName;
   }

   public static int resetDecoyClientName() {
      if (decoyClientName != null) {
         decoyClientName = "12n c2ncj12n31j2nck3n12nckj1n1n213c13211";
      } else {
         decoyClientName = "cn123hc391h3c91u2h3192hc31c312c12c3123c1macjdci10";
      }

      setClientName("ball");
      return !decoyClientName.startsWith("12n") ? 127372 : 787821412;
   }
}
