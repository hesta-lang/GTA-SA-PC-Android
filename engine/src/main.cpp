#include <jni.h>
#include <GLES3/gl3.h>

#include "gtasa_port/platform_services.h"
#include "gtasa_port/version.h"

namespace {
constexpr GLfloat kClearRed = 16.0f / 255.0f;
constexpr GLfloat kClearGreen = 24.0f / 255.0f;
constexpr GLfloat kClearBlue = 39.0f / 255.0f;
}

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
        "Native bootstrap loaded. GTA SA engine is not integrated."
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

extern "C" JNIEXPORT jstring JNICALL
Java_com_hesta_gtasa_MainActivity_nativeBootstrapStatus(JNIEnv* env, jclass) {
    constexpr char kStatus[] =
        "ARM64 native bootstrap loaded; OpenGL ES 3 host enabled. "
        "GTA SA engine is not integrated.";
    return env->NewStringUTF(kStatus);
}

extern "C" JNIEXPORT void JNICALL
Java_com_hesta_gtasa_MainActivity_nativeOnSurfaceCreated(JNIEnv*, jclass) {
    glClearColor(kClearRed, kClearGreen, kClearBlue, 1.0f);
    glDisable(GL_DITHER);
    gtasa_port::platform::Log(
        gtasa_port::platform::LogLevel::Info,
        "OpenGL ES 3 surface created."
    );
}

extern "C" JNIEXPORT void JNICALL
Java_com_hesta_gtasa_MainActivity_nativeOnSurfaceChanged(
    JNIEnv*, jclass, jint width, jint height) {
    if (width <= 0 || height <= 0) {
        return;
    }
    glViewport(0, 0, width, height);
}

extern "C" JNIEXPORT void JNICALL
Java_com_hesta_gtasa_MainActivity_nativeOnDrawFrame(JNIEnv*, jclass) {
    glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
}
