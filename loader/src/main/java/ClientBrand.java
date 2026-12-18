public enum ClientBrand {
   RAVEN,
   SKID;

   public static ClientBrand[] enumValues = new ClientBrand[]{ClientBrand.RAVEN, ClientBrand.SKID};

   public static ClientBrand[] getValues() {
      return (ClientBrand[])enumValues.clone();
   }

   public static ClientBrand valueOfName(String var0) {
      return Enum.valueOf(ClientBrand.class, var0);
   }
}
