public interface GuiComponent {
   void setY(int var1);

   int getHeight();

   void updateMousePosition(int var1, int var2);

   void drawScreen(int var1, int var2, int var3);

   void mouseClicked(int var1, int var2, int var3);

   void keyTyped(char var1, int var2);

   void render();
}
