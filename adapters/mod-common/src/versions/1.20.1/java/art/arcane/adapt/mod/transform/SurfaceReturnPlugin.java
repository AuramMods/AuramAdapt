package art.arcane.adapt.mod.transform;

import java.util.List;
import java.util.Set;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Preserve the cancellable RETURN's place among other mods without constructing a callback. */
public final class SurfaceReturnPlugin implements IMixinConfigPlugin {
    private static final String MIXIN = "art.arcane.adapt.mod.mixin.fidelity.SurfaceCollisionEvents";
    private static final String HOOK = "art/arcane/adapt/mod/fidelity/world/SurfaceReturn";

    @Override
    public void postApply(String name, ClassNode target, String mixinName, IMixinInfo mixin) {
        if (!MIXIN.equals(mixinName)) return;
        int sites = 0;
        for (MethodNode method : target.methods) {
            for (AbstractInsnNode insn : method.instructions.toArray()) {
                if (insn instanceof MethodInsnNode call && call.owner.equals(target.name)
                        && call.name.endsWith("$adapt$surfaceReturnSite")) {
                    replaceSite(target, method, call);
                    sites++;
                }
            }
        }
        if (sites == 0) throw new IllegalStateException("Missing Adapt surface return site in " + name);
    }

    private static void replaceSite(ClassNode target, MethodNode method, MethodInsnNode marker) {
        Type shape = Type.getReturnType(method.desc);
        Type[] args = Type.getArgumentTypes(method.desc);
        String descriptor = Type.getMethodDescriptor(shape, Type.getObjectType(target.name), shape,
            args[0], args[1], args[2]);

        var code = new InsnList();
        // The marker receiver and original shape are on the stack. Keep the original below
        // the call so a null replacement falls through to the next mod's return hook.
        code.add(new InsnNode(Opcodes.DUP_X1));
        for (int local = 1; local <= 3; local++) code.add(new VarInsnNode(Opcodes.ALOAD, local));
        code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOK, "replacement", descriptor, false));
        var keepOriginal = new LabelNode();
        code.add(new InsnNode(Opcodes.DUP));
        code.add(new JumpInsnNode(Opcodes.IFNULL, keepOriginal));
        code.add(new InsnNode(Opcodes.ARETURN));
        code.add(keepOriginal);
        code.add(new InsnNode(Opcodes.POP));
        method.instructions.insertBefore(marker, code);
        method.instructions.remove(marker);
        method.maxStack += 4;
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public boolean shouldApplyMixin(String targetClassName, String mixinClassName) { return true; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String name, ClassNode target, String mixinName, IMixinInfo mixin) {}
}
