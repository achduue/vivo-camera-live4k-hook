package com.dsh.cam4k;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

public class Hook implements IXposedHookLoadPackage {
    private static final String CAMERA_PKG = "com.android.camera";

    @Override
    public void handleLoadPackage(LoadPackageParam lp) {
        if (lp == null || !CAMERA_PKG.equals(lp.packageName)) return;

        // 1) 强制 isLive4kOn 返回 true
        try {
            XposedHelpers.findAndHookMethod(
                "com.android.camera.setting.SettingDependManager",
                lp.classLoader, "isLive4kOn",
                new XC_MethodHook() {
                    @Override protected void afterHookedMethod(MethodHookParam param) {
                        param.setResult(Boolean.TRUE);
                    }
                });
        } catch (Throwable ignored) {}

        // 2) 强制读取动态照片状态时返回 "2"（4K）
        try {
            XposedHelpers.findAndHookMethod(
                "com.android.camera.setting.SettingManager",
                lp.classLoader, "getSettingValueFromKey",
                String.class, Class[].class,
                new XC_MethodHook() {
                    @Override protected void afterHookedMethod(MethodHookParam param) {
                        if (param.args != null && param.args.length > 0
                                && "pre_camera_live_photo_ui_state".equals(param.args[0])) {
                            param.setResult("2");
                        }
                    }
                });
        } catch (Throwable ignored) {}
    }
}
