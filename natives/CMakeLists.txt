cmake_minimum_required(VERSION 3.20)
project(miuki_native CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# --- JDK headers (the injected DLL is a JVMTI agent) -------------------------------------
if(NOT DEFINED JAVA_INCLUDE)
    set(JAVA_INCLUDE "$ENV{JAVA_HOME}/include")
endif()
if(NOT EXISTS "${JAVA_INCLUDE}/jni.h")
    message(FATAL_ERROR "jni.h not found under ${JAVA_INCLUDE}. Pass -DJAVA_INCLUDE=<jdk>/include or set JAVA_HOME")
endif()

# --- the client jar built by Gradle --------------------------------------------------------
if(NOT DEFINED CLIENT_JAR)
    file(GLOB JAR_CANDIDATES "${CMAKE_CURRENT_SOURCE_DIR}/../client/build/libs/*.jar")
    list(FILTER JAR_CANDIDATES EXCLUDE REGEX "(sources|javadoc|dev)\\.jar$")
    if(NOT JAR_CANDIDATES)
        message(FATAL_ERROR "No client jar under ../client/build/libs. Run 'gradlew build' in client/ first, or pass -DCLIENT_JAR=<path>")
    endif()
    list(GET JAR_CANDIDATES 0 CLIENT_JAR)
endif()
message(STATUS "client jar: ${CLIENT_JAR}")

# --- the DLL, with the jar embedded as resource 101 -----------------------------------------
set(NATIVE_RC "${CMAKE_CURRENT_BINARY_DIR}/miuki_native_resources.rc")
configure_file(dll/native_resources.rc.in "${NATIVE_RC}" @ONLY)
add_library(miuki_native SHARED dll/dllmain.cpp "${NATIVE_RC}")
target_include_directories(miuki_native PRIVATE "${JAVA_INCLUDE}" "${JAVA_INCLUDE}/win32")
set_target_properties(miuki_native PROPERTIES PREFIX "" OUTPUT_NAME "miuki_native")
set_property(SOURCE "${NATIVE_RC}" APPEND PROPERTY OBJECT_DEPENDS "${CLIENT_JAR}")

# --- the injector exe, with the DLL embedded -------------------------------------------------
set(PAYLOAD_DIR "${CMAKE_BINARY_DIR}/payload")
set(PAYLOAD_DLL "${PAYLOAD_DIR}/miuki_native.dll")
add_custom_command(
        OUTPUT "${PAYLOAD_DLL}"
        COMMAND ${CMAKE_COMMAND} -E make_directory "${PAYLOAD_DIR}"
        COMMAND ${CMAKE_COMMAND} -E copy_if_different $<TARGET_FILE:miuki_native> "${PAYLOAD_DLL}"
        DEPENDS miuki_native
        COMMENT "staging miuki_native.dll for embedding")
add_custom_target(miuki_payload DEPENDS "${PAYLOAD_DLL}")

set(FONT_SOURCE "${CMAKE_CURRENT_SOURCE_DIR}/../client/src/main/resources/miuki/font/product_sans_medium.ttf")
if(EXISTS "${FONT_SOURCE}")
    set(FONT_RESOURCE "IDR_FONT RCDATA \"${FONT_SOURCE}\"")
else()
    set(FONT_RESOURCE "// no font")
endif()
set(ICON_SOURCE "${CMAKE_CURRENT_SOURCE_DIR}/loader/logo.ico")
if(EXISTS "${ICON_SOURCE}")
    set(ICON_RESOURCE "IDI_APP ICON \"${ICON_SOURCE}\"")
else()
    set(ICON_RESOURCE "// no icon")
endif()
set(MANIFEST "${CMAKE_CURRENT_SOURCE_DIR}/loader/app.manifest")

set(LOADER_RC "${CMAKE_CURRENT_BINARY_DIR}/miuki_loader_resources.rc")
configure_file(loader/resources.rc.in "${LOADER_RC}" @ONLY)
set_property(SOURCE "${LOADER_RC}" APPEND PROPERTY OBJECT_DEPENDS "${PAYLOAD_DLL};${MANIFEST}")

add_executable(miuki_injector WIN32 loader/gui.cpp loader/inject.cpp loader/target.cpp "${LOADER_RC}")
add_dependencies(miuki_injector miuki_payload)
target_include_directories(miuki_injector PRIVATE loader)
target_link_libraries(miuki_injector PRIVATE psapi gdiplus ole32 dwmapi shell32 user32 gdi32 winmm)
target_compile_definitions(miuki_injector PRIVATE UNICODE _UNICODE)

if(MSVC)
    cmake_policy(SET CMP0091 NEW)
    set_property(TARGET miuki_native PROPERTY MSVC_RUNTIME_LIBRARY "MultiThreaded")
    set_property(TARGET miuki_injector PROPERTY MSVC_RUNTIME_LIBRARY "MultiThreaded")
    target_compile_options(miuki_native PRIVATE /W3 /EHsc)
    target_compile_options(miuki_injector PRIVATE /W3 /EHsc)
    target_link_options(miuki_injector PRIVATE /MANIFEST:NO)
endif()
