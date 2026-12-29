package com.orrecipebookfix.smoke;

import java.util.*;
import java.util.concurrent.*;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.*;
import com.orrecipebookfix.finish.*;
import com.orrecipebookfix.finish.FinishTextureCache.AtlasSample;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Actual GPU atlas readback. Every pair is also drawn separately to supply two reference images. */
final class ViewProbe {
    static final int[] ids={8,11,12,14,15,16};
    static int step=-1,ticks;
    static boolean done;
    static final Map<String,byte[]> pixels=new ConcurrentHashMap<>();
    static int w,h,grid;
    static TextureAtlasSprite sprite;
    static int id;
    static TextureAtlasSprite lookup(String path){
        var loc=path.startsWith("originrealms:")?TextureAtlas.LOCATION_BLOCKS:TextureAtlas.LOCATION_ITEMS;
        var tex=(TextureAtlas)net.minecraft.client.Minecraft.getInstance().getTextureManager().getTexture(loc);
        var sprite=tex.getSprite(Identifier.parse(path));
        if(!sprite.contents().name().equals(Identifier.parse(path)))throw new AssertionError(path);
        System.out.println("PROBE "+path+" x="+Math.round(tex.getTexture().getWidth(0)*sprite.getU0())+" y="+Math.round(tex.getTexture().getHeight(0)*sprite.getV0()));
        return sprite;
    }
    static FinishFace face(int key){
        if(id==16)return new FinishFace(36/128f,24/128f,48/128f,36/128f,1,0,0,0,1,0,key);
        return new FinishFace(0,0,1,1,1,0,0,0,1,0,key);
    }
    static FinishView view(float x,float angle){
        float size=id==16?.75f:1f;
        var rot=new Matrix4f().rotateX(-angle).rotateY(angle*.7f);
        var n=rot.transformDirection(new Vector3f(0,0,1));
        new Matrix4f().perspective(1.2f,1.6f,.05f,128).transformDirection(n);
        var u=rot.transformDirection(new Vector3f(size,0,0));
        var v=rot.transformDirection(new Vector3f(0,-size,0));
        var o=new Vector3f(x,0,-4).fma(-.5f,u).fma(-.5f,v);
        return new FinishView(o.x,o.y,o.z,u.x,u.y,u.z,v.x,v.y,v.z,n.x,n.y,n.z);
    }
    static AtlasSample sample(int key,FinishView v){
        var stack=RenderSystem.getModelViewStack();
        stack.pushMatrix();
        try {
            if((step%3==2 || step>=18) && v==axisView)stack.rotateY(.86f);
            return Objects.requireNonNull(FinishTextureCache.INSTANCE.resolveView(sprite,id,face(key),v));
        }finally{stack.popMatrix();}
    }
    static FinishView axisView;
    static String mode(){return new String[]{"translate","rotate","axis"}[step%3];}
    static void read(String name,AtlasSample s){
        var gpu=net.minecraft.client.Minecraft.getInstance().getTextureManager().getTexture(s.texture()).getTexture();
        int dim=gpu.getWidth(0),x=Math.round(s.u0()*dim),y=Math.round(s.v0()*dim);
        int width=Math.round(s.u1()*dim)-x, height=Math.round(s.v1()*dim)-y;
        if(name.equals("A")){w=width;h=height;}
        if(w!=width||h!=height)throw new AssertionError("different resolutions");
        var device=RenderSystem.getDevice();
        int size=4*w*h;
        var dst=device.createBuffer(()->"view check",GpuBuffer.USAGE_MAP_READ|GpuBuffer.USAGE_COPY_DST,size);
        device.createCommandEncoder().copyTextureToBuffer(gpu,dst,0L,()->{
            try(var mapped=new GpuBufferSlice(dst,0L,size).map(true,false)){
                byte[] data=new byte[size];mapped.data().get(data);pixels.put(name,data);
            }finally{dst.close();}
        },0,x,y,w,h);
    }
    static int diff(String a,String b){
        byte[] x=pixels.get(a),y=pixels.get(b);int changed=0;
        for(int i=0;i<x.length;i+=4){
            for(int k=0;k<4;k++){
                if(Math.abs((x[i+k]&255)-(y[i+k]&255))>3){changed++;break;}
            }
        }
        return changed;
    }
    static String edges(String name){
        byte[] d=pixels.get(name); StringBuilder out=new StringBuilder();
        for(int[] p:new int[][]{{0,grid/2},{grid-1,grid/2},{grid/2,0},{grid/2,grid-1}}){
            int index=4*(((2*p[1]+1)*h/(2*grid))*w+(2*p[0]+1)*w/(2*grid));
            out.append((d[index]&255)>=180&&(d[index+1]&255)>=195&&(d[index+2]&255)>=200&&(d[index+3]&255)>=230?1:0);
        }
        return out.toString();
    }
    static final Map<Integer,TextureAtlasSprite> sprites=new HashMap<>();
    static TextureAtlasSprite source(int finish){
        return sprites.computeIfAbsent(finish,i->lookup(switch(i){
            case 15->"originrealms:block/misc_blocks/soap_bubble_test";
            case 16->"minecraft:custom/entities/pets/pet_horse/frozen_pegasus";
            case 11->"minecraft:custom/entities/crates/space_crate";
            default->"minecraft:custom/misc_items/cosmo_tokens/finish_token_layer";
        }));
    }
    static void test(){
        pixels.clear();id=ids[step/3];boolean moved=step%3==0;
        grid=id==16?12:id==11?64:16;
        sprite=source(id);
        FinishView a=view(moved?-2:0,0),b=view(moved?2:0,step%3==1?.81f:0);
        axisView=b;
        int k=step*10+1;
        var first=sample(k,a);var second=sample(k,b);
        var rev1=sample(k+1,b);var rev2=sample(k+1,a);
        var refA=sample(k+2,a);var refB=sample(k+3,b);
        read("A",first);read("B",second);read("rB",rev1);read("rA",rev2);
        read("refA",refA);read("refB",refB);
        System.out.println("PROBE id="+id+" mode="+mode()+" shared="+first.equals(second)+" reverseShared="+rev1.equals(rev2));
    }
    static void report(){
        int visible=0;
        var d=pixels.get("refA");for(int i=3;i<d.length;i+=4)if(d[i]!=0)visible++;
        System.out.println("PROBE result id="+id+" mode="+mode()+" visible="+visible+" total="+(w*h)
            +" refDifference="+diff("refA","refB")+" errorsAB="+diff("A","refA")+","+diff("B","refB")
            +" errorsBA="+diff("rB","refB")+","+diff("rA","refA")
            +(id<15?"":" edgesLRTB_AB="+edges("A")+","+edges("B")+" ref="+edges("refA")+","+edges("refB")));
        require(visible>0, "empty sample");
        require(diff("A","refA")==0 && diff("B","refB")==0 && diff("rB","refB")==0
                && diff("rA","refA")==0, "order changed " + mode());
    }
    static int last=-1,frames,clock,duplicates;
    static final FinishTextureCache cache(){return FinishTextureCache.INSTANCE;}
    static java.lang.reflect.Field field(String name)throws Exception{
        var f=FinishTextureCache.class.getDeclaredField(name);f.setAccessible(true);return f;
    }
    static int count()throws Exception{return ((Map<?,?>)field("slots").get(cache())).size();}
    static void require(boolean b,String s){if(!b)throw new AssertionError(s+" id="+id+" frame="+frames);}
    static void stress(net.minecraft.client.Minecraft mc)throws Exception{
        int frame=field("renderFrame").getInt(null);
        if(last==frame)return;
        last=frame;
        if(frames==0)cache().clear();
        if(frames==60){
            System.out.println("PROBE sweep frames=60 slots="+count()+" repeat="+duplicates+" sameAnimationTicks=30");
            cache().clear();require(count()==0,"clear");
            int whole=0;
            for(int i=1;i<=16;i++)if(cache().resolveAnimated(source(8),i,null, 1.0F)!=null)whole++;
            require(whole==16,"static");
            System.out.println("PROBE static="+whole);
            frames++;return;
        }
        if(frames==61){
            cache().clear();id=8;sprite=source(id);
            int n=0;
            while(n<400&&cache().resolveView(sprite,id,face(2),view(0,n*.005f))!=null)n++;
            require(n>1&&n<400,"overflow");
            System.out.println("PROBE deliberate fill count="+n+" slots="+count());
            frames++;return;
        }
        if(frames==62){
            require(count()==0,"pending reset");
            for(int i:ids){
                id=i;sprite=source(i);
                var p=sample(1,view(0,0));var q=sample(1,view(0,.4f));
                require(p!=q,"lost view after reset");
            }
            System.out.println("FIXTEST PASS views slots after reset=" + count());
            done = true;
            mc.stop();
            return;
        }
        var time=field("currentFrame");
        if(frames%2==0)clock=time.getInt(null);else time.setInt(null,clock);
        var set=new HashSet<AtlasSample>();
        for(int i:ids){
            id=i;sprite=source(i);
            float rot=frames/2*.015f;
            var inputs=new FinishView[]{view(-2,rot),view(2,rot),view(0,.7f+frames*.002f),view(0,-.7f-frames*.002f),view(-2,rot)};
            axisView=inputs[4];
            var samples=new AtlasSample[5];
            for(int k=0;k<5;k++){
                samples[k]=sample(11,inputs[k]);
                set.add(samples[k]);
            }
            require((samples[0]==samples[1])==(id<15),"translation");
            require((samples[0]!=samples[4])==(id==8||id==12),"axis");
            for(int k=4;k>=0;k--){
                require(sample(11,inputs[k])==samples[k],"reverse reuse");duplicates++;
            }
            require(set.add(sample(12,inputs[0])),"other face");
            require(set.add(Objects.requireNonNull(cache().resolveAnimated(sprite,id,null, 1.0F))),"static alias");
        }
        // 8/12 each have four distinct views, 11/14 three, 15/16 four; plus six separate faces and six static.
        require(set.size()==34&&count()==34,"unexpected growth "+count()+" or sharing "+set.size());
        frames++;
    }
    static void tick(net.minecraft.client.Minecraft mc) {
        if (done || !mc.isGameLoadFinished() || ++ticks < 8) return;
        try {
            if (ticks > 400) throw new AssertionError("timeout");
            if (step >= 18) {
                stress(mc);
                return;
            }
            if (step < 0) {
                FinishProbe.preparePipeline();
                require(ExternalShaderPipeline.isActive() && FinishResources.ready(), "inactive shaders");
            } else {
                if (pixels.size() < 6) return;
                report();
            }
            if (++step >= 3 * ids.length) return;
            if (step % 3 == 0) cache().clear();
            test();
        } catch (Throwable ex) {
            System.out.println("FIXTEST FAIL views " + ex);
            ex.printStackTrace();
            done = true;
            mc.stop();
        }
    }
}
