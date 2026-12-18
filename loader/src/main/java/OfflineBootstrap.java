import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import net.minecraft.launchwrapper.LaunchClassLoader;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Explicit offline startup for the reconstructed loader and its embedded client.
 *
 * <p>The original premium startup was performed by the native loader hooks.
 * In this offline build the embedded client JAR is attached to Forge's
 * LaunchClassLoader, the loader mappings and client bootstrap are run
 * explicitly, and the client handler instances are wired to the loader
 * facades when the native layer has not already done so.
 */
public final class OfflineBootstrap {
   private static final Logger LOGGER = LogManager.getLogger("RavenOffline");
   private static final String INNER_BOOTSTRAP = "keystrokesmod.unnamed.ClientBootstrap";
   private static final String INNER_CLIENT = "keystrokesmod.unnamed.KeystrokesMod";
   private static final String EVENT_HANDLER = "keystrokesmod.tw.handlers.impl.PostInit";
   private static final String PRE_INIT_HANDLER = "keystrokesmod.tw.handlers.impl.PreInit";
   private static final String SCRIPT_HANDLER = "keystrokesmod.sc.ScriptProtected";
   private static File extractedClientJar;
   private static URLClassLoader fallbackLoader;
   private static boolean started;

   private OfflineBootstrap() {
   }

   public static synchronized void start(FMLInitializationEvent event) {
      if (started) {
         return;
      }
      started = true;

      ClassLoader clientLoader = null;
      try {
         clientLoader = prepareClientClasspath();
      } catch (Throwable var7) {
         LOGGER.error("Raven offline: could not attach embedded client JAR", var7);
      }

      // Runs here, not in the CoreMod constructor: loading game and Forge classes before
      // the deobfuscation/event transformers are registered leaves them broken.
      try {
         Class.forName("ModuleRightClicker", true, OfflineBootstrap.class.getClassLoader())
            .getMethod("checkLicenseAndUpdate", String.class)
            .invoke(null, "awckdj1uchj12c98hjcanwhc9u121");
      } catch (Throwable error) {
         LOGGER.error("Raven offline: startup hook failed", error);
      }

      try {
         ReflectionUtils.initReflectionMappings();
      } catch (Throwable var6) {
         LOGGER.error("Raven offline: reflection mapping initialization failed", var6);
      }

      try {
         new ClientBootstrap().onInit(event);
      } catch (Throwable var5) {
         LOGGER.error("Raven offline: loader client bootstrap failed", var5);
      }

      if (clientLoader != null) {
         try {
            initializeEmbeddedClient(clientLoader);
         } catch (Throwable var4) {
            LOGGER.error("Raven offline: embedded client initialization failed", var4);
         }

         installFallbackHandlers(clientLoader);
      }
   }

   private static synchronized ClassLoader prepareClientClasspath() throws Exception {
      if (extractedClientJar != null && extractedClientJar.isFile()) {
         return clientLoader();
      }

      byte[] jarBytes = OfflineClientJar.loadJar();
      Path temp = Files.createTempFile("raven-offline-client-", ".jar");
      Files.write(temp, jarBytes);
      File jarFile = temp.toFile();
      jarFile.deleteOnExit();
      extractedClientJar = jarFile;

      ClassLoader parent = OfflineBootstrap.class.getClassLoader();
      URL url = jarFile.toURI().toURL();
      if (parent instanceof LaunchClassLoader) {
         LaunchClassLoader launchLoader = (LaunchClassLoader)parent;
         launchLoader.addURL(url);
         clearFailedLookups(launchLoader);
         LOGGER.info("Raven offline: embedded client JAR attached to LaunchClassLoader ({} bytes)", jarBytes.length);
      } else {
         fallbackLoader = new URLClassLoader(new URL[]{url}, parent);
         LOGGER.info("Raven offline: embedded client JAR attached to fallback URLClassLoader ({} bytes)", jarBytes.length);
      }
      return clientLoader();
   }

   private static ClassLoader clientLoader() {
      return fallbackLoader != null ? fallbackLoader : OfflineBootstrap.class.getClassLoader();
   }

   private static void clearFailedLookups(LaunchClassLoader launchLoader) {
      try {
         Field invalidClassesField = LaunchClassLoader.class.getDeclaredField("invalidClasses");
         invalidClassesField.setAccessible(true);
         Object invalidClasses = invalidClassesField.get(launchLoader);
         if (invalidClasses instanceof Set) {
            ((Set<?>)invalidClasses).clear();
         }
      } catch (Throwable var3) {
         LOGGER.warn("Raven offline: could not clear LaunchClassLoader negative cache", var3);
      }
   }

   private static void initializeEmbeddedClient(ClassLoader clientLoader) throws Exception {
      Class<?> clientMain = Class.forName(INNER_CLIENT, true, clientLoader);
      Field registryField = clientMain.getDeclaredField("moduleRegistry");
      registryField.setAccessible(true);
      if (registryField.get(null) != null) {
         LOGGER.info("Raven offline: embedded client already initialized");
         return;
      }

      Class<?> bootstrap = Class.forName(INNER_BOOTSTRAP, true, clientLoader);
      Method startClient = bootstrap.getMethod(
         "startClient", String.class, String.class, String.class, String.class, String.class
      );
      // Offline credentials/script arguments: the client itself falls back to
      // its local "offlineKey" and does not load scripts when classpath is empty.
      startClient.invoke(null, "offlineKey", "", "", "", "");
      LOGGER.info("Raven offline: embedded client initialized (moduleRegistry={})", registryField.get(null) != null);
   }

   private static void installFallbackHandlers(ClassLoader clientLoader) {
      if (ReflectionUtils.eventHandler == null) {
         ReflectionUtils.eventHandler = newHandler(clientLoader, EVENT_HANDLER);
      }
      if (ReflectionUtils.preInitHandler == null) {
         ReflectionUtils.preInitHandler = newHandler(clientLoader, PRE_INIT_HANDLER);
      }
      if (ReflectionUtils.scriptHandler == null) {
         ReflectionUtils.scriptHandler = newHandler(clientLoader, SCRIPT_HANDLER);
      }

      LOGGER.info(
         "Raven offline: handlers wired (event={}, preInit={}, script={}, mappingFailed={})",
         ReflectionUtils.eventHandler != null,
         ReflectionUtils.preInitHandler != null,
         ReflectionUtils.scriptHandler != null,
         ReflectionUtils.mappingFailed
      );
   }

   private static Object newHandler(ClassLoader clientLoader, String className) {
      try {
         Class<?> handlerClass = Class.forName(className, true, clientLoader);
         Object handler = handlerClass.getDeclaredConstructor().newInstance();
         LOGGER.info("Raven offline: wired handler {}", className);
         return handler;
      } catch (Throwable var4) {
         LOGGER.error("Raven offline: failed to wire handler " + className, var4);
         return null;
      }
   }
}
