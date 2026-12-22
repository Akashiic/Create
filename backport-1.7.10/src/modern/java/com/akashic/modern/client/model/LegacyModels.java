package com.akashic.modern.client.model;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBat;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelBlaze;
import net.minecraft.client.model.ModelChicken;
import net.minecraft.client.model.ModelCreeper;
import net.minecraft.client.model.ModelDragon;
import net.minecraft.client.model.ModelGhast;
import net.minecraft.client.model.ModelHorse;
import net.minecraft.client.model.ModelIronGolem;
import net.minecraft.client.model.ModelMagmaCube;
import net.minecraft.client.model.ModelOcelot;
import net.minecraft.client.model.ModelPig;
import net.minecraft.client.model.ModelQuadruped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelCow;
import net.minecraft.client.model.ModelSilverfish;
import net.minecraft.client.model.ModelSlime;
import net.minecraft.client.model.ModelSnowMan;
import net.minecraft.client.model.ModelSpider;
import net.minecraft.client.model.ModelSquid;
import net.minecraft.client.model.ModelVillager;
import net.minecraft.client.model.ModelWither;
import net.minecraft.client.model.ModelWolf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

import com.akashic.modern.client.model.geom.ModelPart;

/**
 * Embrulha os modelos do 1.7.10 dando às partes os nomes que elas têm no jogo moderno. Partes que lá são privadas são
 * achadas pela ordem em que o modelo as cria.
 */
public final class LegacyModels {

    private static final Map<ModelBase, EntityModel<?>> CACHE = new WeakHashMap<>();
    /** Nomes que os modelos de outros mods costumam pôr antes do nome da parte. */
    private static final List<String> PART_NAMES = List.of("head", "body", "neck", "tail", "arms");

    private LegacyModels() {}

    public static EntityModel<?> of(ModelBase legacy) {
        EntityModel<?> model = CACHE.get(legacy);
        if (model == null) CACHE.put(legacy, model = wrap(legacy));
        return model;
    }

    @SuppressWarnings("unchecked")
    public static <T extends EntityLivingBase> PlayerModel<T> ofPlayer(ModelBiped legacy) {
        EntityModel<?> model = CACHE.get(legacy);
        if (!(model instanceof PlayerModel)) CACHE.put(legacy, model = new PlayerModel<T>(legacy));
        return (PlayerModel<T>) model;
    }

    private static EntityModel<?> wrap(ModelBase model) {
        return switch (model) {
            case ModelBiped m -> new HumanoidModel<>(m);
            case ModelPig m -> quadruped(m, 4, 4);
            case ModelCow m -> quadruped(m, 8, 6);
            case ModelQuadruped m -> quadruped(m, 8, 4);
            case ModelChicken m -> new AgeableListModel<Entity>(
                m,
                false,
                5,
                2,
                List.of(ModelPart.of(m.head), ModelPart.of(m.bill), ModelPart.of(m.chin)),
                List.of(
                    ModelPart.of(m.body),
                    ModelPart.of(m.rightLeg),
                    ModelPart.of(m.leftLeg),
                    ModelPart.of(m.rightWing),
                    ModelPart.of(m.leftWing)));
            case ModelWolf m -> wolf(m);
            case ModelOcelot m -> new AgeableListModel<Entity>(m, true, 10, 4, List.of(created(m, 0)), List.of(created(m, 1)));
            case ModelHorse m -> horse(m);
            case ModelVillager m -> tree(
                m,
                "head",
                m.villagerHead,
                "body",
                m.villagerBody,
                "arms",
                m.villagerArms,
                "right_leg",
                m.rightVillagerLeg,
                "left_leg",
                m.leftVillagerLeg);
            case ModelIronGolem m -> tree(
                m,
                "head",
                m.ironGolemHead,
                "body",
                m.ironGolemBody,
                "right_arm",
                m.ironGolemRightArm,
                "left_arm",
                m.ironGolemLeftArm,
                "right_leg",
                m.ironGolemRightLeg,
                "left_leg",
                m.ironGolemLeftLeg);
            case ModelSnowMan m -> tree(
                m,
                "head",
                m.head,
                "upper_body",
                m.body,
                "lower_body",
                m.bottomBody,
                "right_arm",
                m.rightHand,
                "left_arm",
                m.leftHand);
            case ModelCreeper m -> tree(
                m,
                "head",
                m.head,
                "body",
                m.body,
                "right_hind_leg",
                m.leg1,
                "left_hind_leg",
                m.leg2,
                "right_front_leg",
                m.leg3,
                "left_front_leg",
                m.leg4);
            case ModelSpider m -> tree(m, "head", m.spiderHead, "body0", m.spiderNeck, "body1", m.spiderBody);
            case ModelBat m -> tree(m, "head", box(m, 0), "body", box(m, 3));
            case ModelBlaze m -> tree(m, "head", box(m, m.boxList.size() - 1));
            case ModelGhast m -> tree(m, "body", box(m, 0));
            case ModelSquid m -> tree(m, "body", box(m, 0));
            // Com olhos, o modelo cria um corpo grande, joga fora e cria o pequeno.
            case ModelSlime m -> tree(m, "cube", box(m, m.boxList.size() > 1 ? 1 : 0));
            case ModelMagmaCube m -> numbered(m, "cube", 0, 8);
            case ModelSilverfish m -> numbered(m, "segment", 0, 7);
            case ModelWither m -> tree(
                m,
                "shoulders",
                box(m, 0),
                "ribcage",
                box(m, 1),
                "tail",
                box(m, 2),
                "center_head",
                box(m, 3),
                "right_head",
                box(m, 4),
                "left_head",
                box(m, 5));
            case ModelDragon m -> new HierarchicalModel<>(m, Map.of());
            default -> byFieldNames(model);
        };
    }

