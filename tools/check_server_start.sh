#!/bin/sh
# Starts a dedicated server with the mod and no client class, and stops it when it is ready.
# The check fails if the server does not get ready, or if its log has an error of a missing class.
# Run it from the root of the repository.
# A dedicated server starts only after a human accepts the Minecraft EULA. This script does not accept it.
# To accept it, write the line eula=true in build/run/serverStart/eula.txt.
set -u
dir=build/run/serverStart
mkdir -p "$dir"
if ! grep -q '^eula=true' "$dir/eula.txt" 2>/dev/null; then
	echo "Write eula=true in $dir/eula.txt to accept the Minecraft EULA, then run this check again."
	exit 2
fi
printf 'online-mode=false\nlevel-type=minecraft\\:flat\nspawn-protection=0\n' > "$dir/server.properties"
fifo=$(mktemp -u)
mkfifo "$fifo"
log=$(mktemp)
./gradlew runServerStart --args=nogui -q < "$fifo" > "$log" 2>&1 &
gradle=$!
exec 3> "$fifo"
ready=0
i=0
while [ $i -lt 600 ]; do
	if grep -q 'Done (' "$log"; then
		ready=1
		break
	fi
	if ! kill -0 $gradle 2>/dev/null; then
		break
	fi
	sleep 1
	i=$((i + 1))
done
if [ $ready -eq 1 ]; then
	echo stop >&3
fi
exec 3>&-
wait $gradle
status=$?
rm -f "$fifo"
missing=$(grep -c 'NoClassDefFoundError\|ClassNotFoundException' "$log")
grep 'Done (\|On the Origin of Spawns starts\|Stopping server\|NoClassDefFoundError\|ClassNotFoundException' "$log"
rm -f "$log"
if [ $ready -eq 1 ] && [ "$missing" -eq 0 ] && [ $status -eq 0 ]; then
	echo "The server started and stopped with the mod."
	exit 0
fi
echo "The server check failed: ready=$ready, missing classes=$missing, exit=$status."
exit 1
