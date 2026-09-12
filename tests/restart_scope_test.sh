#!/usr/bin/env bash
# Runs the production script with mocked process/root/signal commands; never kills a process.
set -eu
script="$(cd "$(dirname "$0")/.." && pwd)/app/src/main/assets/restart_scope.sh"
id() { echo "${MOCK_UID:-0}"; }
ps() {
    [ "$*" = '-A -o PID,NAME' ] || return 1
    [ "${FAIL_PS:-0}" = 0 ] || return 1
    if [ "${EMPTY_PS:-0}" = 1 ]; then echo 'PID NAME'; return; fi
    cat <<'PROCESSES'
PID NAME
1 com.android.systemui
101 com.android.systemui
102 com.android.systemui:plugin
103 com.android.bluetooth
104 com.xiaomi.bluetooth:service
105 com.milink.service
106 com.android.settings
107 com.android.systemui.fake
108 com.android.bluetooth.other
109 system_server
110 com.redwind.hyperorig
bad com.android.systemui
PROCESSES
}
kill() {
    [ "$1" = '-9' ] || return 1
    case "$2" in
        101|102|103|104|105|106) ;;
        *) echo "UNSAFE_TARGET:$2"; return 1 ;;
    esac
    [ "$2" != "${FAIL_PID:-none}" ] || return 1
    echo "MOCK_KILL:$2"
}
result=$( . "$script" )
[ "$(printf '%s\n' "$result" | grep -c '^MOCK_KILL:')" = 6 ]
[ "$(printf '%s\n' "$result" | grep -c '^RESTARTED:')" = 6 ]
! printf '%s\n' "$result" | grep -q UNSAFE_TARGET
printf '%s\n' "$result" | grep -qx COMPLETE
MOCK_UID=2000
if result=$( . "$script" ); then echo 'Expected root denial'; exit 1; fi
[ "$result" = ROOT_REQUIRED ]
MOCK_UID=0
EMPTY_PS=1
result=$( . "$script" )
[ "$result" = COMPLETE ]
EMPTY_PS=0
FAIL_PID=105
result=$( . "$script" )
printf '%s\n' "$result" | grep -qx 'FAILED:com.milink.service'
[ "$(printf '%s\n' "$result" | grep -c '^RESTARTED:')" = 5 ]
FAIL_PS=1
if result=$( . "$script" ); then echo 'Expected process listing failure'; exit 1; fi
[ -z "$result" ]
echo 'PASS: exact scope, subprocesses, unrelated processes, invalid PIDs, root denial, empty scope, partial failure, ps failure'