    private static ModelRenderer box(ModelBase model, int index) {
        return (ModelRenderer) model.boxList.get(index);
    }

    private static ModelPart created(ModelBase model, int index) {
        return ModelPart.of(box(model, index));
    }

    private static EntityModel<?> quadruped(ModelQuadruped m, float babyY, float babyZ) {
        return new AgeableListModel<Entity>(
            m,
            false,
            babyY,
            babyZ,
            List.of(ModelPart.of(m.head)),
            List.of(
                ModelPart.of(m.body),
                ModelPart.of(m.leg1),
                ModelPart.of(m.leg2),
                ModelPart.of(m.leg3),
                ModelPart.of(m.leg4)));
    }

    /** No jogo moderno a cabeça que se vê é uma parte presa à que gira. */
    private static EntityModel<?> wolf(ModelWolf m) {
        ModelPart head = ModelPart.of(m.wolfHeadMain);
        ModelPart visible = new ModelPart(head.cubes, Map.of());
        // A caixa do 1.7.10 fica um ponto à esquerda da moderna em relação ao eixo.
        visible.x = -1;
        return new AgeableListModel<Entity>(
            m,
            false,
            5,
            2,
            List.of(ModelPart.of(m.wolfHeadMain, Map.of("real_head", visible))),
            List.of(
                ModelPart.of(m.wolfBody),
                ModelPart.of(m.wolfLeg1),
                ModelPart.of(m.wolfLeg2),
                ModelPart.of(m.wolfLeg3),
                ModelPart.of(m.wolfLeg4)));
    }

    /** O pescoço do 1.7.10 não carrega a cabeça, mas as duas giram juntas e no mesmo eixo. */
    private static EntityModel<?> horse(ModelHorse m) {
        ModelPart head = null, body = created(m, 0);
        for (Object o : m.boxList) {
            ModelPart part = ModelPart.of((ModelRenderer) o);
            if (part.cubes.isEmpty()) continue;
            ModelPart.Cube cube = part.cubes.get(0);
            boolean neck = cube.maxX - cube.minX == 4 && cube.maxY - cube.minY == 14;
            if (neck) head = part;
        }
        return new AgeableListModel<Entity>(m, false, 0, 0, head == null ? List.of() : List.of(head), List.of(body));
    }

    private static EntityModel<?> tree(ModelBase model, Object... namesAndParts) {
        Map<String, ModelPart> parts = new LinkedHashMap<>();
        for (int i = 0; i < namesAndParts.length; i += 2)
            parts.put((String) namesAndParts[i], ModelPart.of((ModelRenderer) namesAndParts[i + 1]));
        return new HierarchicalModel<>(model, parts);
    }

    private static EntityModel<?> numbered(ModelBase model, String name, int first, int count) {
        Map<String, ModelPart> parts = new LinkedHashMap<>();
        for (int i = 0; i < count; i++) parts.put(name + i, created(model, first + i));
        return new HierarchicalModel<>(model, parts);
    }

    /** Modelos de outros mods: o campo {@code zorgHead} vira a parte {@code head}. */
    private static EntityModel<?> byFieldNames(ModelBase model) {
        Map<String, ModelPart> parts = new LinkedHashMap<>();
        for (Class<?> c = model.getClass(); c != ModelBase.class; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !ModelRenderer.class.isAssignableFrom(field.getType()))
                    continue;
                String name = partName(field.getName());
                if (parts.containsKey(name)) continue;
                try {
                    field.setAccessible(true);
                    if (field.get(model) instanceof ModelRenderer part) parts.put(name, ModelPart.of(part));
                } catch (ReflectiveOperationException | RuntimeException e) {
                    // Parte que não dá para ler só fica sem nome.
                }
            }
        }
        return new HierarchicalModel<>(model, parts);
    }

    private static String partName(String field) {
        String lower = field.toLowerCase(Locale.ROOT);
        for (String known : PART_NAMES) if (lower.endsWith(known)) return known;
        return lower;
    }
}
