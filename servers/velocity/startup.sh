#!/usr/bin/env sh

while [ true ]; do
	git fetch origin
	git reset --hard origin/master
    java -Xms1536M -Xmx1536M -XX:+AlwaysPreTouch -XX:+ParallelRefProcEnabled -XX:+UnlockExperimentalVMOptions -XX:+UseG1GC -XX:G1HeapRegionSize=4M -XX:MaxInlineLevel=15 -jar velocity-3.4.0-SNAPSHOT-463.jar  
    echo Server restarting...
    echo Press CTRL + C to stop.
done
