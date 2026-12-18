import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

/**
 * Restores the original obfuscated JVM class/field/method names expected by
 * the JNIC native library while leaving the reconstructed source readable.
 *
 * <p>The mapping is read from {@code runtime-remap.tsv}.  In addition to the
 * standard ASM type/member remapping, this tool fixes the small set of string
 * literals used by the Java source reflection bridge in
 * {@code xyz.daikirai.raven.Defaults}, by {@code CoreMod}, and by the reflected
 * field wrappers in {@code ScriptDefaults}.  Those literals cannot be renamed
 * by ASM itself because they are normal runtime strings.
 */
public final class NativeNameRemapper {
    private static final String DEFAULTS_CLASS = "xyz/daikirai/raven/Defaults";
    private static final String COREMOD_CLASS = "xyz/daikirai/raven/tweaker/CoreMod";
    private static final String SCRIPT_DEFAULTS_CLASS = "xyz/daikirai/raven/scripts/ScriptDefaults";

    private static final Map<String, String> classMap = new LinkedHashMap<String, String>();
    private static final Map<String, String> fieldMap = new HashMap<String, String>();
    private static final Map<String, String> methodMap = new HashMap<String, String>();
    private static final Map<String, Map<String, List<String[]>>> fieldsByName =
            new HashMap<String, Map<String, List<String[]>>>();
    private static final Map<String, Map<String, List<String[]>>> methodsByName =
            new HashMap<String, Map<String, List<String[]>>>();

    private static final Map<String, ClassNode> classes = new LinkedHashMap<String, ClassNode>();
    private static final List<JarEntryData> entryOrder = new ArrayList<JarEntryData>();
    private static int patchedStrings;
    private static int mappedFieldRefs;
    private static int mappedMethodRefs;

    private static final class JarEntryData {
        final String name;
        final boolean directory;
        final byte[] data;

        JarEntryData(String name, boolean directory, byte[] data) {
            this.name = name;
            this.directory = directory;
            this.data = data;
        }
    }

