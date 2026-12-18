package xyz.daikirai.raven.tweaker.handlers;

import xyz.daikirai.raven.Defaults;

public class PreInit {
   public static String renderString(String var0) {
      return Defaults.preInitHandler() == null
         ? var0
         : (String)Defaults.invokeMethod(Defaults.preInitHandler(), "renderString", String.class, var0);
   }
}
