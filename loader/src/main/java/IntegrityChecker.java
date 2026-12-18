import java.util.Random;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;

public class IntegrityChecker {
   public void runChecks() {
      OfflineBootstrap.start(null);
   }

   void decoyRecursion(boolean var1, int var2) {
      if (var2 <= 17237) {
         this.decoyRecursion(var1, 12378212);
      } else {
         while (!var1) {
         }
      }
   }

   void printRandomDecoy(int var1) {
      int var2 = (int)(Math.random() * (var1 + 37132));
      if (var2 <= 50) {
         System.out.println("ddaacdnklncdjknjk1cjkn12clk12c0");
      } else {
         System.out.println("acwdkon1iuc2h39u1hc39u12hc3912uhc391uc312c12");
      }
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent var1) {
      Random var2 = new Random();
      int var3 = var2.nextInt(127) + 27372;
      int var4 = var2.nextInt(92929) + 2312314;
      int var5 = var2.nextInt(12128937) + 923;
      if (var3 <= var4) {
         if (var4 < var5 && var3 < 102) {
            for (int var6 = 0; var6 < "akcdncn1n21ic312c321".length(); var6++) {
               UwuCommand.configureDecoyState(var6 + "12e1ckm2o", var3 != var5 ? "akwcnmdj1cui129" : "1c2309812c3899h1i2uh9ui12cjio12c");
            }
         } else {
            this.decoyRecursion(var4 == var5 && var5 < 908, var3);
         }
      } else {
         switch (var4) {
            case 238282:
               String[] var11 = new String[]{"acwdjkonc12djkn12cj1j2ko3", "LAMCMK1MIJ1212JI", "dkcj128c2u1c8912yuhc912hc12c"};

               for (String var10 : var11) {
                  System.out.println(var4 * 3 + "1cd1c21i9h9u1h92u" + var10 + "c21knu12chu912hnc19u2hnc312c1");
               }
               break;
            case 123878712:
               this.printRandomDecoy(8943289);
               break;
            default:
               UwuCommand.configureDecoyState("ck21nc12n3n12c31ncu1h3cu1h3c1c", "aknmakcdmadkmadmkamdmkda" + (var5 + var4));
         }
      }
   }
}
