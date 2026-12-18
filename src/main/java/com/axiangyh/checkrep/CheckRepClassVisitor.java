package com.axiangyh.checkrep;

import com.axiangyh.checkrep.annotation.CheckRep;
import com.axiangyh.checkrep.util.DecoratedMethodVisitor;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.util.EnumSet;

final class CheckRepClassVisitor extends ClassVisitor {

    private static final String CHECK = "Lcom/axiangyh/checkrep/annotation/CheckRep;";
    private static final String VERIFY = "Lcom/axiangyh/checkrep/annotation/VerifyRep;";
    private final String mode;
    private final EnumSet<CheckRep.Visibility> visibility = EnumSet.of(CheckRep.Visibility.PUBLIC);
    private boolean defaultVisibility = true;
    private String owner;
    private boolean marked;

    CheckRepClassVisitor(ClassVisitor classVisitor, String mode) {
        super(Opcodes.ASM9, classVisitor);
        this.mode = mode;
    }

    @Override
    public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
        owner = name;
        super.visit(version, access, name, signature, superName, interfaces);
    }

    @Override
    public AnnotationVisitor visitAnnotation(String descriptor, boolean visible) {
        if (!CHECK.equals(descriptor)) {
            return VERIFY.equals(descriptor) ? null : super.visitAnnotation(descriptor, visible);
        }
        marked = true;
        return new AnnotationVisitor(Opcodes.ASM9) {

            @Override
            public AnnotationVisitor visitArray(String name) {
                return new AnnotationVisitor(Opcodes.ASM9) {

                    @Override
                    public void visitEnum(String name, String descriptor, String value) {
                        if (defaultVisibility) {
                            visibility.remove(CheckRep.Visibility.PUBLIC);
                        }
                        defaultVisibility = false;
                        visibility.add(switch (value) {
                            case "PROTECTED" -> CheckRep.Visibility.PROTECTED;
                            case "PRIVATE" -> CheckRep.Visibility.PRIVATE;
                            case "PACKAGE_PRIVATE" -> CheckRep.Visibility.PACKAGE_PRIVATE;
                            case "PUBLIC" -> CheckRep.Visibility.PUBLIC;
                            default -> throw new IllegalStateException("Unexpected value: " + value);
                        });
                    }
                };
            }
        };
    }

    @Override
    public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
        boolean isStatic = (access & Opcodes.ACC_STATIC) != 0;
        boolean isConstructor = name.equals("<init>");
        boolean shouldCall = marked && !isStatic && !name.equals("checkRep") && visibility.stream().anyMatch(it -> it.isValidFlag(access));
        MethodVisitor delegate = super.visitMethod(access, name, descriptor, signature, exceptions);

        final boolean[] hasCalled = {false};
        return new DecoratedMethodVisitor(delegate, () -> hasCalled[0] = false) {
            private boolean verify;

            @Override
            public AnnotationVisitor visitAnnotation(String d, boolean vis) {
                if (VERIFY.equals(d)) {
                    verify = true;
                    return null;
                }
                return super.visitAnnotation(d, vis);
            }

            @Override
            public void visitCode() {
                if (!isConstructor && ((shouldCall && mode.equals("test")) || verify)) {
                    hasCalled[0] = true;
                    call();
                }
                super.visitCode();
            }

            @Override
            public void visitInsn(int opcode) {
                if (!hasCalled[0] && (shouldCall && mode.equals("test") || verify) && (opcode >= Opcodes.IRETURN && opcode <= Opcodes.RETURN)) {
                    call();
                }
                super.visitInsn(opcode);
            }

            @Override
            public void visitMaxs(int maxStack, int maxLocals) {
                super.visitMaxs(Math.max(maxStack, 1), maxLocals);
            }

            private void call() {
                mv.visitVarInsn(Opcodes.ALOAD, 0);
                mv.visitMethodInsn(Opcodes.INVOKESPECIAL, owner, "checkRep", "()V", false);
            }
        };
    }
}