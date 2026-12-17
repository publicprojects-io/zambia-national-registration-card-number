cmake_minimum_required(VERSION 3.16)

project(zambia_national_registration_card_number
  VERSION 0.1.1
  DESCRIPTION "Validate the National Registration Card (NRC) Number of Zambia"
  HOMEPAGE_URL "https://github.com/publicprojects-io/zambia-national-registration-card-number/tree/main/implementations/cpp"
  LANGUAGES CXX)

include(GNUInstallDirs)

# The header-only library: link publicprojects::zambia_national_registration_card_number to get the include path and C++17.
add_library(zambia_national_registration_card_number INTERFACE)
add_library(publicprojects::zambia_national_registration_card_number ALIAS zambia_national_registration_card_number)
target_include_directories(zambia_national_registration_card_number INTERFACE
  $<BUILD_INTERFACE:${CMAKE_CURRENT_SOURCE_DIR}/include>
  $<INSTALL_INTERFACE:${CMAKE_INSTALL_INCLUDEDIR}>)
target_compile_features(zambia_national_registration_card_number INTERFACE cxx_std_17)

# cmake --install puts the header and a package configuration in place, so that
# find_package(zambia_national_registration_card_number CONFIG REQUIRED) provides publicprojects::zambia_national_registration_card_number.
install(TARGETS zambia_national_registration_card_number EXPORT zambia_national_registration_card_number-targets)
install(DIRECTORY include/ DESTINATION ${CMAKE_INSTALL_INCLUDEDIR})
install(EXPORT zambia_national_registration_card_number-targets
  FILE zambia_national_registration_card_numberConfig.cmake
  NAMESPACE publicprojects::
  DESTINATION ${CMAKE_INSTALL_LIBDIR}/cmake/zambia_national_registration_card_number)

# The tests build only when this is the top-level project, not when it is fetched by another.
if(CMAKE_SOURCE_DIR STREQUAL CMAKE_CURRENT_SOURCE_DIR)
  option(BUILD_TESTING "Build the tests" ON)
  if(BUILD_TESTING)
    enable_testing()
    add_executable(test_zambia_national_registration_card_number tests/test_zambia_national_registration_card_number.cpp tests/second_unit.cpp)
    target_link_libraries(test_zambia_national_registration_card_number PRIVATE publicprojects::zambia_national_registration_card_number)
    set_target_properties(test_zambia_national_registration_card_number PROPERTIES CXX_EXTENSIONS OFF)
    if(MSVC)
      target_compile_options(test_zambia_national_registration_card_number PRIVATE /W4 /WX /utf-8)
    else()
      target_compile_options(test_zambia_national_registration_card_number PRIVATE -Wall -Wextra -Wpedantic -Werror -Wconversion -Wsign-conversion -Wshadow)
    endif()
    add_test(NAME test_zambia_national_registration_card_number COMMAND test_zambia_national_registration_card_number)
  endif()
endif()