    private NativeNameRemapper() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 3) {
            System.err.println("usage: NativeNameRemapper <input.jar> <output.jar> <runtime-remap.tsv>");
            System.exit(2);
        }
        Path inputJar = Paths.get(args[0]);
        Path outputJar = Paths.get(args[1]);
        Path mappingFile = Paths.get(args[2]);

        loadMapping(mappingFile);
        readJar(inputJar);
        patchReflectionStrings();
        writeJar(outputJar);

        Set<String> targetNames = new HashSet<String>(classMap.values());
        if (targetNames.size() != classMap.size()) {
            throw new IllegalStateException("duplicate target class name in mapping");
        }
        System.out.println("NativeNameRemapper: classes=" + classes.size()
                + " mappedClasses=" + classMap.size()
                + " mappedFields=" + fieldMap.size()
                + " mappedMethods=" + methodMap.size()
                + " patchedStrings=" + patchedStrings
                + " -> " + outputJar);
    }

    private static void loadMapping(Path mappingFile) throws IOException {
        for (String line : Files.readAllLines(mappingFile, StandardCharsets.UTF_8)) {
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] parts = line.split("\t", -1);
            String kind = parts[0];
            if (kind.equals("C")) {
                if (parts.length < 3) {
                    throw new IOException("bad C row: " + line);
                }
                putClass(b64(parts[1]), b64(parts[2]));
            } else if (kind.equals("F")) {
                if (parts.length < 5) {
                    throw new IOException("bad F row: " + line);
                }
                putMember(fieldsByName, fieldMap, b64(parts[1]), b64(parts[2]), b64(parts[3]), b64(parts[4]));
            } else if (kind.equals("M")) {
                if (parts.length < 5) {
                    throw new IOException("bad M row: " + line);
                }
                putMember(methodsByName, methodMap, b64(parts[1]), b64(parts[2]), b64(parts[3]), b64(parts[4]));
            } else {
                throw new IOException("unknown mapping row kind: " + kind);
            }
        }
    }

    private static String b64(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }

    private static void putClass(String oldName, String newName) {
        String previous = classMap.put(oldName, newName);
        if (previous != null) {
            throw new IllegalStateException("duplicate class mapping for " + oldName);
        }
    }

    private static void putMember(Map<String, Map<String, List<String[]>>> byName,
            Map<String, String> byKey, String owner, String name, String desc, String newName) {
        String key = memberKey(owner, name, desc);
        String previous = byKey.put(key, newName);
        if (previous != null) {
            throw new IllegalStateException("duplicate member mapping for " + owner + "." + name + desc);
        }
        Map<String, List<String[]>> ownerMap = byName.get(owner);
        if (ownerMap == null) {
            ownerMap = new HashMap<String, List<String[]>>();
            byName.put(owner, ownerMap);
        }
        List<String[]> rows = ownerMap.get(name);
        if (rows == null) {
            rows = new ArrayList<String[]>();
            ownerMap.put(name, rows);
        }
        rows.add(new String[] { desc, newName });
    }

    private static String memberKey(String owner, String name, String desc) {
        return owner + '\u0000' + name + '\u0000' + desc;
    }

    private static void readJar(Path inputJar) throws IOException {
        ZipFile zip = new ZipFile(inputJar.toFile());
        try {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                String name = entry.getName();
                if (entry.isDirectory()) {
                    entryOrder.add(new JarEntryData(name, true, new byte[0]));
                    continue;
                }
                byte[] data = readAll(zip.getInputStream(entry));
                entryOrder.add(new JarEntryData(name, false, null));
                if (name.endsWith(".class")) {
                    ClassNode node = new ClassNode();
                    new ClassReader(data).accept(node, 0);
                    if (classes.put(node.name, node) != null) {
                        throw new IOException("duplicate class entry: " + node.name);
                    }
                } else {
                    resources.put(name, data);
                }
            }
        } finally {
            zip.close();
        }
    }

    private static final Map<String, byte[]> resources = new LinkedHashMap<String, byte[]>();

    private static byte[] readAll(InputStream input) throws IOException {
        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[16384];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            return output.toByteArray();
        } finally {
            input.close();
        }
    }

    // ------------------------------------------------------------------
    // Targeted string-literal fixes for source reflection bridges
    // ------------------------------------------------------------------

    private static void patchReflectionStrings() {
        patchDefaultsBridge();
        patchCoreMod();
        patchScriptDefaults();
    }

    private static void patchDefaultsBridge() {
        ClassNode node = classes.get(DEFAULTS_CLASS);
        if (node == null) {
            throw new IllegalStateException("missing class " + DEFAULTS_CLASS);
        }
        for (MethodNode method : node.methods) {
            AbstractInsnNode[] insns = method.instructions.toArray();
            for (int i = 0; i < insns.length; i++) {
                if (!(insns[i] instanceof MethodInsnNode)) {
                    continue;
                }
                MethodInsnNode call = (MethodInsnNode) insns[i];
                if (!DEFAULTS_CLASS.equals(call.owner)) {
                    continue;
                }
                if ("callStatic".equals(call.name)) {
                    patchCallStatic(method);
                } else if ("bridgeField".equals(call.name)) {
                    patchBridgeField(method, insns, i);
                } else if ("bridgeClass".equals(call.name)) {
                    int prev = previousOpcode(insns, i);
                    if (prev >= 0 && insns[prev] instanceof LdcInsnNode
                            && ((LdcInsnNode) insns[prev]).cst instanceof String) {
                        patchClassLiteral((LdcInsnNode) insns[prev]);
                    }
                }
            }
        }
    }

    private static void patchCallStatic(MethodNode method) {
        List<LdcInsnNode> stringLdcs = new ArrayList<LdcInsnNode>();
        for (AbstractInsnNode insn : method.instructions.toArray()) {
            if (insn instanceof LdcInsnNode && ((LdcInsnNode) insn).cst instanceof String) {
                stringLdcs.add((LdcInsnNode) insn);
            }
        }
        if (stringLdcs.size() != 2) {
            throw new IllegalStateException("expected 2 string literals in bridge method "
                    + method.name + method.desc + " but found " + stringLdcs.size());
        }
        LdcInsnNode classLiteral = stringLdcs.get(0);
        LdcInsnNode methodLiteral = stringLdcs.get(1);
        String semanticOwner = (String) classLiteral.cst;
        String semanticMethod = (String) methodLiteral.cst;
        String mappedOwner = classMap.get(semanticOwner);
        if (mappedOwner == null) {
            throw new IllegalStateException("no class mapping for bridge call target " + semanticOwner);
        }
        String mappedMethod = resolveMethodName(semanticOwner, semanticMethod, method.desc);
        if (mappedMethod == null) {
            throw new IllegalStateException("no method mapping for bridge call target "
                    + semanticOwner + "." + semanticMethod + method.desc + " in " + method.name);
        }
        setString(classLiteral, mappedOwner);
        setString(methodLiteral, mappedMethod);
    }

    private static void patchBridgeField(MethodNode method, AbstractInsnNode[] insns, int callIndex) {
        int lastArg = previousOpcode(insns, callIndex);
        if (lastArg < 0) {
            throw new IllegalStateException("cannot locate bridgeField arguments in " + method.name);
        }
        LdcInsnNode fieldLiteral = null;
        int classArgIndex = lastArg;
        AbstractInsnNode argNode = insns[lastArg];
        if (argNode instanceof LdcInsnNode && ((LdcInsnNode) argNode).cst instanceof String) {
            fieldLiteral = (LdcInsnNode) argNode;
            classArgIndex = previousOpcode(insns, lastArg);
        } else if (argNode instanceof VarInsnNode) {
            classArgIndex = previousOpcode(insns, lastArg);
        } else {
            throw new IllegalStateException("unexpected bridgeField second argument "
                    + argNode.getClass().getSimpleName() + " in " + method.name);
        }
        if (classArgIndex < 0 || !(insns[classArgIndex] instanceof LdcInsnNode)
                || !(((LdcInsnNode) insns[classArgIndex]).cst instanceof String)) {
            throw new IllegalStateException("cannot locate bridgeField class literal in " + method.name);
        }
        LdcInsnNode classLiteral = (LdcInsnNode) insns[classArgIndex];
        String semanticOwner = (String) classLiteral.cst;
        String mappedOwner = classMap.get(semanticOwner);
        if (mappedOwner == null) {
            throw new IllegalStateException("no class mapping for bridge field owner " + semanticOwner);
        }
        setString(classLiteral, mappedOwner);
        if (fieldLiteral != null) {
            String semanticField = (String) fieldLiteral.cst;
            String mappedField = resolveFieldName(semanticOwner, semanticField, null);
            if (mappedField == null) {
                throw new IllegalStateException("no field mapping for bridge target "
                        + semanticOwner + "." + semanticField + " in " + method.name);
            }
            setString(fieldLiteral, mappedField);
        }
    }

    private static void patchCoreMod() {
        ClassNode node = classes.get(COREMOD_CLASS);
        if (node == null) {
            throw new IllegalStateException("missing class " + COREMOD_CLASS);
        }
        for (MethodNode method : node.methods) {
            for (AbstractInsnNode insn : method.instructions.toArray()) {
                if (!(insn instanceof LdcInsnNode)) {
                    continue;
                }
                LdcInsnNode ldc = (LdcInsnNode) insn;
                if (!(ldc.cst instanceof String)) {
                    continue;
                }
                String value = (String) ldc.cst;
                if ("RavenClassTransformer".equals(value) || "ModuleRightClicker".equals(value)) {
                    String mapped = classMap.get(value);
                    if (mapped == null) {
                        throw new IllegalStateException("no class mapping for CoreMod literal " + value);
                    }
                    setString(ldc, mapped);
                } else if ("checkLicenseAndUpdate".equals(value)) {
                    String mapped = resolveMethodName("ModuleRightClicker", value, "(Ljava/lang/String;)V");
                    if (mapped == null) {
                        throw new IllegalStateException("no method mapping for CoreMod literal " + value);
                    }
                    setString(ldc, mapped);
                }
            }
        }
    }

    private static void patchScriptDefaults() {
        int patches = 0;
        for (ClassNode node : classes.values()) {
            if (!node.name.equals(SCRIPT_DEFAULTS_CLASS)
                    && !node.name.startsWith(SCRIPT_DEFAULTS_CLASS + "$")) {
                continue;
            }
            for (MethodNode method : node.methods) {
                AbstractInsnNode[] insns = method.instructions.toArray();
                for (int i = 0; i < insns.length; i++) {
                    if (!(insns[i] instanceof MethodInsnNode)) {
                        continue;
                    }
                    MethodInsnNode call = (MethodInsnNode) insns[i];
                    if (!DEFAULTS_CLASS.equals(call.owner)) {
                        continue;
                    }
                    if (!"reflectedFieldInt".equals(call.name) && !"reflectedFieldFloat".equals(call.name)) {
                        continue;
                    }
                    int firstArg = findConstantStringArgument(insns, i);
                    if (firstArg < 0) {
                        throw new IllegalStateException("cannot locate reflected field name in "
                                + node.name + "." + method.name);
                    }
                    LdcInsnNode fieldLiteral = (LdcInsnNode) insns[firstArg];
                    String semanticField = (String) fieldLiteral.cst;
                    String mappedField = resolveFieldName("ReflectedField", semanticField, null);
                    if (mappedField == null) {
                        throw new IllegalStateException("no field mapping for ReflectedField." + semanticField);
                    }
                    setString(fieldLiteral, mappedField);
                    patches++;
                }
            }
        }
        if (patches != 3) {
            throw new IllegalStateException("expected to patch 3 reflectedField calls in ScriptDefaults, got " + patches);
        }
    }

    /**
     * The reflected field name is the first argument and the reflected target
     * object is the second.  In bytecode the second argument is loaded immediately
     * before the call, and the string constant before that is the field name.
     */
    private static int findConstantStringArgument(AbstractInsnNode[] insns, int callIndex) {
        boolean sawSecondArg = false;
        for (int i = callIndex - 1; i >= 0; i--) {
            AbstractInsnNode insn = insns[i];
            if (insn.getOpcode() < 0) {
                continue;
            }
            if (!sawSecondArg) {
                if (insn instanceof LdcInsnNode) {
                    // The second argument is an Object parameter (ALOAD in current
                    // call sites); stop if we encounter the first argument directly.
                    return i;
                }
                sawSecondArg = true;
                continue;
            }
            if (insn instanceof LdcInsnNode && ((LdcInsnNode) insn).cst instanceof String) {
                return i;
            }
            if (insn instanceof MethodInsnNode) {
                break;
            }
        }
        return -1;
    }

    private static void patchClassLiteral(LdcInsnNode ldc) {
        String semantic = (String) ldc.cst;
        String mapped = classMap.get(semantic);
        if (mapped != null) {
            setString(ldc, mapped);
        }
    }

    private static void setString(LdcInsnNode ldc, String mapped) {
        if (!mapped.equals(ldc.cst)) {
            ldc.cst = mapped;
            patchedStrings++;
        }
    }

    private static int previousOpcode(AbstractInsnNode[] insns, int index) {
        for (int i = index - 1; i >= 0; i--) {
            if (insns[i].getOpcode() >= 0) {
                return i;
            }
        }
        return -1;
    }

    // ------------------------------------------------------------------
    // Mapping lookup helpers
    // ------------------------------------------------------------------

    private static String resolveMethodName(String owner, String name, String desc) {
        Map<String, List<String[]>> ownerRows = methodsByName.get(owner);
        if (ownerRows == null) {
            return null;
        }
        List<String[]> rows = ownerRows.get(name);
        if (rows == null || rows.isEmpty()) {
            return null;
        }
        if (desc != null) {
            String exact = null;
            for (String[] row : rows) {
                if (row[0].equals(desc)) {
                    if (exact != null && !exact.equals(row[1])) {
                        throw new IllegalStateException("conflicting exact method mapping for "
                                + owner + "." + name + desc);
                    }
                    exact = row[1];
                }
            }
            if (exact != null) {
                return exact;
            }
        }
        Set<String> distinct = new HashSet<String>();
        for (String[] row : rows) {
            distinct.add(row[1]);
        }
        if (distinct.size() == 1) {
            return distinct.iterator().next();
        }
        return null;
    }

    private static String resolveFieldName(String owner, String name, String desc) {
        Map<String, List<String[]>> ownerRows = fieldsByName.get(owner);
        if (ownerRows == null) {
            return null;
        }
        List<String[]> rows = ownerRows.get(name);
        if (rows == null || rows.isEmpty()) {
            return null;
        }
        if (desc != null) {
            String exact = null;
            for (String[] row : rows) {
                if (row[0].equals(desc)) {
                    if (exact != null && !exact.equals(row[1])) {
                        throw new IllegalStateException("conflicting exact field mapping for "
                                + owner + "." + name + ":" + desc);
                    }
                    exact = row[1];
                }
            }
            if (exact != null) {
                return exact;
            }
        }
        Set<String> distinct = new HashSet<String>();
        for (String[] row : rows) {
            distinct.add(row[1]);
        }
        if (distinct.size() == 1) {
            return distinct.iterator().next();
        }
        return null;
    }

    private static String resolveMethodInHierarchy(String owner, String name, String desc) {
        String direct = resolveMethodName(owner, name, desc);
        if (direct != null) {
            return direct;
        }
        ClassNode node = classes.get(owner);
        if (node == null) {
            return null;
        }
        // If this class itself declares the method without a mapping row, keep it.
        if (declaresMethod(node, name, desc)) {
            return null;
        }
        Set<String> visited = new HashSet<String>();
        List<String> queue = new ArrayList<String>();
        if (node.superName != null) {
            queue.add(node.superName);
        }
        queue.addAll(node.interfaces);
        for (int i = 0; i < queue.size(); i++) {
            String parent = queue.get(i);
            if (!visited.add(parent)) {
                continue;
            }
            String mapped = resolveMethodName(parent, name, desc);
            if (mapped != null) {
                return mapped;
            }
            ClassNode parentNode = classes.get(parent);
            if (parentNode == null) {
                continue;
            }
            if (declaresMethod(parentNode, name, desc)) {
                // Declared without a mapping row: leave unchanged.
                return null;
            }
            if (parentNode.superName != null) {
                queue.add(parentNode.superName);
            }
            queue.addAll(parentNode.interfaces);
        }
        return null;
    }

    private static boolean declaresMethod(ClassNode node, String name, String desc) {
        for (MethodNode method : node.methods) {
            if (method.name.equals(name) && method.desc.equals(desc)) {
                return true;
            }
        }
        return false;
    }

    private static String resolveFieldInHierarchy(String owner, String name, String desc) {
        String direct = resolveFieldName(owner, name, desc);
        if (direct != null) {
            return direct;
        }
        ClassNode node = classes.get(owner);
        if (node == null) {
            return null;
        }
        if (desc != null && declaresField(node, name, desc)) {
            return null;
        }
        if (desc == null && declaresFieldAnyDesc(node, name)) {
            return null;
        }
        Set<String> visited = new HashSet<String>();
        List<String> queue = new ArrayList<String>();
        if (node.superName != null) {
            queue.add(node.superName);
        }
        queue.addAll(node.interfaces);
        for (int i = 0; i < queue.size(); i++) {
            String parent = queue.get(i);
            if (!visited.add(parent)) {
                continue;
            }
            String mapped = resolveFieldName(parent, name, desc);
            if (mapped != null) {
                return mapped;
            }
            ClassNode parentNode = classes.get(parent);
            if (parentNode == null) {
                continue;
            }
            if (desc != null && declaresField(parentNode, name, desc)) {
                return null;
            }
            if (desc == null && declaresFieldAnyDesc(parentNode, name)) {
                return null;
            }
            if (parentNode.superName != null) {
                queue.add(parentNode.superName);
            }
            queue.addAll(parentNode.interfaces);
        }
        return null;
    }

    private static boolean declaresField(ClassNode node, String name, String desc) {
        for (org.objectweb.asm.tree.FieldNode field : node.fields) {
            if (field.name.equals(name) && field.desc.equals(desc)) {
                return true;
            }
        }
        return false;
    }

    private static boolean declaresFieldAnyDesc(ClassNode node, String name) {
        for (org.objectweb.asm.tree.FieldNode field : node.fields) {
            if (field.name.equals(name)) {
                return true;
            }
        }
        return false;
    }

    private static String resolveMethodByNameOnlyFromHierarchy(String owner, String name) {
        Set<String> results = new HashSet<String>();
        collectMethodNames(owner, name, results, new HashSet<String>());
        if (results.size() == 1) {
            return results.iterator().next();
        }
        return null;
    }

    private static void collectMethodNames(String owner, String name, Set<String> results, Set<String> visited) {
        if (!visited.add(owner)) {
            return;
        }
        Map<String, List<String[]>> ownerRows = methodsByName.get(owner);
        if (ownerRows != null) {
            List<String[]> rows = ownerRows.get(name);
            if (rows != null) {
                for (String[] row : rows) {
                    results.add(row[1]);
                }
            }
        }
        ClassNode node = classes.get(owner);
        if (node == null) {
            return;
        }
        if (node.superName != null) {
            collectMethodNames(node.superName, name, results, visited);
        }
        for (String iface : node.interfaces) {
            collectMethodNames(iface, name, results, visited);
        }
    }

    // ------------------------------------------------------------------
    // Remapping and jar output
    // ------------------------------------------------------------------

    private static void writeJar(Path outputJar) throws IOException {
        final Remapper remapper = new Remapper() {
            @Override
            public String map(String internalName) {
                String mapped = classMap.get(internalName);
                return mapped != null ? mapped : internalName;
            }

            @Override
            public String mapMethodName(String owner, String name, String descriptor) {
                if (name.startsWith("<")) {
                    return name;
                }
                String mapped = resolveMethodInHierarchy(owner, name, descriptor);
                if (mapped != null) {
                    return mapped;
                }
                return name;
            }

            @Override
            public String mapFieldName(String owner, String name, String descriptor) {
                String mapped = resolveFieldInHierarchy(owner, name, descriptor);
                if (mapped != null) {
                    return mapped;
                }
                return name;
            }

            @Override
            public String mapInvokeDynamicMethodName(String name, String descriptor) {
                Type returnType = Type.getReturnType(descriptor);
                if (returnType.getSort() == Type.OBJECT) {
                    String mapped = resolveMethodByNameOnlyFromHierarchy(returnType.getInternalName(), name);
                    if (mapped != null) {
                        return mapped;
                    }
                }
                return name;
            }

            @Override
            public Object mapValue(Object value) {
                if (value instanceof Handle) {
                    Handle handle = (Handle) value;
                    String owner = handle.getOwner();
                    String name = handle.getName();
                    String desc = handle.getDesc();
                    String mappedOwner = map(owner);
                    String mappedName = mapMethodName(owner, name, desc);
                    String mappedDesc = mapMethodDesc(desc);
                    if (!owner.equals(mappedOwner) || !name.equals(mappedName) || !desc.equals(mappedDesc)) {
                        return new Handle(handle.getTag(), mappedOwner, mappedName, mappedDesc, handle.isInterface());
                    }
                }
                return super.mapValue(value);
            }
        };

        Map<String, byte[]> remappedClassBytes = new LinkedHashMap<String, byte[]>();
        for (ClassNode node : classes.values()) {
            ClassWriter writer = new ClassWriter(0);
            ClassRemapper classRemapper = new ClassRemapper(writer, remapper);
            node.accept(classRemapper);
            byte[] bytes = writer.toByteArray();
            String oldName = node.name;
            String newName = classMap.containsKey(oldName) ? classMap.get(oldName) : oldName;
            if (remappedClassBytes.put(newName, bytes) != null) {
                throw new IllegalStateException("duplicate remapped class name: " + newName);
            }
        }

        if (outputJar.getParent() != null) {
            Files.createDirectories(outputJar.getParent());
        }
        ZipOutputStream output = new ZipOutputStream(Files.newOutputStream(outputJar));
        try {
            Set<String> written = new HashSet<String>();
            for (JarEntryData entry : entryOrder) {
                if (entry.directory) {
                    ZipEntry outEntry = new ZipEntry(entry.name);
                    output.putNextEntry(outEntry);
                    output.closeEntry();
                    continue;
                }
                if (!written.add(entry.name)) {
                    throw new IOException("duplicate original entry: " + entry.name);
                }
                if (entry.name.endsWith(".class")) {
                    String oldClass = entry.name.substring(0, entry.name.length() - 6);
                    if (!classes.containsKey(oldClass)) {
                        throw new IOException("class entry not parsed: " + entry.name);
                    }
                    String newClass = classMap.containsKey(oldClass) ? classMap.get(oldClass) : oldClass;
                    byte[] bytes = remappedClassBytes.get(newClass);
                    ZipEntry outEntry = new ZipEntry(newClass + ".class");
                    output.putNextEntry(outEntry);
                    output.write(bytes);
                    output.closeEntry();
                } else {
                    ZipEntry outEntry = new ZipEntry(entry.name);
                    output.putNextEntry(outEntry);
                    output.write(resources.get(entry.name));
                    output.closeEntry();
                }
            }
            if (remappedClassBytes.size() != classes.size()) {
                throw new IllegalStateException("class count changed: " + classes.size()
                        + " -> " + remappedClassBytes.size());
            }
        } finally {
            output.close();
        }
    }
}
