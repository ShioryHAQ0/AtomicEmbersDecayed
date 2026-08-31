package com.shiory.atomicembers.data;

import com.shiory.atomicembers.AtomicEmbers;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.LanguageProvider;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ModChineseLanguage extends LanguageProvider {
    public ModChineseLanguage(PackOutput output) {
        super(output, AtomicEmbers.MOD_ID, "zh_cn");
    }

    @Override
    protected void addTranslations() {
        String projectDir = System.getProperty("atomicembers.projectDir");
        if (projectDir == null) {
            throw new IllegalStateException("atomicembers.projectDir is required for language DataGen");
        }
        Path source = Path.of(projectDir, "src", "main", "datagen", "legacy", "zh_cn.lang");
        try {
            for (String line : Files.readAllLines(source, StandardCharsets.UTF_8)) {
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }
                int separator = line.indexOf('=');
                if (separator < 1) {
                    throw new IllegalArgumentException("Invalid legacy language line: " + line);
                }
                String key = line.substring(0, separator);
                String value = line.substring(separator + 1);
                // The modern provider supplies one shared key for both machine tutorials.
                if (key.equals("key.atomicembers.open_reactor_manual")) {
                    continue;
                }
                if (key.startsWith("fluid.")) {
                    String id = key.substring("fluid.".length());
                    if (id.equals("uranium")) {
                        continue;
                    }
                    add("fluid_type.atomicembers." + id, value);
                    add("block.atomicembers." + id, value);
                    add("item.atomicembers." + id + "_bucket", value + "桶");
                } else {
                    add(modernizeKey(key), value);
                }
            }
            add("config.jade.plugin_atomicembers.centrifuge_status", "混合离心机状态");
            add("tooltip.atomicembers.radiant_amulet.runes", "可容纳三组符文，符文效果可叠加。");
            add("tooltip.atomicembers.radiant_amulet.open",
                    "右键打开；佩戴时也可按吊坠快捷键打开。");
            add("tooltip.atomicembers.reactor_pump.header", "反应堆组件");
            add("tooltip.atomicembers.reactor_pump.description",
                    "接收余烬并被红石信号开启时，提供 %s mB/s 流量。");
            add("tooltip.atomicembers.reactor_pump.compatible", "可用于：");
            add("tooltip.atomicembers.reactor_pump.compatible.reactor", " 熔盐反应堆仓口");
            add("tooltip.atomicembers.geiger_counter",
                    "携带或作为饰品佩戴时，显示辐射率与指向流体的辐射。");
            add("tooltip.atomicembers.enchanted_geiger_counter",
                    "显示辐射率、指向流体的辐射以及累计剂量。");
            add("tooltip.atomicembers.golden_daisy",
                    "食用后清除 5% 累计剂量，并获得持续 1 分钟的 20% 辐射防护。");
            add("tooltip.atomicembers.enchanted_golden_daisy",
                    "食用后清除 20% 累计剂量，并获得持续 5 分钟的 80% 辐射防护。");
            add("tooltip.atomicembers.uranium_plate.protection",
                    "在黎明石砧上为护甲附加不占强化槽的辐射防护。");
            add("tooltip.atomicembers.decay_heart.heat",
                    "热量等级为 0：在黎明石砧上增加 500 热量。");
            add("tooltip.atomicembers.decay_heart.unquenchable",
                    "热量等级至少为 1：占用一个可用强化槽并附加不可熄灭。");
            add("key.atomicembers.open_reactor_manual", "打开机器教程");
            add("tooltip.atomicembers.centrifuge_core.role",
                    "混合离心机的主控、余烬输入点与主产物输出点。");
            add("tooltip.atomicembers.centrifuge_core.manual",
                    "悬停此物品并按 [%s] 打开离心机教程。");
            add("manual.atomicembers.centrifuge.layer", "结构层 %s / 3");
            add("manual.atomicembers.centrifuge.structure.legend", "组件");
            add("manual.atomicembers.centrifuge.structure.core", "离心机核心 x1");
            add("manual.atomicembers.centrifuge.structure.mixer", "混合离心机 x1");
            add("manual.atomicembers.centrifuge.structure.vessels", "流体容器 x4");
            add("manual.atomicembers.centrifuge.structure.separators", "地质分离机 x0-8");
            add("manual.atomicembers.centrifuge.page.overview.title", "混合离心机");
            add("manual.atomicembers.centrifuge.page.overview.body",
                    "混合离心机将余烬的混合器升级为按时加工的机器。它既能执行专用的多产物配方，也能代理普通余烬混合配方；普通混合配方耗时 1 秒。机器先接收原料，完成加工后才产出产品。");
            add("manual.atomicembers.centrifuge.page.structure.title", "搭建结构");
            add("manual.atomicembers.centrifuge.page.structure.body",
                    "把核心放在混合器上方，在混合器下端四周放置四个流体容器，再用工匠锤敲击核心。上面两层各有四个可选位置，均可放置任意一种地质分离机。");
            add("manual.atomicembers.centrifuge.page.inputs.title", "输入流体");
            add("manual.atomicembers.centrifuge.page.inputs.body",
                    "四个流体容器会合并为一个输入池。配方开始前会先模拟所有抽取；只有完整计划都能成功时才真正消耗流体。同种流体分布在多个容器时，按 x、z、y 坐标顺序固定抽取。");
            add("manual.atomicembers.centrifuge.page.processing.title", "加工过程");
            add("manual.atomicembers.centrifuge.page.processing.body",
                    "每种配方有各自的处理时间。核心工作时每 tick 消耗 %1$s 点余烬。原料被接收后，结构或流体变化不会取消任务；只有余烬不足会暂停。重新供应余烬即可从当前进度继续。");
            add("manual.atomicembers.centrifuge.page.outputs.title", "产物与分离机");
            add("manual.atomicembers.centrifuge.page.outputs.body",
                    "主产物只能从核心导出。任务开始时，每种副产物会完整分配给一台可选分离机。目标被拆除或失效时可改派给其他可用分离机；若原目标只是装满，则保持堵塞。待提交产物不会丢失，也不会继续消耗余烬。");
            add("manual.atomicembers.centrifuge.page.overclock.title", "超频");
            add("manual.atomicembers.centrifuge.page.overclock.body",
                    "任务开始时，若输入池中的材料足够执行至少 %2$s 次配方，便会自动进入超频。处理速度与余烬消耗同时乘以 %3$s，但只消耗本次任务所需的一份原料。");
            add("manual.atomicembers.centrifuge.page.status.title", "状态与排障");
            add("manual.atomicembers.centrifuge.page.status.body",
                    "核心最多储存 %4$s 点余烬和 8,000 mB 主产物。安装 Jade 后可查看当前产物、以秒显示的进度、超频状态和待机原因。排障时依次检查结构、配方原料、余烬、核心输出和分离机容量。");
            add("atomicembers.research.page.radiant_amulet", "光辉吊坠");
            add("atomicembers.research.page.radiant_amulet.title", "炼金术的最后之作");
            add("atomicembers.research.page.radiant_amulet.tags",
                    "光辉;吊坠;符文;余烬;饰品;Curio;");
            add("atomicembers.research.page.radiant_amulet.desc",
                    "余烬护符证明了饰品能够改变余烬的运用方式。光辉吊坠将这一思路继续推进：它可储存 12,000 点余烬，并容纳三组符文。同种符文叠得越多，效果越强，也会从吊坠中消耗余烬。上方符文依次提供触及、饱食、飞行、转化有害效果与生命力。");
            add("atomicembers.research.page.radiant_tyrfing", "光辉提尔锋");
            add("atomicembers.research.page.radiant_tyrfing.title", "超越剑刃的光");
            add("atomicembers.research.page.radiant_tyrfing.tags",
                    "光辉;提尔锋;剑;武器;炼金术;");
            add("atomicembers.research.page.radiant_tyrfing.desc",
                    "提尔锋早已能让护甲背叛它的主人，而光辉材料使这一原则进一步作用于血肉。普通攻击命中前，剑刃会先削去目标当前生命的 10%；随后的一击仍保留提尔锋面对护甲时的异常威力。");
        } catch (IOException exception) {
            throw new UncheckedIOException("Failed to read " + source, exception);
        }
    }

    private static String modernizeKey(String key) {
        if (key.startsWith("item.") && key.endsWith(".name")) {
            return "item.atomicembers." + key.substring(5, key.length() - 5);
        }
        if (key.startsWith("tile.") && key.endsWith(".name")) {
            return "block.atomicembers." + key.substring(5, key.length() - 5);
        }
        return key;
    }
}
