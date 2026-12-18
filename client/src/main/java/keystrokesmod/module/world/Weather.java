package keystrokesmod.module.world;

import java.util.HashMap;
import java.util.List;
import java.util.Set;
import keystrokesmod.enums.ReflectField;
import keystrokesmod.enums.WeatherLightningMode;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.ReflectionManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.network.play.server.S03PacketTimeUpdate;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.storage.WorldInfo;

public class Weather extends Module {
   public static long savedWorldTime = -9L;
   public static long savedRaining = -1L;
   public static WeatherLightningMode lightningMode = WeatherLightningMode.Disabled;
   public static SliderSetting time;
   public static SliderSetting lightning;
   public static ButtonSetting rain;
   public static long lastThunderSound;

   void updateTime() {
      if (this.isEnabled() && time.isModified()) {
         if (savedWorldTime == -9L) {
            savedWorldTime = mc.theWorld.getWorldTime();
         }

         mc.theWorld.setWorldTime((long)(-1000.0 * (16.0 + time.getValue())));
      } else if (savedWorldTime != -9L) {
         mc.theWorld.setWorldTime(savedWorldTime);
         savedWorldTime = -9L;
      }
   }

   void updateRain() {
      if (this.isEnabled() && rain.getValue()) {
         if (savedRaining == -1L) {
            savedRaining = !mc.theWorld.isRaining() ? 0L : 1L;
         }

         this.getWorldInfo().setRaining(true);
      } else if (savedRaining != -1L) {
         this.getWorldInfo().setRaining(savedRaining == 1L);
         savedRaining = -1L;
      }
   }

   BlockPos findLightningTarget(BlockPos var1) {
      BlockPos var2 = mc.theWorld.getPrecipitationHeight(var1);
      AxisAlignedBB var3 = new AxisAlignedBB(var2, new BlockPos(var2.getX(), mc.theWorld.getHeight(), var2.getZ())).expand(3.0, 3.0, 3.0);
      List var4 = mc.theWorld.getEntitiesWithinAABB(EntityLivingBase.class, var3, Weather::isLightningCandidate);
      return var4.isEmpty() ? var2 : ((EntityLivingBase)var4.get(ClientUtils.getRandom().nextInt(var4.size()))).getPosition();
   }

   static boolean isLightningCandidate(EntityLivingBase var0) {
      return var0 != null && var0.isEntityAlive() && mc.theWorld.canSeeSky(var0.getPosition());
   }

   @Override
   public void onDisable() {
      this.updateTime();
      this.updateRain();
   }

   @Override
   public void onUpdate() {
      this.updateTime();
      this.updateRain();
      this.spawnLightning();
   }

   public static boolean shouldCancelTimeUpdate(S03PacketTimeUpdate var0) {
      if (!time.isModified()) {
         return false;
      }

      savedWorldTime = var0.getWorldTime();
      return true;
   }

   void spawnLightning() {
      if (lightning.isModified() && !mc.isGamePaused()) {
         try {
            long var1 = System.currentTimeMillis();

            for (ChunkCoordIntPair var5 : (Set<ChunkCoordIntPair>)ReflectField.activeChunkSet.get().get(mc.theWorld)) {
               if (lightningMode.shouldStrike()) {
                  int var6 = var5.chunkXPos * 16;
                  int var7 = var5.chunkZPos * 16;
                  int var8 = (Integer)ReflectField.updateLCG.get().get(mc.theWorld);
                  var8 = var8 * 3 + 1013904223;
                  ReflectField.updateLCG.get().set(mc.theWorld, var8);
                  int var9 = var8 >> 2;
                  BlockPos var10 = this.findLightningTarget(new BlockPos(var6 + (var9 & 15), 0, var7 + (var9 >> 8 & 15)));
                  if (mc.theWorld.canSeeSky(var10)) {
                     mc.theWorld.addWeatherEffect(new EntityLightningBolt(mc.theWorld, var10.getX(), var10.getY(), var10.getZ()));
                     if (ClientUtils.absDiff(lastThunderSound, var1) > 250L) {
                        mc.theWorld
                           .playSound(
                              var10.getX(),
                              var10.getY(),
                              var10.getZ(),
                              "ambient.weather.thunder",
                              10.0F,
                              0.8F + ClientUtils.getRandom().nextFloat() * 0.2F,
                              false
                           );
                        lastThunderSound = var1;
                     }
                  }
               }
            }
         } catch (Exception var11) {
         }
      }
   }

   WorldInfo getWorldInfo() {
      return MinecraftServer.getServer().worldServers.length <= 0 ? mc.theWorld.getWorldInfo() : MinecraftServer.getServer().worldServers[0].getWorldInfo();
   }

   @Override
   public void onEnable() {
      if (!ReflectionManager.checkError(this)) {
         this.updateTime();
         this.updateRain();
      }
   }

   @Override
   public void onSettingsChanged() {
      lightningMode = WeatherLightningMode.valuesCache[lightning.getValueInt()];
   }

   public Weather() {
      super("Weather", Category.world, 0);
      HashMap var1 = new HashMap();
      var1.put(0.0, "§eVanilla");
      this.addSetting(time = new SliderSetting("Time", "", 0.0, 0.0, 24.0, 0.3, var1));
      this.addSetting(lightning = new SliderSetting("Lightning", WeatherLightningMode.valuesCache, Enum::name, lightningMode.ordinal()));
      this.addSetting(rain = new ButtonSetting("Rain", false));
   }
}
