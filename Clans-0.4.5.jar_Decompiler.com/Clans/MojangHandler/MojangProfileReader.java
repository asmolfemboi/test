package Clans.MojangHandler;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

public class MojangProfileReader {
   public static Map<String, CachedClient> cachedUsernames = new HashMap();
   public static Map<String, CachedClient> cachedUUIDs = new HashMap();
   public static long cacheDelay = 320000L;
   private JsonParser parser = new JsonParser();

   public String getName(String uuid) {
      CachedClient cachedClient = (CachedClient)cachedUsernames.get(uuid);
      if (cachedClient != null) {
         if (System.currentTimeMillis() < cachedClient.getCacheMillis() + cacheDelay) {
            return cachedClient.getCacheName();
         }

         cachedUsernames.remove(uuid);
      }

      this.cacheUser(uuid, false);
      return !cachedUsernames.containsKey(uuid) ? null : ((CachedClient)cachedUsernames.get(uuid)).getCacheName();
   }

   public String getUUID(String name) {
      CachedClient cachedClient = (CachedClient)cachedUUIDs.get(name);
      if (cachedClient != null) {
         if (System.currentTimeMillis() < cachedClient.getCacheMillis() + cacheDelay) {
            return cachedClient.getCacheUUID();
         }

         cachedUUIDs.remove(name);
      }

      this.cacheUser(name, false);
      return !cachedUUIDs.containsKey(name) ? null : ((CachedClient)cachedUUIDs.get(name)).getCacheUUID();
   }

   public String getTexture(String uuid) {
      CachedClient cachedClient = (CachedClient)cachedUsernames.get(uuid);
      if (cachedClient != null) {
         if (System.currentTimeMillis() < cachedClient.getCacheMillis() + cacheDelay) {
            if (cachedClient.getTexture() != null) {
               return cachedClient.getTexture();
            }
         } else {
            cachedUsernames.remove(uuid);
         }
      }

      this.cacheUser(uuid, true);
      return !cachedUsernames.containsKey(uuid) ? null : ((CachedClient)cachedUsernames.get(uuid)).getTexture();
   }

   public void cacheUser(String value, boolean texture) {
      String url = this.readURL("https://api.minetools.eu/uuid/" + value.replace("-", ""));
      if (url != null) {
         Object json = this.parser.parse(url);
         JsonObject object = (JsonObject)json;
         JsonElement nameElement = object.get("name");
         JsonElement uuidElement = object.get("id");
         if (uuidElement.getAsString().equals("null")) {
            return;
         }

         CachedClient uuidClient = new CachedClient(nameElement.getAsString(), this.convertUUID(uuidElement.getAsString()), System.currentTimeMillis());
         cachedUUIDs.put(nameElement.getAsString(), uuidClient);
         CachedClient nameClient = new CachedClient(nameElement.getAsString(), this.convertUUID(uuidElement.getAsString()), System.currentTimeMillis());
         cachedUsernames.put(this.convertUUID(uuidElement.getAsString()), nameClient);
         if (texture) {
            String textureProfile = this.readURL("https://api.minetools.eu/profile/" + value.replace("-", ""));
            Object var16 = this.parser.parse(textureProfile);
            object = (JsonObject)var16;
            if (textureProfile != null) {
               JsonObject propertiesDecodedElement = object.getAsJsonObject("decoded");
               JsonObject textures = propertiesDecodedElement.getAsJsonObject("textures");
               JsonObject skin = textures.getAsJsonObject("SKIN");
               JsonElement textureElement = skin.get("url");
               String textureUrl = textureElement.getAsString();
               ((CachedClient)cachedUUIDs.get(nameElement.getAsString())).setTexture(textureUrl);
               ((CachedClient)cachedUsernames.get(this.convertUUID(uuidElement.getAsString()))).setTexture(textureUrl);
            }
         }
      }

   }

   public String convertUUID(String uuid) {
      String realUUID = uuid.replaceAll("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5");
      return realUUID;
   }

   private String readURL(String url) {
      try {
         Process process = Runtime.getRuntime().exec("curl " + url);
         InputStreamReader inputStreamReader = new InputStreamReader(process.getInputStream());
         BufferedReader bufferedReader = new BufferedReader(inputStreamReader);

         String inputLine;
         String line;
         for(line = ""; (inputLine = bufferedReader.readLine()) != null; line = line + inputLine) {
         }

         if (line.equals("")) {
            return null;
         } else {
            inputStreamReader.close();
            bufferedReader.close();
            return line;
         }
      } catch (Exception e) {
         e.printStackTrace();
         return null;
      }
   }
}
