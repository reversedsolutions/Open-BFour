import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Offline replacement for the remote premium-jar endpoint.
 *
 * <p>The embedded {@code raven_dump.jar} is served from memory through an
 * {@link HttpURLConnection}. No socket, DNS lookup or HTTP server is involved.
 * The URL shape matches the connection the native loader previously received
 * from its localhost redirect, so the native loader can consume it unchanged.
 */
public final class OfflineClientJar {
   private static final String RESOURCE_NAME = "raven_dump.jar";
   private static byte[] cachedJar;

   private OfflineClientJar() {
   }

   public static URLConnection open(String sessionToken) throws IOException {
      final byte[] jar = loadJar();
      String spec = "http://localhost:1337/raven/premium?uuid="
         + (sessionToken == null ? "" : sessionToken);
      URL url = new URL(null, spec, new URLStreamHandler() {
         @Override
         protected URLConnection openConnection(URL connectionUrl) throws IOException {
            return new MemoryConnection(connectionUrl, jar);
         }
      });
      return url.openConnection();
   }

   public static synchronized byte[] loadJar() throws IOException {
      if (cachedJar != null) {
         return cachedJar;
      }

      ClassLoader loader = OfflineClientJar.class.getClassLoader();
      InputStream input = loader == null ? null : loader.getResourceAsStream(RESOURCE_NAME);
      if (input == null) {
         input = OfflineClientJar.class.getResourceAsStream("/" + RESOURCE_NAME);
      }
      if (input == null) {
         throw new IOException("Embedded client resource not found: " + RESOURCE_NAME);
      }

      try {
         ByteArrayOutputStream output = new ByteArrayOutputStream();
         byte[] buffer = new byte[8192];
         int read;
         while ((read = input.read(buffer)) != -1) {
            output.write(buffer, 0, read);
         }
         cachedJar = output.toByteArray();
         return cachedJar;
      } finally {
         input.close();
      }
   }

   public static final class MemoryConnection extends HttpURLConnection {
      private final byte[] data;
      private final Map<String, List<String>> headers = new LinkedHashMap<>();

      private MemoryConnection(URL url, byte[] data) {
         super(url);
         this.data = data;
         addHeader("Content-Type", "application/octet-stream");
         addHeader("Content-Length", Integer.toString(data.length));
         addHeader("Content-Disposition", "attachment; filename=\"raven.jar\"");
         addHeader("Date", "Sat, 02 Nov 2024 02:12:18 GMT");
      }

      private void addHeader(String name, String value) {
         this.headers.put(name, Collections.singletonList(value));
      }

      @Override
      public void connect() {
         this.connected = true;
      }

      @Override
      public void disconnect() {
      }

      @Override
      public boolean usingProxy() {
         return false;
      }

      @Override
      public int getResponseCode() {
         return HTTP_OK;
      }

      @Override
      public String getResponseMessage() {
         return "OK";
      }

      @Override
      public InputStream getInputStream() {
         return new ByteArrayInputStream(this.data);
      }

      @Override
      public OutputStream getOutputStream() {
         return new ByteArrayOutputStream();
      }

      @Override
      public int getContentLength() {
         return this.data.length;
      }

      @Override
      public long getContentLengthLong() {
         return this.data.length;
      }

      @Override
      public String getContentType() {
         return "application/octet-stream";
      }

      @Override
      public Map<String, List<String>> getHeaderFields() {
         return this.headers;
      }

      @Override
      public String getHeaderField(String name) {
         if (name == null) {
            return null;
         }
         for (Map.Entry<String, List<String>> entry : this.headers.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(name)) {
               List<String> values = entry.getValue();
               return values.isEmpty() ? null : values.get(0);
            }
         }
         return null;
      }

      @Override
      public String getHeaderFieldKey(int index) {
         List<String> keys = new ArrayList<>(this.headers.keySet());
         return index >= 0 && index < keys.size() ? keys.get(index) : null;
      }

      @Override
      public String getHeaderField(int index) {
         List<String> keys = new ArrayList<>(this.headers.keySet());
         return index >= 0 && index < keys.size() ? getHeaderField(keys.get(index)) : null;
      }
   }
}
