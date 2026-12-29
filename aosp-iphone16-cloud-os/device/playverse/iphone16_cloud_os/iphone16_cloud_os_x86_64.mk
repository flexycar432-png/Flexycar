# AOSP Product Configuration for iPhone 16 Cloud OS (Android 15 Base)
$(call inherit-product, $(SRC_TARGET_DIR)/product/aosp_x86_64.mk)
$(call inherit-product, $(SRC_TARGET_DIR)/product/languages_full.mk)

PRODUCT_NAME := iphone16_cloud_os_x86_64
PRODUCT_DEVICE := generic_x86_64
PRODUCT_BRAND := PlayVerse
PRODUCT_MODEL := iPhone 16 Cloud OS
PRODUCT_MANUFACTURER := PlayVerse Cloud

# Overlay SystemUI & Launcher3 resources for gesture nav and rounded display cutout padding
DEVICE_PACKAGE_OVERLAYS += device/playverse/iphone16_cloud_os/overlay

# Default properties for lightweight cloud-hosted virtual Android performance
PRODUCT_PROPERTY_OVERRIDES += \
    ro.sf.lcd_density=440 \
    persist.sys.timezone=UTC \
    debug.renderengine.backend=skiaglthreaded \
    ro.config.low_ram=false \
    persist.traced.enable=0 \
    ro.cloudos.variant=iphone16_cloud_os \
    ro.cloudos.engine=aosp-redroid

# Prebuilt Companion OS / Launcher APK (built from Play Verse Android module)
PRODUCT_PACKAGES += \
    PlayVerseCloudOS \
    LatinIME \
    WebViewGoogle
