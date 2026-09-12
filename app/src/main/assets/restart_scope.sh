#!/system/bin/sh
# Fixed module scope. Never force-stop packages or match unrelated process names.
if [ "$(id -u)" != "0" ]; then
    echo ROOT_REQUIRED
    exit 1
fi
processes="$(ps -A -o PID,NAME)" || exit 2
printf '%s\n' "$processes" | while read -r pid name rest; do
    case "$pid" in ''|*[!0-9]*) continue ;; esac
    [ "$pid" -gt 1 ] || continue
    case "$name" in
        com.android.bluetooth|com.android.bluetooth:*|\
        com.xiaomi.bluetooth|com.xiaomi.bluetooth:*|\
        com.milink.service|com.milink.service:*|\
        com.android.settings|com.android.settings:*|\
        com.android.systemui|com.android.systemui:*)
            if kill -9 "$pid"; then
                echo "RESTARTED:$name"
            else
                echo "FAILED:$name"
            fi
            ;;
    esac
done
echo COMPLETE
