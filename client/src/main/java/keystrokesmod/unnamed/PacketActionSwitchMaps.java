package keystrokesmod.unnamed;

import net.minecraft.network.play.client.C07PacketPlayerDigging.Action;

public class PacketActionSwitchMaps {
   public static int[] useEntityActionMap;
   public static int[] entityActionMap;
   public static int[] diggingActionMap = new int[((Action[])Action.values()).length];

   static {
      try {
         diggingActionMap[Action.RELEASE_USE_ITEM.ordinal()] = 1;
      } catch (NoSuchFieldError var11) {
      }

      try {
         diggingActionMap[Action.START_DESTROY_BLOCK.ordinal()] = 2;
      } catch (NoSuchFieldError var10) {
      }

      try {
         diggingActionMap[Action.STOP_DESTROY_BLOCK.ordinal()] = 3;
      } catch (NoSuchFieldError var9) {
      }

      try {
         diggingActionMap[Action.ABORT_DESTROY_BLOCK.ordinal()] = 4;
      } catch (NoSuchFieldError var8) {
      }

      useEntityActionMap = new int[((net.minecraft.network.play.client.C02PacketUseEntity.Action[])net.minecraft.network.play.client.C02PacketUseEntity.Action.values()).length];

      try {
         useEntityActionMap[net.minecraft.network.play.client.C02PacketUseEntity.Action.ATTACK.ordinal()] = 1;
      } catch (NoSuchFieldError var7) {
      }

      try {
         useEntityActionMap[net.minecraft.network.play.client.C02PacketUseEntity.Action.INTERACT_AT.ordinal()] = 2;
      } catch (NoSuchFieldError var6) {
      }

      try {
         useEntityActionMap[net.minecraft.network.play.client.C02PacketUseEntity.Action.INTERACT.ordinal()] = 3;
      } catch (NoSuchFieldError var5) {
      }

      entityActionMap = new int[((net.minecraft.network.play.client.C0BPacketEntityAction.Action[])net.minecraft.network.play.client.C0BPacketEntityAction.Action.values()).length];

      try {
         entityActionMap[net.minecraft.network.play.client.C0BPacketEntityAction.Action.START_SPRINTING.ordinal()] = 1;
      } catch (NoSuchFieldError var4) {
      }

      try {
         entityActionMap[net.minecraft.network.play.client.C0BPacketEntityAction.Action.STOP_SPRINTING.ordinal()] = 2;
      } catch (NoSuchFieldError var3) {
      }

      try {
         entityActionMap[net.minecraft.network.play.client.C0BPacketEntityAction.Action.START_SNEAKING.ordinal()] = 3;
      } catch (NoSuchFieldError var2) {
      }

      try {
         entityActionMap[net.minecraft.network.play.client.C0BPacketEntityAction.Action.STOP_SNEAKING.ordinal()] = 4;
      } catch (NoSuchFieldError var1) {
      }
   }
}
