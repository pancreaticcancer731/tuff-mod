package com.tuffmod;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.util.Eachable;
import arc.util.Time;

import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.units.BuildPlan;
import mindustry.world.blocks.units.UnitFactory;

public class RubbleUnitFactory extends UnitFactory {

    // Three production-stage textures
    public TextureRegion[] topRegions = new TextureRegion[3];

    public Effect outputEffect = Fx.none;

    public RubbleUnitFactory(String name) {
        super(name);

        buildType = RubbleUnitFactoryBuild::new;
    }

    @Override
    public void load() {
        super.load();

        // Load top textures
        topRegions[0] = Core.atlas.find(name + "-top-1");
        topRegions[1] = Core.atlas.find(name + "-top-2");
        topRegions[2] = Core.atlas.find(name + "-top-3");
    }

    @Override
    public TextureRegion[] icons() {
        return new TextureRegion[]{
            region,
            topRegions[0]
        };
    }

    @Override
    public void drawPlanRegion(BuildPlan plan, Eachable<BuildPlan> list) {
        Draw.rect(region, plan.drawx(), plan.drawy());
        Draw.rect(topRegions[0], plan.drawx(), plan.drawy());
    }

    public class RubbleUnitFactoryBuild extends UnitFactoryBuild {

        // Animation state
        public float basePulse = 0f;

        public boolean wasWorking;
        public boolean initialized = false;

        public int lastStage = 0;
        public int lastPlan = -2;

        @Override
        public void updateTile() {
            var previousPayload = payload;

            super.updateTile();

            if (payload != null && payload != previousPayload) {
                outputEffect.at(x, y);
            }

            // Check if factory is working
            boolean working =
                efficiency > 0f &&
                currentPlan != -1 &&
                payload == null &&
                team.activateUnitFactories();

            // Determine production stage
            float progress = Mathf.clamp(fraction());

            int stage;

            if (progress < 0.33f) {
                stage = 0;
            } else if (progress < 0.66f) {
                stage = 1;
            } else {
                stage = 2;
            }

            // Initialize animation state
            if (!initialized) {
                wasWorking = working;
                lastStage = stage;
                lastPlan = currentPlan;
                initialized = true;
            }
            // Detect changes
            else if (
                working != wasWorking ||
                stage != lastStage ||
                currentPlan != lastPlan
            ) {
                basePulse = 1f;
            }

            wasWorking = working;
            lastStage = stage;
            lastPlan = currentPlan;

            // Fade out base pulse
            basePulse = Math.max(
                0f,
                basePulse - Time.delta / 18f
            );
        }

        @Override
        public void draw() {

            // Base pulse: grows up to 8%
            float baseScale = 1f + basePulse * 0.08f;

            Draw.rect(
                region,
                x,
                y,
                region.width * Draw.scl * baseScale,
                region.height * Draw.scl * baseScale
            );

            // Determine production stage
            float progress = Mathf.clamp(fraction());

            int stage;

            if (progress < 0.33f) {
                stage = 0;
            } else if (progress < 0.66f) {
                stage = 1;
            } else {
                stage = 2;
            }

            // Check production state
            boolean working =
                efficiency > 0f &&
                currentPlan != -1 &&
                payload == null &&
                team.activateUnitFactories();

            // Top pulse: gently grows while working
            float topScale = working
                ? 1f + Mathf.absin(6f, 0.035f)
                : 1f;

            // Draw top texture
            Draw.rect(
                topRegions[stage],
                x,
                y,
                topRegions[stage].width * Draw.scl * topScale,
                topRegions[stage].height * Draw.scl * topScale
            );
        }
    }
}

