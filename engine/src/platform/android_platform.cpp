#include "gtasa_port/platform_services.h"

#include <android/log.h>
#include <time.h>

namespace gtasa_port::platform {
namespace {
constexpr char kLogTag[] = "GTASA-PC-Android";

int ToAndroidPriority(LogLevel level) noexcept {
    switch (level) {
        case LogLevel::Info:
            return ANDROID_LOG_INFO;
        case LogLevel::Warning:
            return ANDROID_LOG_WARN;
        case LogLevel::Error:
            return ANDROID_LOG_ERROR;
    }
    return ANDROID_LOG_INFO;
}
}  // namespace

void Log(LogLevel level, const char* message) noexcept {
    if (message == nullptr) {
        message = "(null)";
    }
    __android_log_write(ToAndroidPriority(level), kLogTag, message);
}

std::uint64_t MonotonicTimeNs() noexcept {
    timespec value{};
    if (clock_gettime(CLOCK_MONOTONIC, &value) != 0) {
        return 0;
    }

    return static_cast<std::uint64_t>(value.tv_sec) * 1'000'000'000ULL
        + static_cast<std::uint64_t>(value.tv_nsec);
}

}  // namespace gtasa_port::platform
