package com.kuronami.autohidejei;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/** Checks transformed JEI classes for calls to this mod's handlers. */
final class HookCheck {

    private HookCheck() {
    }

    static boolean listHookPresent(ClassNode controller) {
        return calls(controller, "isListHiddenWhenNotSearching", "autohidejei$hideWhenNotSearching");
    }

    static boolean bookmarkHookPresent(ClassNode bookmarkOverlay) {
        return calls(bookmarkOverlay, "isListDisplayed", "autohidejei$hideBookmarksWhenNotSearching");
    }

    static boolean keyboardHookPresent(ClassNode keyboardHandler) {
        return calls(keyboardHandler, "keyPress", "autohidejei$onKeyPress");
    }

    private static boolean calls(ClassNode targetClass, String methodName, String handlerName) {
        for (MethodNode method : targetClass.methods) {
            if (!method.name.equals(methodName)) {
                continue;
            }
            for (AbstractInsnNode insn : method.instructions) {
                if (insn instanceof MethodInsnNode call && call.name.endsWith(handlerName)) {
                    return true;
                }
            }
        }
        return false;
    }
}
