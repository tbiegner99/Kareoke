# Backup: Kareoke build found on the second Onn TV (July 15 2026)

This APK was installed on the second Onn device but its source was never committed
(Change Room, Source, QR Join Room). Backed up before replacing it with the current build.

Restore:

    cat kareoke-onn-device2-2026-07-15.apk.gz.part-* | gunzip > kareoke-old.apk
    shasum -a 256 kareoke-old.apk   # must match sha256.txt

Signed with a different key than this repo's builds: uninstall before installing over a current build.
