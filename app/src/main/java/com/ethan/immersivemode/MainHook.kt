package com.ethan.duolingoimmersive

import android.graphics.Color
import android.view.View
import android.view.Window
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

class MainHook : IXposedHookLoadPackage {

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        // 仅针对多邻国生效
        if (lpparam.packageName != "com.duolingo") return

        XposedBridge.log("Ethan_Core: 模块已注入，启动硬编码沉浸策略")

        try {
            XposedHelpers.findAndHookMethod(
                "com.android.internal.policy.PhoneWindow",
                lpparam.classLoader,
                "generateLayout",
                "com.android.internal.policy.DecorView",
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val window = param.thisObject as Window
                        val context = window.context
                        val activityName = context.javaClass.name

                        // 🎯 核心逻辑：添加你需要沉浸的关键词列表
                        val targetKeywords = listOf("SessionActivity", "ChessMatch")

                        // 只要类名中包含列表里的任何一个关键词，即触发沉浸
                        if (targetKeywords.any { activityName.contains(it) }) {
                            XposedBridge.log("Ethan_Core: 命中匹配规则 [$activityName]，强制全沉浸开启！")

                            window.decorView.post {
                                try {
                                    val decorView = window.decorView
                                    val immersiveFlags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                                            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                                            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                                            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                                            View.SYSTEM_UI_FLAG_FULLSCREEN or
                                            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY

                                    decorView.systemUiVisibility = decorView.systemUiVisibility or immersiveFlags

                                    window.navigationBarColor = Color.TRANSPARENT
                                    window.statusBarColor = Color.TRANSPARENT
                                } catch (e: Throwable) {
                                    XposedBridge.log("Ethan_Core: 沉浸执行出错: ${e.message}")
                                }
                            }
                        }
                    }
                }
            )
        } catch (t: Throwable) {
            XposedBridge.log("Ethan_Core: Hook 挂载失败: ${t.message}")
        }
    }
}