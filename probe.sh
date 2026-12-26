jar=$(find ~/.gradle/caches .gradle -name 'minecraft-merged-1.21.11*v2.jar' | head -1)
javap -p -c -classpath $jar net.minecraft.client.render.entity.model.EndCrystalEntityModel | grep -A60 'setAngles(net.minecraft.client.render.entity.state.EndCrystalEntityRenderState)' | head -60
javap -p -classpath $jar net.minecraft.client.render.command.RenderCommandQueue | grep -i submitModel
javap -p -c -classpath $jar net.minecraft.client.render.command.RenderCommandQueue | grep -A20 'default <S> void submitModel'
