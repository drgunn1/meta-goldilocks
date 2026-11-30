do_install:append() {
    # The 'kiosk' shell provides a full-screen app experience
    sed -i -e '/\[core\]/a #shell=kiosk-shell.so' ${D}${sysconfdir}/xdg/weston/weston.ini
    printf "\n[launcher]\nicon=/opt/gopoint-apps/icon/icon_demo_launcher.png\npath=/usr/bin/demoexperience\n\n[launcher]\nicon=/usr/share/weston/terminal.png\npath=/usr/bin/weston-terminal" >> ${D}${sysconfdir}/xdg/weston/weston.ini
    printf "\n\n[launcher]\nicon=/opt/mamabear/bin/stop.png\npath=/opt/mamabear/bin/stop-mama.sh\n\n[launcher]\nicon=/opt/mamabear/bin/go.png\npath=/opt/mamabear/bin/start-mama.sh\n\n[launcher]\nicon=/opt/mamabear/bin/baby.png\npath=/opt/mamabear/bin/gtk_find_baby.sh" >> ${D}${sysconfdir}/xdg/weston/weston.ini
    printf "\nHOME=/home/root/\nQT_QPA_PLATFORM=wayland" >> ${D}${sysconfdir}/default/weston
}

# RDP screen sharing: the BSP's weston.ini already loads screen-share.so with
# the RDP backend; start it with Weston so the full desktop and the Mamabear UI
# can be reached with any RDP client (e.g. mstsc /v:<board-ip>). Weston's RDP
# server does not check credentials - anyone on the network can connect.
# The TLS key it needs is created on first boot by mamabear-rdp-keys.service.
FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"
SRC_URI += "file://mamabear-rdp-keys.service"

inherit systemd
SYSTEMD_SERVICE:${PN} += "mamabear-rdp-keys.service"
RDEPENDS:${PN} += "openssl-bin"

do_install:append() {
    sed -i -e 's/^#start-on-startup=true/start-on-startup=true/' ${D}${sysconfdir}/xdg/weston/weston.ini
    install -Dm 0644 ${UNPACKDIR}/mamabear-rdp-keys.service ${D}${systemd_system_unitdir}/mamabear-rdp-keys.service
}
