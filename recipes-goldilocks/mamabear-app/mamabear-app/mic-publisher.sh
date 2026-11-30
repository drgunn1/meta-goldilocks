#!/bin/sh
#
# Publish the microphone sound level to MQTT (sensors/microphone).
# The measurement is done in mic-level.py; settings in /etc/default/mamabear-mic.

exec python3 /opt/mamabear/bin/mic-level.py
