# 保护无障碍服务不被混淆，否则系统无法识别组件
-keep class com.ethan.duolingoimmersive.ImmersiveAccessibilityService { *; }

# 保护 Xposed 入口类不被混淆和移除
-keep class com.ethan.duolingoimmersive.MainHook { *; }

# 保护 Xposed API 相关的底层类
-keep class de.robv.android.xposed.** { *; }
-dontwarn de.robv.android.xposed.**