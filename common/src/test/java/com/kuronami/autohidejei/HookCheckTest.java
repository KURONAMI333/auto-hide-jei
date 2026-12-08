package com.kuronami.autohidejei;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * {@link HookCheck#keyboardHookPresent(ClassNode)} against hand-built class nodes: a
 * {@code keyPress} that calls this mod's handler counts as hooked, and the same method
 * without the call (the mixin silently skipped after a Minecraft change) must not.
 */
class HookCheckTest {

    @Test
    void keyboardHookPresentWhenKeyPressCallsTheHandler() {
        assertTrue(HookCheck.keyboardHookPresent(keyboardHandler(true)));
    }

    @Test
    void keyboardHookAbsentWhenKeyPressNeverCallsTheHandler() {
        assertFalse(HookCheck.keyboardHookPresent(keyboardHandler(false)));
        assertFalse(HookCheck.keyboardHookPresent(new ClassNode()));
    }

    private static ClassNode keyboardHandler(boolean callsHandler) {
        MethodNode keyPress = new MethodNode();
        keyPress.name = "keyPress";
        keyPress.instructions = new InsnList();
        if (callsHandler) {
            keyPress.instructions.add(new MethodInsnNode(
                    org.objectweb.asm.Opcodes.INVOKESTATIC,
                    "net/minecraft/client/KeyboardHandler",
                    "autohidejei$onKeyPress",
                    "(JILnet/minecraft/client/input/KeyEvent;Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfo;)V",
                    false));
        }
        ClassNode node = new ClassNode();
        node.methods.add(keyPress);
        return node;
    }
}
