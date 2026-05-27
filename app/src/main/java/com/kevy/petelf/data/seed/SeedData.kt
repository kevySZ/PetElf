package com.kevy.petelf.data.seed

import com.kevy.petelf.data.local.entity.InventoryItemEntity
import com.kevy.petelf.data.local.entity.ItemDefinitionEntity
import com.kevy.petelf.data.local.entity.PetSpeciesEntity
import com.kevy.petelf.domain.model.CaptureToolRank
import com.kevy.petelf.domain.model.ItemCategory
import com.kevy.petelf.domain.model.ItemEffectType
import com.kevy.petelf.domain.model.PetAttribute

object SeedData {
    const val DEFAULT_SPECIES_ID = "P001"
    const val BASIC_CAPTURE_ITEM_ID = "tool_capture_basic"
    const val NORMAL_CAPTURE_ITEM_ID = "tool_capture_normal"
    const val ADVANCED_CAPTURE_ITEM_ID = "tool_capture_advanced"
    const val RARE_CAPTURE_ITEM_ID = "tool_capture_rare"
    const val BASIC_FOOD_ITEM_ID = "food_millet"

    val species: List<PetSpeciesEntity> = listOf(
        PetSpeciesEntity("P001", "绒耳团", "猫", "绒耳团", "绒耳灵", "云绒灵", 1, PetAttribute.NONE.name, 80, 5, 4, 50, 10, 20, "柔软亲近的桌面伙伴。"),
        PetSpeciesEntity("P002", "短尾啾", "狗", "短尾啾", "跃尾仔", "逐风犬", 1, PetAttribute.NONE.name, 85, 7, 3, 55, 10, 20, "总是想跟着你出门的小伙伴。"),
        PetSpeciesEntity("P003", "月芽团", "兔", "月芽团", "月耳灵", "眠月兽", 1, PetAttribute.NONE.name, 75, 4, 6, 52, 8, 25, "安静地陪在屏幕角落。"),
        PetSpeciesEntity("P004", "彩喙啾", "鹦鹉", "彩喙啾", "彩羽灵", "虹羽使", 2, PetAttribute.NONE.name, 70, 4, 8, 48, 7, 35, "喜欢用短句回应你的彩羽伙伴。"),
        PetSpeciesEntity("P005", "粟团团", "仓鼠", "粟团团", "藏粟仔", "囤宝灵", 1, PetAttribute.NONE.name, 90, 3, 4, 45, 12, 18, "擅长找到小零食。"),
        PetSpeciesEntity("P006", "慢壳仔", "乌龟", "慢壳仔", "青壳灵", "岩眠龟", 2, PetAttribute.NONE.name, 95, 5, 5, 42, 5, 30, "慢吞吞但非常可靠。"),
        PetSpeciesEntity("P007", "泡尾仔", "金鱼", "泡尾仔", "流鳞灵", "镜湖灵", 2, PetAttribute.NONE.name, 65, 3, 9, 46, 6, 35, "尾鳍像水纹一样轻轻晃动。"),
        PetSpeciesEntity("P008", "贴壁仔", "守宫", "贴壁仔", "星斑灵", "夜壁灵", 2, PetAttribute.NONE.name, 72, 6, 6, 44, 7, 40, "喜欢贴在屏幕边缘观察世界。"),
        PetSpeciesEntity("P009", "沙鬃仔", "鬃狮蜥", "沙鬃仔", "炽鬃灵", "岩鬃兽", 3, PetAttribute.NONE.name, 78, 8, 5, 40, 5, 45, "身上有暖沙一样的纹路。"),
        PetSpeciesEntity("P010", "隐彩仔", "变色龙", "隐彩仔", "变彩灵", "幻枝灵", 3, PetAttribute.NONE.name, 68, 5, 9, 38, 5, 50, "情绪变化时颜色会悄悄改变。"),
        PetSpeciesEntity("P011", "细鳞仔", "蛇", "细鳞仔", "游鳞灵", "雾鳞君", 3, PetAttribute.NONE.name, 70, 7, 8, 35, 4, 55, "安静又神秘的鳞片伙伴。"),
        PetSpeciesEntity("P012", "水冠仔", "六角恐龙", "水冠仔", "软冠灵", "澄冠兽", 3, PetAttribute.NONE.name, 82, 4, 10, 50, 6, 50, "头冠像清澈水草一样轻摆。"),
    )

    val itemDefinitions: List<ItemDefinitionEntity> = listOf(
        ItemDefinitionEntity(BASIC_FOOD_ITEM_ID, "香粟粒", ItemCategory.FOOD.name, "普通但安心的小食。", ItemEffectType.HUNGER.name, 20, null, null),
        ItemDefinitionEntity("food_sweet_leaf", "甜叶片", ItemCategory.FOOD.name, "带着清甜气味的叶片。", ItemEffectType.HUNGER.name, 30, null, null),
        ItemDefinitionEntity("manual_growth_1", "初级养成札记", ItemCategory.MANUAL.name, "增加少量经验。", ItemEffectType.EXPERIENCE.name, 10, null, null),
        ItemDefinitionEntity(BASIC_CAPTURE_ITEM_ID, "基础捕捉工具", ItemCategory.TOOL.name, "永久可用，成功率较低。", ItemEffectType.CAPTURE.name, 0, null, CaptureToolRank.BASIC.name),
        ItemDefinitionEntity(NORMAL_CAPTURE_ITEM_ID, "普通捕捉工具", ItemCategory.TOOL.name, "可使用十次。", ItemEffectType.CAPTURE.name, 0, CaptureToolRank.NORMAL.maxDurability, CaptureToolRank.NORMAL.name),
        ItemDefinitionEntity(ADVANCED_CAPTURE_ITEM_ID, "高级捕捉工具", ItemCategory.TOOL.name, "可使用五次。", ItemEffectType.CAPTURE.name, 0, CaptureToolRank.ADVANCED.maxDurability, CaptureToolRank.ADVANCED.name),
        ItemDefinitionEntity(RARE_CAPTURE_ITEM_ID, "稀有捕捉工具", ItemCategory.TOOL.name, "可使用三次。", ItemEffectType.CAPTURE.name, 0, CaptureToolRank.RARE.maxDurability, CaptureToolRank.RARE.name),
    )

    val initialInventory: List<InventoryItemEntity> = listOf(
        InventoryItemEntity("inv_food_millet", BASIC_FOOD_ITEM_ID, quantity = 5, durability = null),
        InventoryItemEntity("inv_capture_basic", BASIC_CAPTURE_ITEM_ID, quantity = 1, durability = null),
    )
}
