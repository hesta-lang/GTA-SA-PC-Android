#include <jni.h>
#include <android/log.h>

#include "gtasa_port/version.h"

namespace {
constexpr char kLogTag[] = "GTASA-PC-Android";

void LogInfo(const char* message) {
    __android_log_write(ANDROID_LOG_INFO, kLogTag, message);
}
}  // namespace

extern "C" JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM* vm, void*) {
    if (vm == nullptr) {
        __android_log_write(ANDROID_LOG_ERROR, kLogTag, "JNI_OnLoad received a null JavaVM.");
        return JNI_ERR;
    }

    LogInfo("Native bootstrap loaded. This is not the GTA SA game engine yet.");
    LogInfo("Target ABI: " GTASA_PORT_TARGET_ABI);
    LogInfo("Bootstrap version: " GTASA_PORT_VERSION_STRING);
    return JNI_VERSION_1_6;
}
