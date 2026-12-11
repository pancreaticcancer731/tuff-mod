package com.tuffmod;

import arc.graphics.Color;
import arc.math.geom.Vec3;
import arc.util.noise.Simplex;
import arc.math.Mathf;

import mindustry.type.Planet;
import mindustry.graphics.Shaders;
import mindustry.graphics.g3d.HexMesh;
import mindustry.graphics.g3d.HexMesher;
import mindustry.graphics.g3d.PlanetParams;

public class GrazerPlanetMesh extends HexMesh {

    private static final Color color1 = Color.valueOf("464444");
    private static final Color color2 = Color.valueOf("816760");
    private static final Color color3 = Color.valueOf("AD9787");
    private static final Color lightColor = Color.valueOf("52A7F6");

    public GrazerPlanetMesh(Planet planet) {
        super(planet, new HexMesher() {

            @Override
            public float getHeight(Vec3 position) {
                float broad = Simplex.noise3d(
                    13, 2, 0.5f, 2.0f,
                    5f + position.x,
                    5f + position.y,
                    5f + position.z
                ) - 0.5f;

                float rough = Simplex.noise3d(
                    19, 4, 0.55f, 5.0f,
                    5f + position.x,
                    5f + position.y,
                    5f + position.z
                ) - 0.5f;

                return 0.3f + broad * 0.4f + rough * 0.6f;
            }

            @Override
            public void getColor(Vec3 position, Color out) {

                float noise = Simplex.noise3d(
                    13, 3, 0.5f, 1.2f,
                    5f + position.x,
                    5f + position.y,
                    5f + position.z
                );

                float warpX = Simplex.noise3d(
                    21, 2, 0.5f, 1f,
                    5f + position.x * 1.2f,
                    5f + position.y * 1.2f,
                    5f + position.z * 1.2f
                );

                float warpY = Simplex.noise3d(
                    22, 2, 0.5f, 1f,
                    8f + position.x * 1.2f,
                    8f + position.y * 1.2f,
                    8f + position.z * 1.2f
                );

                float clay = Simplex.noise3d(
                    23, 2, 0.5f, 0.8f,
                    5f + position.x * 0.8f + warpX * 0.5f,
                    5f + position.y * 0.8f + warpY * 0.5f,
                    5f + position.z * 0.8f + warpX * 0.5f
                );

                float blendNoise = Simplex.noise3d(
                    24, 3, 0.5f, 1.5f,
                    12f + position.x * 1.5f,
                    12f + position.y * 1.5f,
                    12f + position.z * 1.5f
                );

                // Base terrain blending.
                float baseWidth = blendNoise * 0.34f;

                float baseBlend = Mathf.clamp(
                    (noise - (0.50f - baseWidth * 0.5f)) / Math.max(baseWidth, 0.001f)
                );

                baseBlend = baseBlend * baseBlend * (3f - 2f * baseBlend);

                out.set(color1).lerp(
                    color3,
                    baseBlend * (0.65f + blendNoise * 0.35f)
                );

                // Clay formation blending.
                float clayWidth = blendNoise * 0.33f;

                float clayBlend = Mathf.clamp(
                    (clay - (0.58f - clayWidth * 0.5f)) / Math.max(clayWidth, 0.001f)
                );

                clayBlend = clayBlend * clayBlend * (3f - 2f * clayBlend);

                out.lerp(
                    color2,
                    clayBlend * (0.55f + blendNoise * 0.45f)
                );

                // Additional irregular, solid clay formations.
                float patchWarpX = Simplex.noise3d(
                    25, 3, 0.55f, 1.3f,
                    5f + position.x * 1.2f,
                    5f + position.y * 1.2f,
                    5f + position.z * 1.2f
                );

                float patchWarpY = Simplex.noise3d(
                    26, 3, 0.55f, 1.3f,
                    8f + position.x * 1.2f,
                    8f + position.y * 1.2f,
                    8f + position.z * 1.2f
                );

                float patchWarpZ = Simplex.noise3d(
                    27, 3, 0.55f, 1.3f,
                    11f + position.x * 1.2f,
                    11f + position.y * 1.2f,
                    11f + position.z * 1.2f
                );

                float patches = Simplex.noise3d(
                    28, 4, 0.55f, 1.1f,
                    5f + position.x * 1.1f + (patchWarpX - 0.5f) * 0.7f,
                    5f + position.y * 1.1f + (patchWarpY - 0.5f) * 0.7f,
                    5f + position.z * 1.1f + (patchWarpZ - 0.5f) * 0.7f
                );

                if (patches > 0.57f) {
                    out.set(color2);
                }
            }

            @Override
            public void getEmissiveColor(Vec3 position, Color out) {

                float clusters = Simplex.noise3d(
                    31, 2, 0.5f, 2.5f,
                    5f + position.x * 3f,
                    5f + position.y * 3f,
                    5f + position.z * 3f
                );

                float spots = Simplex.noise3d(
                    32, 3, 0.5f, 8f,
                    5f + position.x * 12f,
                    5f + position.y * 12f,
                    5f + position.z * 12f
                );

                if (clusters > 0.53f && spots > 0.72f) {
                    out.set(lightColor).mul(0.65f + spots * 0.5f);
                }
            }

            @Override
            public boolean isEmissive() {
                return true;
            }

            @Override
            public boolean skip(Vec3 position) {
                return false;
            }

        }, 5, Shaders.planet);
    }

    @Override
    public void preRender(PlanetParams params) {
        super.preRender(params);
        Shaders.planet.emissive = true;
    }
}

