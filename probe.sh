./gradlew --version >/dev/null 2>&1
jar=$(for f in $(find ~/.gradle/caches .gradle -name '*.jar' | grep -i minecraft); do unzip -l $f 2>/dev/null | grep -q net/minecraft/client/render/entity/EndCrystalEntityRenderer.class && echo $f; done | head -1)
echo "JAR $jar"
unzip -Z1 $jar | grep -E '(EndCrystal[A-Za-z]*(Renderer|RenderState|Model)|InGameOverlayRenderer|SkyRendering|SkyRenderState|fog/FogRenderer|attribute/[A-Za-z]*(Access|Attributes)|client/world/ClientWorld)[^/]*\.class$' | sed 's/\.class$//' > classes
for c in $(cat classes) net/minecraft/client/render/GameRenderer net/minecraft/client/particle/ParticleManager net/minecraft/client/render/item/HeldItemRenderer net/minecraft/client/gui/hud/InGameHud net/minecraft/client/Mouse net/minecraft/world/World net/minecraft/client/render/WorldRenderer; do
  echo "=================== $c"; javap -p -s -classpath $jar "${c//\//.}" | grep -v '^ *descriptor' | grep -iE 'class|render|sky|fog|color|time|rain|tilt|particle|press|onMouse|crosshair|getValue|get\(|getAttribute' ; done
for c in EndCrystalEntityRenderer InGameOverlayRenderer; do p=$(grep "/$c$" classes); echo "=================== BYTECODE $c"; javap -p -c -classpath $jar "${p//\//.}"; done
p=net.minecraft.client.render.fog.FogRenderer; echo "=== BYTECODE FOG"; javap -p -c -classpath $jar $p | grep -A150 'applyFog(' | head -200
