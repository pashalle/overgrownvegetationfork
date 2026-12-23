package com.yayuy.overgrownvegetation.client;

import com.yayuy.overgrownvegetation.OvergrownVegetation;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.ArrayDeque;
import java.util.Iterator;

/** Client-only tracer particles for the turret's hitscan shots. */
@EventBusSubscriber(modid=OvergrownVegetation.MODID,bus=EventBusSubscriber.Bus.GAME,value=Dist.CLIENT)
public final class GunTracerRenderer {
    private record Tracer(Vec3 from,Vec3 to,long tick,double length) {}
    private static final ArrayDeque<Tracer> TRACERS=new ArrayDeque<>();
    public static void add(Vec3 from,Vec3 to,long gameTime) {
        if(TRACERS.size()>=512)TRACERS.pollFirst();
        TRACERS.addLast(new Tracer(from,to,gameTime,from.distanceTo(to)));
    }
    @SubscribeEvent public static void onClientTick(ClientTickEvent.Post event) {
        var mc=Minecraft.getInstance();
        if(mc.level==null){TRACERS.clear();return;}
        long now=mc.level.getGameTime();
        Iterator<Tracer> it=TRACERS.iterator();
        while(it.hasNext()){
            Tracer t=it.next();long age=now-t.tick();double travelled=age*3.0D;
            if(age>60||travelled>=t.length()){it.remove();continue;}
            double next=Math.min(t.length(),travelled+3.0D);
            int count=Math.max(1,(int)Math.ceil((next-travelled)/0.35D));
            for(int i=0;i<=count;i++){
                double d=travelled+(next-travelled)*i/count;
                Vec3 p=t.from().lerp(t.to(),d/Math.max(1.0E-6D,t.length()));
                mc.level.addParticle(ParticleTypes.CRIT,p.x,p.y,p.z,0,0,0);
            }
        }
    }
    @SubscribeEvent public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event){TRACERS.clear();}
    private GunTracerRenderer(){}
}
