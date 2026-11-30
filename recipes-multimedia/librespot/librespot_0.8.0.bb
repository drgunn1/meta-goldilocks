SUMMARY = "Open source Spotify Connect client"
DESCRIPTION = "librespot is an open source client library for Spotify. It runs as a \
Spotify Connect receiver: the board shows up as a speaker in the Spotify app on \
any phone or PC on the same network. Requires a Spotify Premium account."
HOMEPAGE = "https://github.com/librespot-org/librespot"
SECTION = "multimedia"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSE;md5=98b2b0c9a6081259c441045ca68b640f"

SRC_URI = "\
    git://github.com/librespot-org/librespot.git;protocol=https;nobranch=1;tag=v${PV} \
    file://librespot.service \
    file://librespot.default \
"
SRCREV = "d36f9f1907e8cc9d68a93f8ebc6b627b1bf7267d"

inherit cargo cargo-update-recipe-crates pkgconfig systemd useradd

# Crate dependencies, generated with: bitbake -c update_crates librespot
require ${BPN}-crates.inc

# Choose features explicitly instead of the upstream defaults (rodio + libmdns).
# TLS is always OpenSSL (native-tls).
CARGO_BUILD_FLAGS += "--no-default-features --features native-tls"
DEPENDS += "openssl"

PACKAGECONFIG ??= "alsa avahi"
# Audio output
PACKAGECONFIG[alsa] = "--features alsa-backend,,alsa-lib"
PACKAGECONFIG[pulseaudio] = "--features pulseaudio-backend,,pulseaudio"
PACKAGECONFIG[gstreamer] = "--features gstreamer-backend,,gstreamer1.0 gstreamer1.0-plugins-base"
# Spotify Connect discovery (mDNS): through avahi-daemon (D-Bus), or librespot's
# own built-in mDNS responder when avahi is disabled
PACKAGECONFIG[avahi] = "--features with-avahi,--features with-libmdns,,avahi-daemon"

SYSTEMD_SERVICE:${PN} = "librespot.service"

# The service runs as a fixed system user in the audio group. (systemd's
# DynamicUser= cannot reach avahi-daemon over D-Bus on this image.)
USERADD_PACKAGES = "${PN}"
USERADD_PARAM:${PN} = "--system --home-dir /var/cache/librespot --no-create-home --shell /bin/false --groups audio librespot"

do_install:append() {
    install -Dm 0644 ${UNPACKDIR}/librespot.service ${D}${systemd_system_unitdir}/librespot.service
    install -Dm 0644 ${UNPACKDIR}/librespot.default ${D}${sysconfdir}/default/librespot
}

CONFFILES:${PN} = "${sysconfdir}/default/librespot"
