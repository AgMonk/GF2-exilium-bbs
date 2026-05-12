# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile


# ==========================================
# 通用规则
# ==========================================

# 保留注解信息
-keepattributes *Annotation*, InnerClasses

# 保留行号信息（便于调试）
-keepattributes SourceFile,LineNumberTable

# 保留泛型签名
-keepattributes Signature

# 保留枚举
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# 保留 Kotlin 协程相关
-keep class kotlin.coroutines.** { *; }
-keep class kotlinx.coroutines.** { *; }

# 保留 Kotlin 序列化
-keepattributes RuntimeVisibleAnnotations
-keep class kotlinx.serialization.** { *; }
-keep class * implements kotlinx.serialization.KSerializer { *; }
-keep @kotlinx.serialization.Serializable class * { *; }

# ==========================================
# AndroidX & Compose
# ==========================================

# 保留 AndroidX 基础类
-keep class androidx.** { *; }
-keep interface androidx.** { *; }

# 保留 Compose 相关
-keep class androidx.compose.** { *; }
-keep class android.compose.ui.** { *; }

# 保留 ViewModel
-keep class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <methods>;
}

# 保留 Lifecycle
-keep class androidx.lifecycle.** { *; }

# ==========================================
# Room 数据库
# ==========================================

# 保留 Room 实体类
-keep class kot.gin.gf2exiliumbbs.database.entity.** { *; }

# 保留 Room DAO
-keep class kot.gin.gf2exiliumbbs.database.dao.** { *; }

# 保留 Room 数据库
-keep class kot.gin.gf2exiliumbbs.database.GF2Database { *; }

# 保留 TypeConverter
-keep class kot.gin.gf2exiliumbbs.database.converter.** { *; }

# Room 通用规则
-keep class * extends androidx.room.RoomDatabase { *; }
-dontwarn androidx.room.paging.**

# ==========================================
# Retrofit & 网络相关
# ==========================================

# 保留 Retrofit 接口（如果有使用）
-keep interface kot.gin.retrofit.** { *; }
-keep class kot.gin.retrofit.** { *; }

# Retrofit 通用规则
-keepattributes RuntimeVisibleAnnotations
-keep class retrofit2.** { *; }
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# Jackson JSON 处理
-keep class com.fasterxml.jackson.** { *; }
-keep class * extends com.fasterxml.jackson.core.type.TypeReference { *; }
-keep class * extends com.fasterxml.jackson.databind.JsonSerializer { *; }
-keep class * extends com.fasterxml.jackson.databind.JsonDeserializer { *; }
-keepattributes Signature
-keepattributes InnerClasses
-dontwarn com.fasterxml.jackson.**

# 保留所有数据类的泛型信息（用于JSON序列化/反序列化）
-keep class kot.gin.gf2exiliumbbs.network.response.** { *; }
-keep class kot.gin.retrofit.response.** { *; }
-keep class kot.gin.retrofit.parameter.** { *; }

# OkHttp
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**

# ==========================================
# Coil 图片加载
# ==========================================

-keep class coil3.** { *; }
-keep class coil.** { *; }
-dontwarn coil3.**

# ==========================================
# MMKV
# ==========================================

-keep class com.tencent.mmkv.** { *; }
-dontwarn com.tencent.mmkv.**

# ==========================================
# Jsoup
# ==========================================

-keep class org.jsoup.** { *; }
-dontwarn org.jsoup.**

# ==========================================
# Paging 3
# ==========================================

-keep class androidx.paging.** { *; }
-keep class * extends androidx.paging.PagingSource { *; }

# ==========================================
# Navigation3
# ==========================================

-keep class androidx.navigation3.** { *; }
-keep class org.jetbrains.androidx.lifecycle.** { *; }

# ==========================================
# Parcelize
# ==========================================

-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# ==========================================
# 项目特定规则
# ==========================================

# 保留 App 类
-keep class kot.gin.gf2exiliumbbs.app.App { *; }

# 保留 MainActivity
-keep class kot.gin.gf2exiliumbbs.MainActivity { *; }

# 保留所有 ViewModel
-keep class kot.gin.gf2exiliumbbs.viewModel.** { *; }

# 保留所有数据源
-keep class kot.gin.gf2exiliumbbs.datasource.** { *; }

# 保留所有路由
-keep class kot.gin.gf2exiliumbbs.routes.** { *; }

# 保留所有可组合函数所在的类
-keep class kot.gin.gf2exiliumbbs.composable.** { *; }

# 保留枚举类
-keep class kot.gin.gf2exiliumbbs.enums.** { *; }

# 保留工具类
-keep class kot.gin.gf2exiliumbbs.utils.** { *; }

# 保留主题相关
-keep class kot.gin.gf2exiliumbbs.ui.theme.** { *; }

# ==========================================
# 移除日志（可选，生产环境建议开启）
# ==========================================

# 假设你有一个 Log 工具类，可以这样移除调试日志
# -assumenosideeffects class android.util.Log {
#     public static *** d(...);
#     public static *** v(...);
#     public static *** i(...);
# }

# ==========================================
# 其他优化选项
# ==========================================

# 忽略警告（谨慎使用）
-dontwarn javax.annotation.**
-dontwarn kotlin.Unit

# 预验证
#-preverify

# 优化次数
-optimizationpasses 5

# 混淆时不使用大小写混合
-dontusemixedcaseclassnames

# 指定不去忽略非公共库的类
-dontskipnonpubliclibraryclasses

# 跳过第三方库的验证
-dontpreverify

#  verbose
-verbose

# 优化算法
-optimizations !code/simplification/arithmetic,!field/*,!class/merging/*
