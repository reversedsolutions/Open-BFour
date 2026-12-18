package keystrokesmod.module.minigames;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import keystrokesmod.enums.ClientTheme;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.HypixelUtils;
import keystrokesmod.unnamed.ItemUtils;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.RenderUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class MurderMystery extends Module {
   public static ButtonSetting goldESP;
   public static ButtonSetting alertMurderer;
   public static List<Integer> bowPlayers;
   public static List<Integer> murdererIds;
   public static HashSet<String> innocentItemNames;
   public static ButtonSetting highlightBow;
   public static boolean goldEspAlreadyEnabled;
   public static boolean inMurderMystery;
   public static ButtonSetting highlightMurderer;
   public static ButtonSetting highlightInnocent;
   public static ButtonSetting highlightDead;

   void reset() {
      inMurderMystery = false;
      murdererIds.clear();
      bowPlayers.clear();
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent var1) {
      if (var1.entity == mc.thePlayer) {
         this.reset();
      }
   }

   public MurderMystery() {
      super("Murder Mystery", Category.minigames, 0);
      this.addSetting(alertMurderer = new ButtonSetting("Alert murderer", true));
      this.addSetting(highlightMurderer = new ButtonSetting("Highlight murderer", true));
      this.addSetting(highlightBow = new ButtonSetting("Highlight bow", true));
      this.addSetting(highlightInnocent = new ButtonSetting("Highlight innocent", true));
      this.addSetting(highlightDead = new ButtonSetting("Highlight dead", true));
      this.addSetting(goldESP = new ButtonSetting("Gold ESP", true));
   }

   @Override
   public void onUpdate() {
      inMurderMystery = this.isMurderMysteryGame();
      if (inMurderMystery) {
         for (EntityPlayer var2 : mc.theWorld.playerEntities) {
            if (var2 != mc.thePlayer && var2.getHeldItem() != null) {
               Integer var3 = var2.getEntityId();
               if (!murdererIds.contains(var3)) {
                  Item var4 = var2.getHeldItem().getItem();
                  if (!innocentItemNames.contains(ItemUtils.getItemName(var4))) {
                     if ((var4 == Items.bow || var4 == Items.arrow) && !bowPlayers.contains(var3)) {
                        bowPlayers.add(var3);
                     }
                  } else {
                     bowPlayers.remove(var3);
                     murdererIds.add(var3);
                     if (alertMurderer.getValue()) {
                        ClientUtils.sendMessage(
                           "&eAlert: &b" + var2.getName() + " &7is the &cmurderer&7! (&d" + (int)mc.thePlayer.getDistanceToEntity(var2) + "m&7)"
                        );
                        ClientUtils.playDefaultPling();
                     }
                  }
               }
            }
         }
      }
   }

   boolean isMurderMysteryGame() {
      if (HypixelUtils.isHypixel()) {
         List var1 = HypixelUtils.getScoreboardLines();
         if (var1 != null && var1.size() > 3) {
            return ((String)var1.get(3)).contains("Role: ") && ClientUtils.stripColorCodes((String)var1.get(0)).contains("MURDER MYSTERY");
         }
      }

      return false;
   }

   @Override
   public void onDisable() {
      this.reset();
      bowPlayers = null;
      murdererIds = null;
      innocentItemNames = null;
      if (!goldEspAlreadyEnabled) {
         if (ModuleManager.isEnabled(ModuleManager.itemEsp)) {
            ModuleManager.itemEsp.disable();
         }

         goldEspAlreadyEnabled = false;
      }
   }

   void renderEsp(Entity var1, int var2, float var3) {
      RenderUtils.drawEntityESP(var1, 2, var2, var3);
   }

   @Override
   public void onEnable() {
      murdererIds = new ArrayList<>();
      bowPlayers = new ArrayList<>();
      innocentItemNames = new HashSet<>(
         Arrays.asList(
            "iron_sword",
            "stone_sword",
            "iron_shovel",
            "stick",
            "wooden_axe",
            "wooden_sword",
            "deadbush",
            "stone_shovel",
            "blaze_rod",
            "diamond_shovel",
            "quartz",
            "pumpkin_pie",
            "golden_pickaxe",
            "apple",
            "nametag",
            "sponge",
            "carrot_on_a_stick",
            "bone",
            "carrot",
            "golden_carrot",
            "cookie",
            "diamond_axe",
            "double_plant",
            "prismarine_shard",
            "cooked_beef",
            "netherbrick",
            "cooked_chicken",
            "record_blocks",
            "record_ward",
            "record_cat",
            "record_chirp",
            "record_far",
            "record_mall",
            "record_mellohi",
            "record_stal",
            "record_strad",
            "record_ward",
            "record_11",
            "record_13",
            "record_blocks",
            "golden_hoe",
            "golden_sword",
            "diamond_sword",
            "diamond_hoe",
            "shears",
            "fish",
            "dye",
            "boat",
            "speckled_melon",
            "book",
            "sapling"
         )
      );
      if (goldESP.getValue()) {
         goldEspAlreadyEnabled = ModuleManager.isEnabled(ModuleManager.itemEsp);
         if (!goldEspAlreadyEnabled) {
            ModuleManager.itemEsp.enable();
         }
      }
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (inMurderMystery && ClientUtils.isInGame()) {
         for (EntityPlayer var3 : mc.theWorld.playerEntities) {
            if (var3 != mc.thePlayer) {
               int var4 = var3.getEntityId();
               if (highlightMurderer.getValue() && murdererIds.contains(var4)) {
                  this.renderEsp(var3, ClientTheme.FLARE.primaryColor.getRGB(), var1.partialTicks);
               } else if (highlightBow.getValue() && bowPlayers.contains(var4)) {
                  this.renderEsp(var3, ClientTheme.GOLD.primaryColor.getRGB(), var1.partialTicks);
               } else if (highlightDead.getValue() && var3.isPlayerSleeping()) {
                  this.renderEsp(var3, ClientTheme.FLARE.secondaryColor.getRGB(), var1.partialTicks);
               } else if (highlightInnocent.getValue() && (!mc.thePlayer.capabilities.allowFlying || !var3.isInvisible())) {
                  this.renderEsp(var3, ClientTheme.VINE.primaryColor.getRGB(), var1.partialTicks);
               }
            }
         }
      }
   }
}
