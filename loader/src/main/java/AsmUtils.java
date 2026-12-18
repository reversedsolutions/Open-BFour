import java.lang.reflect.Field;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class AsmUtils {
   public static boolean matchesBackward(AbstractInsnNode var0, int... var1) {
      try {
         for (int var2 = var1.length - 1; var2 >= 0; var2--) {
            if (var0.getOpcode() != var1[var2]) {
               return false;
            }

            if ((var0 = var0.getPrevious()) == null) {
               return false;
            }
         }

         return true;
      } catch (Exception var3) {
         return false;
      }
   }

   public static void printInstruction(int var0, AbstractInsnNode var1) {
      int var2 = var1.getOpcode();
      String var3 = var0 + " " + var2 + new String(new char[4 - String.valueOf(var2).length()]).replace("\u0000", " ") + var1.getClass().getSimpleName();
      if (!(var1 instanceof VarInsnNode)) {
         if (!(var1 instanceof MethodInsnNode)) {
            if (!(var1 instanceof IntInsnNode)) {
               if (var1 instanceof InsnNode) {
                  var3 = var3 + " " + getOpcodeName(var2);
               }
            } else {
               IntInsnNode var4 = (IntInsnNode)var1;
               var3 = var3 + " " + getOpcodeName(var2) + " " + var4.operand;
            }
         } else {
            MethodInsnNode var5 = (MethodInsnNode)var1;
            var3 = var3 + " " + getOpcodeName(var2) + " " + var5.name;
         }
      } else {
         VarInsnNode var6 = (VarInsnNode)var1;
         var3 = var3 + " " + getOpcodeName(var2) + " " + var6.var;
      }

      System.out.println(var3);
   }

   public static String getOpcodeName(int var0) {
      Field[] var1 = Opcodes.class.getFields();

      for (Field var5 : var1) {
         try {
            int var6 = var5.getInt(null);
            if (var6 == var0) {
               String var7 = var5.getName();
               if (!var7.startsWith("H_") && !var7.startsWith("F_")) {
                  return var5.getName();
               }
            }
         } catch (Exception var8) {
         }
      }

      return "unknown";
   }

   public static void removeInstructions(InsnList var0, AbstractInsnNode var1, int var2) {
      for (int var3 = 0; var3 < var2; var3++) {
         AbstractInsnNode var4 = var1.getNext();
         var0.remove(var1);
         var1 = var4;
      }
   }

   public static boolean matchesForward(AbstractInsnNode var0, int... var1) {
      try {
         for (int var2 = 0; var2 < var1.length; var2++) {
            if (var0.getOpcode() != var1[var2]) {
               return false;
            }

            if ((var0 = var0.getNext()) == null) {
               return var2 == var1.length - 1;
            }
         }

         return true;
      } catch (Exception var3) {
         return false;
      }
   }

   public static String toInternalName(String var0) {
      return var0.replace(".", "/");
   }
}
