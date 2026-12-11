package com.tuffmod;

import arc.Events;
import arc.graphics.Color;
import arc.struct.Seq;
import arc.struct.StringMap;

import mindustry.mod.Mod;
import mindustry.Vars;
import mindustry.content.Items;
import mindustry.content.TechTree;
import mindustry.type.Planet;
import mindustry.type.SectorPreset;
import mindustry.type.ItemStack;
import mindustry.type.UnitType;
import mindustry.game.Objectives.Produce;
import mindustry.game.Team;
import mindustry.game.EventType.ModContentLoadEvent;
import mindustry.game.EventType.Trigger;
import mindustry.game.Schematic;
import mindustry.world.blocks.storage.CoreBlock;
import mindustry.world.blocks.defense.turrets.Turret;

public class TuffMod extends Mod {

    public static final Color tuffOutline = Color.valueOf("383245");

    public TuffMod() {

        Events.on(ModContentLoadEvent.class, event -> {

            // Mod unit outlines
            for (UnitType unit : Vars.content.units()) {
                if (unit.minfo.mod != null &&
                    unit.minfo.mod.name.equals("tuff-mod")) {

                    unit.outlineColor = tuffOutline;
                    unit.mechLegColor = tuffOutline;
                }
            }

            // Mod turret outlines
            for (var block : Vars.content.blocks()) {
                if (block instanceof Turret &&
                    block.minfo.mod != null &&
                    block.minfo.mod.name.equals("tuff-mod")) {

                    block.outlineColor = tuffOutline;
                }
            }

            // Grazer mesh
            Planet grazer = Vars.content.planets().find(
                p -> p.name.equals("tuff-mod-grazer")
            );

            if (grazer != null) {

                grazer.meshLoader = () -> {
                    return new GrazerPlanetMesh(grazer);
                };
            }
        });
    }

    @Override
    public void init() {

        // Team fixes
        Team.baseTeams[5] = Team.get(17);

        // Grazer
        Planet grazer = Vars.content.planets().find(
            p -> p.name.equals("tuff-mod-grazer")
        );

        if (grazer == null) return;

        // Core fix
        CoreBlock coreNode = (CoreBlock)Vars.content.blocks().find(
            b -> b.name.equals("tuff-mod-core-node")
        );

        if(coreNode != null && grazer.generator != null){
            grazer.defaultCore = coreNode;

            Seq<Schematic.Stile> tiles = new Seq<>();
            tiles.add(new Schematic.Stile(
                coreNode, 0, 0, null, (byte)0
            ));

            grazer.generator.defaultLoadout = new Schematic(
                tiles, new StringMap(), 1, 1
            );
        }

        // Rules
        grazer.ruleSetter = r -> {
            r.fog = true;
            r.staticFog = true;
            r.teams.get(Team.get(17)).aiCoreSpawn = false;
        };

        grazer.campaignRuleDefaults.fog = true;
        grazer.campaignRules.fog = true;
        Events.run(Trigger.update, () -> {
            if (Vars.state.isGame() &&
                Vars.state.rules.planet == grazer) {

                Vars.state.rules.teams.get(Team.get(17)).aiCoreSpawn = false;
            }
        });

        // Sectors
        SectorPreset root = Vars.content.sectors().find(
            p -> p.name.equals("tuff-mod-root")
        );

        SectorPreset windsweptDunes = Vars.content.sectors().find(
            p -> p.name.equals("tuff-mod-windswept-dunes")
        );

        if (root != null && windsweptDunes != null) {
            windsweptDunes.shieldSectors.add(root.sector);
        }

        if (grazer.techTree == null) return;

        // Tech tree
        TechTree.TechNode[] parent = {null};

        grazer.techTree.each(node -> {
            if (node.content.name.equals("tuff-mod-clay")) {
                parent[0] = node;
            }
        });

        if (parent[0] == null) return;

        boolean[] exists = {false};

        parent[0].each(node -> {
            if (node.content == Items.scrap) {
                exists[0] = true;
            }
        });

        if (exists[0]) return;

        TechTree.TechNode scrapNode = new TechTree.TechNode(
            parent[0],
            Items.scrap,
            ItemStack.empty
        );

        scrapNode.objectives.add(new Produce(Items.scrap));

        Items.scrap.shownPlanets.add(grazer);
    }
}

