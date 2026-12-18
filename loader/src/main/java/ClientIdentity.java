public enum ClientIdentity {
   SKid,
   Raven;

   public static ClientIdentity[] enumValues = new ClientIdentity[]{Raven, SKid};

   public static ClientIdentity valueOfName(String var0) {
      return Enum.valueOf(ClientIdentity.class, var0);
   }

   public static ClientIdentity[] getValues() {
      return (ClientIdentity[])enumValues.clone();
   }
}
