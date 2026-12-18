import java.lang.reflect.Field;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C13PacketPlayerAbilities;

public enum ReflectedField {
   walkSpeed("walkSpeed", "field_149495_f", C13PacketPlayerAbilities.class),
   flySpeed("flySpeed", "field_149497_e", C13PacketPlayerAbilities.class),
   windowId("windowId", "field_149556_a", C0DPacketCloseWindow.class);

   public String mcpName;
   public Class declaringClass;
   public String srgName;
   public static ReflectedField[] enumValues = new ReflectedField[]{windowId, flySpeed, walkSpeed};
   public Field resolvedField;
   public static ReflectedField[] cachedValues = getValues();

   public Field get() {
      return this.resolvedField;
   }

   public static ReflectedField[] getValues() {
      return (ReflectedField[])enumValues.clone();
   }

   static Field getResolvedField(ReflectedField var0) {
      return var0.resolvedField;
   }

   static Class getDeclaringClass(ReflectedField var0) {
      return var0.declaringClass;
   }

   static String getSrgName(ReflectedField var0) {
      return var0.srgName;
   }

   static String getMcpName(ReflectedField var0) {
      return var0.mcpName;
   }

    ReflectedField(String var3, String var4, Class var5) {
      this.mcpName = var3;
      this.srgName = var4;
      this.declaringClass = var5;
   }

   public static ReflectedField valueOfName(String var0) {
      return Enum.valueOf(ReflectedField.class, var0);
   }

   static Field setResolvedField(ReflectedField var0, Field var1) {
      return var0.resolvedField = var1;
   }
}
