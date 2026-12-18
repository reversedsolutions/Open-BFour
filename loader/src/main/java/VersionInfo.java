import java.util.ArrayList;

public class VersionInfo {
   public int buildNumber;
   public String version;
   public ArrayList<Integer> versionParts = new ArrayList<>();
   public String buildTag;

   public boolean sameVersion(VersionInfo var1) {
      ArrayList var2 = this.getVersionParts();
      ArrayList var3 = var1.getVersionParts();
      return ((Integer)var2.get(0)).equals(var3.get(0)) && ((Integer)var2.get(1)).equals(var3.get(1)) && ((Integer)var2.get(2)).equals(var3.get(2));
   }

   public boolean isNewerThan(VersionInfo var1) {
      if (var1.getVersionParts().get(0) >= this.getVersionParts().get(0)) {
         if (var1.getVersionParts().get(0) <= this.getVersionParts().get(0)) {
            if (var1.getVersionParts().get(1) >= this.getVersionParts().get(1)) {
               return var1.getVersionParts().get(1) <= this.getVersionParts().get(1) ? var1.getVersionParts().get(2) < this.getVersionParts().get(2) : false;
            } else {
               return true;
            }
         } else {
            return false;
         }
      } else {
         return true;
      }
   }

   public int getBuildNumber() {
      return this.buildNumber;
   }

   @Override
   public String toString() {
      return this.version + " " + this.buildTag + " " + this.buildNumber;
   }

   public String getVersion() {
      return this.version;
   }

   public ArrayList<Integer> getVersionParts() {
      return this.versionParts;
   }

   public String getBuildTag() {
      return this.buildTag;
   }

   public VersionInfo(String var1, String var2, int var3) {
      this.version = var1.replace("-", ".");
      this.buildTag = var2;
      this.buildNumber = var3;

      for (String var7 : this.version.split("\\.")) {
         this.versionParts.add(Integer.parseInt(var7));
      }
   }
}
