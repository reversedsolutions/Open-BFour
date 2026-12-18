public enum MiddleClickAction {
   RemoveFriend,
   ThrowPearl,
   AddFriend;

   public static MiddleClickAction[] enumValues = new MiddleClickAction[]{ThrowPearl, MiddleClickAction.AddFriend, RemoveFriend};

   public static MiddleClickAction valueOfName(String var0) {
      return Enum.valueOf(MiddleClickAction.class, var0);
   }

   public static MiddleClickAction[] getValues() {
      return (MiddleClickAction[])enumValues.clone();
   }
}
