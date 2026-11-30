DESCRIPTION = "Sample image for Goldilocks Mamabear app"
LICENSE = "MIT"

require dynamic-layers/qt6-layer/recipes-fsl/images/imx-image-full.bb

IMAGE_INSTALL += "\
    mamabear-app \
    qtmultimedia \
"
IMAGE_ROOTFS_EXTRA_SPACE = "640000"

IMAGE_INSTALL:append = "\
    boost \
    boost-dev \
    boost-staticdev \
    camerafw \
    cmake \
    curl \
    docker-moby \
    e2fsprogs-resize2fs \
    ffmpeg \
    g++ \
    gcc \
    git \
    gstreamer1.0-libav \
    htop \
    i2c-tools \
    libopus \
    librespot \
    make \
    mamabear-app \
    nodejs \
    nodejs-npm \
    nss \
    opengl-es-cts \
    opensc \
    openssl \
    openssl-bin \
    packagegroup-core-buildessential \
    packagegroup-qt6-essentials \
    pkgconfig \
    psplash \
    python3-cffi \
    python3-click \
    python3-cryptography \
    python3-matplotlib \
    python3-misc \
    python3-pip \
    python3-pycparser \
    python3-pyserial \
    python3-pyzmq \
    qtmultimedia \
    rng-tools \
    sdc-tests \
    sox \
    subversion \
    wifi-autoload \
"
#    packagegroup-qt6-addons
PACKAGECONFIG:append:pn-ffmpeg = " sdl2"
PACKAGECONFIG:append:pn-nodejs = " npm"
OT_RCP_BUS = "SPI"

PACKAGECONFIG:append:pn-iptables = " libnftnl"
PACKAGECONFIG:append:pn-gstreamer1.0-plugins-bad = " opusparse opus "
PACKAGECONFIG:append:pn-gstreamer1.0-plugins-base = " opus "


# rsync is only used during development
IMAGE_INSTALL += "rsync"

IMAGE_INSTALL:remove = "linux-firmware-nxp89xx"

# systemd-networkd manages no interface on Mamabear (WiFi is brought up by
# wpa_supplicant from bt-setup.sh), so systemd-networkd-wait-online can never
# succeed and holds network-online.target - and with it mosquitto and
# mamabear-app - for its full 2 minute timeout. Mask it.
ROOTFS_POSTPROCESS_COMMAND += "mamabear_mask_wait_online"
mamabear_mask_wait_online () {
    install -d ${IMAGE_ROOTFS}${sysconfdir}/systemd/system
    ln -sf /dev/null ${IMAGE_ROOTFS}${sysconfdir}/systemd/system/systemd-networkd-wait-online.service
}
