public enum BlockDisplayMode {
   BLOCKS_IN_TOTAL,
   BLOCKS_IN_CURRENT_STACK;

   public static BlockDisplayMode[] enumValues = new BlockDisplayMode[]{BLOCKS_IN_TOTAL, BLOCKS_IN_CURRENT_STACK};

   public static BlockDisplayMode valueOfName(String var0) {
      return Enum.valueOf(BlockDisplayMode.class, var0);
   }

   public static BlockDisplayMode[] getValues() {
      return (BlockDisplayMode[])enumValues.clone();
   }
}
