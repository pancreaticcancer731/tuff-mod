package com.tuffmod;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.math.geom.Geometry;
import mindustry.gen.Building;
import mindustry.graphics.Layer;
import mindustry.world.Tile;
import mindustry.world.blocks.production.BeamDrill;

import static mindustry.Vars.tilesize;

public class BeamDrillCrusher extends BeamDrill{

    public arc.graphics.g2d.TextureRegion rotatorBottomRegion;
    public arc.graphics.g2d.TextureRegion rotatorRegion;

    public float rotateSpeed = 2f;

    public BeamDrillCrusher(String name){
        super(name);
    }

    @Override
    public void load(){
        super.load();

        rotatorBottomRegion = Core.atlas.find(name + "-rotator-bottom");
        rotatorRegion = Core.atlas.find(name + "-rotator");
    }

    public class BeamDrillCrusherBuild extends BeamDrillBuild{

        public float totalTime;

        @Override
        public void updateTile(){
            super.updateTile();

            if(facingAmount > 0 && efficiency > 0){
                totalTime += edelta() * warmup;
            }
        }

        @Override
        public void draw(){
            super.draw();

            if(isPayload()) return;

            float ds = 0.6f;
            float dx = Geometry.d4x(rotation) * ds;
            float dy = Geometry.d4y(rotation) * ds;

            int bs = (rotation == 0 || rotation == 3) ? 1 : -1;

            for(int i = 0; i < size; i++){
                Tile wall = facing[i];

                if(wall == null) continue;

                int sign = i >= size / 2 && size % 2 == 0 ? -1 : 1;

                float vx = (wall.x - dx) * tilesize;
                float vy = (wall.y - dy) * tilesize;

                Draw.z(Layer.blockOver);

                Draw.rect(
                    rotatorBottomRegion,
                    vx,
                    vy,
                    totalTime * rotateSpeed * sign * bs
                );

                Draw.rect(rotatorRegion, vx, vy);
            }

            Draw.reset();
        }
    }
}
