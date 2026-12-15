cmake_minimum_required(VERSION 3.22)

project(GTASAPCAndroidBootstrap VERSION 0.1.0 LANGUAGES CXX)

if(NOT ANDROID)
    message(FATAL_ERROR "Configure this target with the Android NDK toolchain.")
endif()

if(NOT ANDROID_ABI STREQUAL "arm64-v8a")
    message(FATAL_ERROR "The first milestone supports arm64-v8a only. Requested: ${ANDROID_ABI}")
endif()

add_library(gtasa_port SHARED
    src/main.cpp
    src/platform/android_platform.cpp
)
target_include_directories(gtasa_port PRIVATE ${CMAKE_CURRENT_SOURCE_DIR}/include)
target_compile_features(gtasa_port PRIVATE cxx_std_17)
target_compile_options(gtasa_port PRIVATE -Wall -Wextra -Wpedantic -Werror)

find_library(android_log_lib log REQUIRED)
find_library(glesv3_lib GLESv3 REQUIRED)
target_link_libraries(gtasa_port PRIVATE ${android_log_lib} ${glesv3_lib})

set_target_properties(gtasa_port PROPERTIES
    OUTPUT_NAME "gtasa_port"
    CXX_VISIBILITY_PRESET hidden
    VISIBILITY_INLINES_HIDDEN YES
)
