#!/bin/bash
# Launches the game with the mod, joins a world and toggles every hack.
cp ci/SmokeTest.java src/main/java/net/wurstclient/
python3 - <<'P'
p='src/main/java/net/wurstclient/mixin/TitleScreenMixin.java'
s=open(p,newline='').read()
a='private void onTick(CallbackInfo ci)'
i=s.index('{',s.index(a))
s=s[:i+1]+'\n\t\tnet.wurstclient.SmokeTest.onTitleTick();'+s[i+1:]
open(p,'w',newline='').write(s)
P
mkdir -p run results/screens
cat > run/options.txt <<'O'
onboardAccessibility:false
skipMultiplayerWarning:true
narrator:0
pauseOnLostFocus:false
renderDistance:5
simulationDistance:5
tutorialStep:none
soundCategory_master:0.0
O
export LIBGL_ALWAYS_SOFTWARE=1 DISPLAY=:99
Xvfb :99 -screen 0 1280x720x24 +extension GLX & sleep 3
( n=0; while sleep 6; do n=$((n+1)); import -window root -quality 80 "results/screens/$(printf %03d $n).jpg" 2>/dev/null; done ) & S=$!
timeout 600 ./gradlew runClient --stacktrace > results/client.log 2>&1
echo "exit $?" >> results/client.log
kill $S
cp run/logs/latest.log results/ 2>/dev/null
cp -r run/crash-reports results/ 2>/dev/null
grep SMOKE results/client.log | tail -5
true
