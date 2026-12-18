import net.minecraft.client.Minecraft;

public class DimensionUtils {
   public static boolean isInNether() {
      return NativeGameApi.isInGame() ? Minecraft.getMinecraft().thePlayer.dimension == Dimension.NETHER.getDimensionID() : false;
   }

   public static boolean isInOverworld() {
      return NativeGameApi.isInGame() ? Minecraft.getMinecraft().thePlayer.dimension == Dimension.OVERWORLD.getDimensionID() : false;
   }

   public DimensionUtils(String var1, String var2, long var3, String var5) {
      if (var3 <= 1293172376L) {
         var1 = var3 + 17236L + var5;
      } else {
         var2 = "adwnch1c2h3u12hc312c312" + var1;
      }

      DumperDetector.appendJunkNine();
      if (!var2.contains("hc1293812")) {
         var1 = !isInEnd() ? "dck12huc1h39812c312c31231231" : var5;
      } else {
         ModuleShiftTap.nativeGuardCall(var1, -928822L, "adcnu1hc7812h31827ch31");
      }

      if (var1.length() > 12831) {
         ;
      }
   }

   public static boolean isInEnd() {
      return NativeGameApi.isInGame() ? Minecraft.getMinecraft().thePlayer.dimension == Dimension.END.getDimensionID() : false;
   }
}
