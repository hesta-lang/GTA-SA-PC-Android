#pragma once

#include <cstdint>

namespace gtasa_port::platform {

enum class LogLevel : std::uint8_t {
    Info,
    Warning,
    Error,
};

// Writes a message to the Android system log.
void Log(LogLevel level, const char* message) noexcept;

// Returns monotonic time in nanoseconds. It is not affected by wall-clock changes.
std::uint64_t MonotonicTimeNs() noexcept;

}  // namespace gtasa_port::platform
