package keystrokesmod.module.setting;

public class TextSetting extends Setting {
   public String text;

   public void setText(String var1) {
      this.text = var1;
   }

   public String getText() {
      return this.text;
   }

   public TextSetting(String var1) {
      super(var1);
      this.text = var1;
   }
}
