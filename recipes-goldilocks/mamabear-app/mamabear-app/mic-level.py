#!/usr/bin/env python3
#
# Measure the sound level from the Mamabear PDM microphone (i.MX8MP MICFIL)
# and publish it to MQTT topic sensors/microphone, once per interval.
#
# Audio is captured as one continuous stream (no per-measurement device
# open/close, so no start-up pops to trim), the DC offset is removed from each
# block, and the RMS level is converted to dB:
#
#     level_dB = 20 * log10(rms) + MIC_CAL_DB          (rms in full scale units)
#
# MIC_CAL_DB maps dBFS to an approximate dB SPL. It depends on the microphone
# sensitivity and on MIC_RANGE (each MIC_RANGE step is about 6 dB), so if you
# change MIC_RANGE, recalibrate: put a phone/handheld SPL meter next to the
# board, read both, and set MIC_CAL_DB += (meter - published value).
#
# Settings come from the environment (see /etc/default/mamabear-mic).

import os
import subprocess
import sys

import numpy as np

CARD = os.environ.get("MIC_CARD", "micfilaudio")      # ALSA card id, not number
RATE = int(os.environ.get("MIC_RATE", "44100"))
RANGE = os.environ.get("MIC_RANGE", "8")              # MICFIL 'CH0 Range' 0..13
CAL_DB = float(os.environ.get("MIC_CAL_DB", "110"))
INTERVAL = float(os.environ.get("MIC_INTERVAL", "1.0"))  # seconds per reading
TOPIC = os.environ.get("MIC_TOPIC", "sensors/microphone")
SETTLE = 0.5                                          # discard after stream start


def amixer(name, value):
    subprocess.run(["amixer", "-q", "-c", CARD, "cset", "name=" + name, str(value)],
                   check=False)


def main():
    # Mic gain, and the hardware DC remover (cut-off @21Hz) - the default is
    # 'Bypass', which leaves a DC offset that swamps quiet-room readings.
    amixer("CH0 Range", RANGE)
    amixer("MICFIL DC Remover Control", 0)

    rec = subprocess.Popen(
        ["arecord", "-q", "-D", "hw:CARD=%s,DEV=0" % CARD, "-f", "S32_LE",
         "-r", str(RATE), "-c", "1", "-t", "raw"],
        stdout=subprocess.PIPE)
    # One long-lived publisher; each line on its stdin is one MQTT message.
    pub = subprocess.Popen(["mosquitto_pub", "-l", "-t", TOPIC],
                           stdin=subprocess.PIPE, text=True)

    block_bytes = int(RATE * INTERVAL) * 4
    rec.stdout.read(int(RATE * SETTLE) * 4)

    while True:
        buf = rec.stdout.read(block_bytes)
        if len(buf) < block_bytes:
            sys.exit("arecord stopped")
        x = np.frombuffer(buf, dtype="<i4").astype(np.float64) / 2147483648.0
        rms = np.sqrt(np.mean((x - x.mean()) ** 2))
        level = 20.0 * np.log10(max(rms, 1e-9)) + CAL_DB
        pub.stdin.write("%.1f\n" % max(level, 0.0))
        pub.stdin.flush()
        if pub.poll() is not None:
            sys.exit("mosquitto_pub stopped")


if __name__ == "__main__":
    main()
