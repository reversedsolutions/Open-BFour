import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemSword;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ModuleMurderMystery extends ModuleBase {
   public static List<EntityPlayer> detectives = new ArrayList<>();
   public static boolean assertionsEnabled = !ModuleMurderMystery.class.desiredAssertionStatus();
   public static BooleanSetting alert;
   public static BooleanSetting searchDetectives;
   public static BooleanSetting announceMurderer;
   public static List<EntityPlayer> murderers = new ArrayList<>();

   void resetLists() {
      murderers.clear();
      detectives.clear();
   }

   public ModuleMurderMystery() {
      super("Murder Mystery", ModuleCategory.minigames);
      this.addSetting(alert = new BooleanSetting("Alert", true));
      this.addSetting(searchDetectives = new BooleanSetting("Search detectives", true));
      this.addSetting(announceMurderer = new BooleanSetting("Announce murderer", false));
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (NativeGameApi.isInGame()) {
         ModulePlayerEsp var2 = (ModulePlayerEsp)RavenClient.moduleManager.getModuleByName("PlayerESP");
         if (!assertionsEnabled && var2 == null) {
            throw new AssertionError();
         }

         if (var2.isEnabled()) {
            var2.disable();
         }

         if (this.isMurderMysteryGame()) {
            for (EntityPlayer var4 : mc.theWorld.playerEntities) {
               if (var4 != mc.thePlayer && !var4.isInvisible() && !ModuleAntiBot.isBot(var4)) {
                  String var5 = "&7[&cALERT&7]";
                  if (var4.getHeldItem() != null && var4.getHeldItem().hasDisplayName()) {
                     Item var6 = var4.getHeldItem().getItem();
                     if (!(var6 instanceof ItemSword) && !(var6 instanceof ItemAxe) && !var4.getHeldItem().getDisplayName().contains("Knife")) {
                        if (var6 instanceof ItemBow && searchDetectives.isEnabled() && !detectives.contains(var4)) {
                           detectives.add(var4);
                           String var10 = "has a bow!";
                           if (alert.isEnabled()) {
                              NativeGameApi.sendChatMessage(var5 + " &e" + var4.getName() + " &3" + var10);
                           }

                           if (announceMurderer.isEnabled()) {
                              mc.thePlayer.sendChatMessage(var4.getName() + " " + var10);
                           }
                        }
                     } else if (!murderers.contains(var4)) {
                        murderers.add(var4);
                        String var7 = "is a murderer!";
                        if (alert.isEnabled()) {
                           String var8 = "note.pling";
                           mc.thePlayer.playSound(var8, 1.0F, 1.0F);
                           NativeGameApi.sendChatMessage(var5 + " &e" + var4.getName() + " &3" + var7);
                        }

                        if (announceMurderer.isEnabled()) {
                           String var11 = MiscUtils.getRandomElement(new String[]{var4.getName() + " " + var7, var4.getName()});
                           mc.thePlayer.sendChatMessage(var11);
                        }
                     }
                  }

                  int var9 = Color.cyan.getRGB();
                  if (!murderers.contains(var4)) {
                     if (detectives.contains(var4)) {
                        var9 = Color.green.getRGB();
                     }
                  } else {
                     var9 = Color.red.getRGB();
                  }

                  RenderUtils.drawEntityEsp(var4, 2, 0.0, 0.0, var9, false);
               }
            }

            return;
         }

         this.resetLists();
      }
   }

   boolean isMurderMysteryGame() {
      if (ClientUtils.isHypixel()) {
         if (mc.thePlayer.getWorldScoreboard() == null || mc.thePlayer.getWorldScoreboard().getObjectiveInDisplaySlot(1) == null) {
            return false;
         }

         String var1 = mc.thePlayer.getWorldScoreboard().getObjectiveInDisplaySlot(1).getDisplayName();
         String var2 = "MYSTERY";
         String var3 = "MURDER";
         if (!var1.contains(var3) && !var1.contains(var2)) {
            return false;
         }

         for (String var5 : ClientUtils.getScoreboardLines()) {
            String var6 = MiscUtils.stripFormattingChars(var5);
            String var7 = "Role:";
            if (var6.contains(var7)) {
               return true;
            }
         }
      }

      return false;
   }
}
