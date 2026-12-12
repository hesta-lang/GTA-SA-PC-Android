#include <jni.h>

#include "gtasa_port/platform_services.h"
#include "gtasa_port/version.h"

extern "C" JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM* vm, void*) {
    if (vm == nullptr) {
        gtasa_port::platform::Log(
            gtasa_port::platform::LogLevel::Error,
            "JNI_OnLoad received a null JavaVM."
        );
        return JNI_ERR;
    }

    gtasa_port::platform::Log(
        gtasa_port::platform::LogLevel::Info,
        "Native bootstrap loaded. This is not the GTA SA game engine yet."
    );
    gtasa_port::platform::Log(
        gtasa_port::platform::LogLevel::Info,
        "Target ABI: " GTASA_PORT_TARGET_ABI
    );
    gtasa_port::platform::Log(
        gtasa_port::platform::LogLevel::Info,
        "Bootstrap version: " GTASA_PORT_VERSION_STRING
    );
    return JNI_VERSION_1_6;
}
