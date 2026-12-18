package keystrokesmod.unnamed;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import keystrokesmod.enums.CapeType;

public class CapeOwnershipManager {
   public void resetOwnership() {
      for (CapeType var4 : CapeType.cachedValues) {
         if (!var4.noOwnershipTracking) {
            var4.setUserOwned(false);
            var4.clearSets();
         }
      }
   }

   void applyToken(String var1, String var2) {
      List var3 = this.parseToken(var1);

      for (int var4 = 0; var4 < var3.size() && var4 < CapeType.cachedValues.length; var4++) {
         if ((Boolean)var3.get(var4)) {
            CapeType var5 = CapeType.cachedValues[var4];
            if (!var5.noOwnershipTracking) {
               if (!var2.isEmpty()) {
                  var5.addOwned(var2);
               } else {
                  var5.setUserOwned(true);
               }
            }
         }
      }
   }

   List<Boolean> parseToken(String var1) {
      ArrayList var2 = new ArrayList();

      for (int var6 : var1.toCharArray()) {
         var2.add(var6 == 116);
      }

      return var2;
   }

   public void loadCsv(String var1) {
      for (String var5 : var1.split(",")) {
         String[] var6 = var5.split(" ");
         if (var6.length == 2) {
            this.applyToken(var6[1], var6[0]);
         }
      }
   }

   public void setToken(String var1) {
      this.applySingleToken(var1);
   }

   public String hashUuid(UUID var1) {
      return ClientUtils.md5(var1.toString().replace("-", ""));
   }

   void applySingleToken(String var1) {
      this.applyToken(var1, "");
   }
}
