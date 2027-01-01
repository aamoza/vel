package com.example.model

/**
 * Full bilingual Persian (RTL) and English (LTR) text catalog for Velqora.
 */
object Localization {

    fun realmName(realmKey: String, lang: AppLanguage): String = if (lang == AppLanguage.FA) {
        when (realmKey) {
            "celestia" -> "باغ آسمانی سلستیا"
            "amber_canyon" -> "دره کهربایی"
            "lavender_veil" -> "پرده اسطوخودوس"
            "coral_reef" -> "مرجان‌سرای نور"
            "mint_sanctuary" -> "معبد نعنایی"
            "sapphire_depths" -> "اعماق یاقوت کبود"
            "prism_foundry" -> "کوره منشور"
            "aurora_spire" -> "برج شفق"
            "astral_archive" -> "بایگانی اختران"
            "velqora_citadel" -> "ارگ ولکورا"
            else -> realmKey
        }
    } else {
        when (realmKey) {
            "celestia" -> "Celestia Sanctuary"
            "amber_canyon" -> "Amber Canyon"
            "lavender_veil" -> "Lavender Veil"
            "coral_reef" -> "Coral Reef"
            "mint_sanctuary" -> "Mint Sanctuary"
            "sapphire_depths" -> "Sapphire Depths"
            "prism_foundry" -> "Prism Foundry"
            "aurora_spire" -> "Aurora Spire"
            "astral_archive" -> "Astral Archive"
            "velqora_citadel" -> "Velqora Citadel"
            else -> realmKey
        }
    }

    fun realmLore(realmId: Int, lang: AppLanguage): String = if (lang == AppLanguage.FA) {
        when (realmId) {
            1 -> "آغاز نور در باغ‌های معلق و بیداری نخستین منشور."
            2 -> "عبور از پل‌های رونی و آزادسازی سنگ‌های کهربا."
            3 -> "آینه‌های جادویی مسیر پرتوها را به سوی حقیقت بازتاب می‌دهند."
            4 -> "صدف‌های مرجانی راز موج‌های شفاف را نگه می‌دارند."
            5 -> "در این قلمرو، جاذبه به چپ می‌چرخد و جریان را دگرگون می‌کند."
            6 -> "یخ‌چال‌های کهن در برابر ترکیب‌های ویژه تسلیم می‌شوند."
            7 -> "در کوره منشور، کریستال‌ها رو به آسمان اوج می‌گیرند."
            8 -> "پرتوهای شفق در قفس‌های ستاره درخشان می‌رقصند."
            9 -> "توتم‌های باستانی بایگانی، قدرت نهایی را پاس می‌دارند."
            else -> "تاج منشورهای ولکورا در اوج ارگ منتظر توست."
        }
    } else {
        when (realmId) {
            1 -> "Light awakens across the floating crystal gardens."
            2 -> "Cross glowing rune bridges and free amber relics."
            3 -> "Enchanted mirrors bend beams toward hidden truth."
            4 -> "Hardened coral shells guard the luminous tide."
            5 -> "Here gravity bends left, reshaping every cascade."
            6 -> "Ancient glaciers yield only to prism mastery."
            7 -> "Inside the foundry, crystals ascend toward the sky."
            8 -> "Aurora beams dance behind golden star cages."
            9 -> "Three-hit archive totems guard the final seal."
            else -> "The Crown of Velqora awaits atop the Citadel."
        }
    }

    fun levelTierLabel(tier: LevelTier, lang: AppLanguage): String = if (lang == AppLanguage.FA) {
        when (tier) {
            LevelTier.STANDARD -> "معمولی"
            LevelTier.SPECIAL -> "چالش ویژه"
            LevelTier.HARD -> "مرحله سخت"
            LevelTier.BOSS -> "مرحله رئیس"
            LevelTier.FINALE -> "پایان قلمرو"
        }
    } else {
        when (tier) {
            LevelTier.STANDARD -> "Standard"
            LevelTier.SPECIAL -> "Special"
            LevelTier.HARD -> "Hard"
            LevelTier.BOSS -> "Boss"
            LevelTier.FINALE -> "Finale"
        }
    }

    fun goalLabel(goal: LevelGoal, lang: AppLanguage): String = if (lang == AppLanguage.FA) {
        when (goal.kind) {
            GoalKind.SCORE -> "امتیاز"
            GoalKind.CLEAR_OBSTACLES -> "موانع"
            GoalKind.ACTIVATE_SPECIALS -> "قدرت ویژه"
            GoalKind.COLOR_MATCH -> colorName(goal.color, lang)
        }
    } else {
        when (goal.kind) {
            GoalKind.SCORE -> "Score"
            GoalKind.CLEAR_OBSTACLES -> "Obstacles"
            GoalKind.ACTIVATE_SPECIALS -> "Specials"
            GoalKind.COLOR_MATCH -> colorName(goal.color, lang)
        }
    }

    fun colorName(color: CrystalColor?, lang: AppLanguage): String = if (lang == AppLanguage.FA) {
        when (color) {
            CrystalColor.TURQUOISE -> "فیروزه‌ای"
            CrystalColor.CORAL -> "مرجانی"
            CrystalColor.LAVENDER -> "یاسی"
            CrystalColor.AMBER -> "کهربایی"
            CrystalColor.MINT -> "نعنایی"
            CrystalColor.SAPPHIRE -> "کبود"
            null -> "همه"
        }
    } else {
        when (color) {
            CrystalColor.TURQUOISE -> "Turquoise"
            CrystalColor.CORAL -> "Coral"
            CrystalColor.LAVENDER -> "Lavender"
            CrystalColor.AMBER -> "Amber"
            CrystalColor.MINT -> "Mint"
            CrystalColor.SAPPHIRE -> "Sapphire"
            null -> "Any"
        }
    }

    fun boosterName(type: BoosterType, lang: AppLanguage): String = if (lang == AppLanguage.FA) {
        when (type) {
            BoosterType.EXTRA_MOVES -> "۵ حرکت اضافه"
            BoosterType.CRYSTAL_BOMB -> "بمب کریستالی"
            BoosterType.LIGHT_BEAM -> "پرتو نور"
            BoosterType.RAINBOW_CORE -> "منشور رنگین‌کمانی"
            BoosterType.SHUFFLE -> "چیدمان مجدد"
        }
    } else {
        when (type) {
            BoosterType.EXTRA_MOVES -> "+5 Moves"
            BoosterType.CRYSTAL_BOMB -> "Crystal Bomb"
            BoosterType.LIGHT_BEAM -> "Light Beam"
            BoosterType.RAINBOW_CORE -> "Rainbow Core"
            BoosterType.SHUFFLE -> "Shuffle"
        }
    }

    fun gravityLabel(dir: GravityDir, lang: AppLanguage): String = if (lang == AppLanguage.FA) {
        when (dir) {
            GravityDir.DOWN -> "جاذبه ↓"
            GravityDir.UP -> "جاذبه ↑"
            GravityDir.LEFT -> "جاذبه ←"
            GravityDir.RIGHT -> "جاذبه →"
        }
    } else {
        when (dir) {
            GravityDir.DOWN -> "Gravity ↓"
            GravityDir.UP -> "Gravity ↑"
            GravityDir.LEFT -> "Gravity ←"
            GravityDir.RIGHT -> "Gravity →"
        }
    }

    fun questTitle(def: DailyQuestDef, lang: AppLanguage): String = if (lang == AppLanguage.FA) {
        when (def.kind) {
            QuestKind.WIN_LEVELS -> "پیروزی در ${def.target} مرحله"
            QuestKind.MATCH_CRYSTALS -> "تطبیق ${def.target} کریستال"
            QuestKind.USE_SPECIALS -> "فعال‌سازی ${def.target} قدرت ویژه"
            QuestKind.EARN_STARS -> "کسب ${def.target} ستاره"
        }
    } else {
        when (def.kind) {
            QuestKind.WIN_LEVELS -> "Win ${def.target} levels"
            QuestKind.MATCH_CRYSTALS -> "Match ${def.target} crystals"
            QuestKind.USE_SPECIALS -> "Trigger ${def.target} specials"
            QuestKind.EARN_STARS -> "Earn ${def.target} stars"
        }
    }

    fun achievementTitle(def: AchievementDef, lang: AppLanguage): String = if (lang == AppLanguage.FA) {
        when (def.kind) {
            AchievementKind.REACH_LEVEL -> "رسیدن به مرحله ${def.target}"
            AchievementKind.TOTAL_STARS -> "کسب مجموعاً ${def.target} ستاره"
            AchievementKind.TOTAL_COMBOS -> "اجرای ${def.target} انفجار زنجیره‌ای"
            AchievementKind.REALMS_COMPLETED -> "تکمیل ${def.target} قلمرو"
            AchievementKind.BOSSES_DEFEATED -> "شکست ${def.target} مرحله رئیس"
        }
    } else {
        when (def.kind) {
            AchievementKind.REACH_LEVEL -> "Reach Level ${def.target}"
            AchievementKind.TOTAL_STARS -> "Earn ${def.target} total stars"
            AchievementKind.TOTAL_COMBOS -> "Trigger ${def.target} chain combos"
            AchievementKind.REALMS_COMPLETED -> "Complete ${def.target} realms"
            AchievementKind.BOSSES_DEFEATED -> "Defeat ${def.target} bosses"
        }
    }

    fun t(key: String, lang: AppLanguage): String = if (lang == AppLanguage.FA) fa(key) else en(key)

    private fun fa(key: String): String = when (key) {
        "play" -> "ادامه بازی"
        "realms" -> "نقشه قلمروها"
        "shop" -> "فروشگاه"
        "progress" -> "پاداش و مأموریت"
        "settings" -> "تنظیمات"
        "level" -> "مرحله"
        "moves" -> "حرکت"
        "time" -> "زمان"
        "score" -> "امتیاز"
        "gems" -> "جواهر منشور"
        "victory" -> "پیروزی درخشان!"
        "defeat" -> "حرکتی باقی نماند"
        "next_level" -> "مرحله بعد"
        "retry" -> "تلاش دوباره"
        "back" -> "بازگشت"
        "buy" -> "خرید"
        "claim" -> "دریافت"
        "claimed" -> "دریافت شد"
        "locked" -> "قفل"
        "daily_rewards" -> "جایزه روزانه"
        "daily_quests" -> "مأموریت‌های روزانه"
        "achievements" -> "دستاوردها"
        "collection" -> "مجموعه آثار قلمرو"
        "boosters" -> "تقویت‌کننده‌های جادویی"
        "reward_chest" -> "صندوق جایزه"
        "store_packs" -> "بسته‌های پرداخت درون‌برنامه‌ای"
        "music" -> "موسیقی"
        "sfx" -> "افکت‌های صوتی"
        "language" -> "زبان"
        "backup_status" -> "ذخیره امن آفلاین فعال"
        "reset_progress" -> "بازنشانی پیشرفت"
        "reset_confirm" -> "همه مراحل، جواهرات و ستاره‌ها پاک شوند؟"
        "cancel" -> "انصراف"
        "confirm" -> "تأیید"
        "hint" -> "راهنما"
        "shuffle" -> "چیدمان مجدد"
        "select_booster_target" -> "یک خانه روی صفحه را لمس کنید"
        "offline_badge" -> "۱۰۰٪ آفلاین • ۱۰۰۰ مرحله"
        "tutorial_tip" -> "دو کریستال مجاور را لمس یا جابه‌جا کنید تا ۳+ هم‌رنگ بسازید."
        "store_unconfigured" -> "درگاه پرداخت (مایکت / کافه‌بازار) هنوز پیکربندی نشده است. کلید RSA و شناسه محصولات را در تنظیمات انتشار وارد کنید."
        "nav_home" -> "خانه"
        "nav_map" -> "قلمروها"
        "nav_shop" -> "فروشگاه"
        "nav_hub" -> "پاداش"
        "day" -> "روز"
        "best" -> "بهترین"
        "stars" -> "ستاره"
        "complete" -> "تکمیل"
        "play_level" -> "شروع مرحله"
        "insufficient_gems" -> "جواهر منشور کافی نیست!"
        "bought_ok" -> "با موفقیت اضافه شد!"
        "chest_opened" -> "صندوق جایزه باز شد!"
        "shuffled_msg" -> "چیدمان جدید انجام شد!"
        "combo" -> "ترکیب"
        "chain" -> "زنجیره"
        "boss_badge" -> "رئیس"
        "remove_ads" -> "حذف تبلیغات (دائمی)"
        "store_adapter_note" -> "معماری آداپتور فروشگاه آماده اتصال به SDK رسمی مایکت و کافه‌بازار است. هیچ خرید جعلی تأیید نمی‌شود."
        "start_game" -> "شروع بازی"
        "gem_shop" -> "فروشگاه جواهرات"
        "sound_settings" -> "تنظیمات صدا"
        "tagline" -> "حماسه هزار منشور"
        "jump_current" -> "مرحله فعلی"
        "shrine_milestone" -> "زیارتگاه ویژه"
        "gate_milestone" -> "دروازه سخت"
        "boss_milestone" -> "دژ رئیس"
        "crown_milestone" -> "تاج قلمرو"
        "sound_on" -> "صدا روشن"
        "sound_off" -> "صدا خاموش"
        else -> key
    }

    private fun en(key: String): String = when (key) {
        "play" -> "Continue"
        "realms" -> "World Map"
        "shop" -> "Shop"
        "progress" -> "Rewards"
        "settings" -> "Settings"
        "level" -> "Level"
        "moves" -> "Moves"
        "time" -> "Time"
        "score" -> "Score"
        "gems" -> "Prism Gems"
        "victory" -> "Radiant Victory!"
        "defeat" -> "Out of Moves"
        "next_level" -> "Next Level"
        "retry" -> "Try Again"
        "back" -> "Back"
        "buy" -> "Buy"
        "claim" -> "Claim"
        "claimed" -> "Claimed"
        "locked" -> "Locked"
        "daily_rewards" -> "Daily Rewards"
        "daily_quests" -> "Daily Quests"
        "achievements" -> "Achievements"
        "collection" -> "Realm Artifacts"
        "boosters" -> "Magic Boosters"
        "reward_chest" -> "Reward Chest"
        "store_packs" -> "Store IAP Packs"
        "music" -> "Music"
        "sfx" -> "Sound FX"
        "language" -> "Language"
        "backup_status" -> "Verified offline backup active"
        "reset_progress" -> "Reset Progress"
        "reset_confirm" -> "Clear all levels, gems, and stars?"
        "cancel" -> "Cancel"
        "confirm" -> "Confirm"
        "hint" -> "Hint"
        "shuffle" -> "Shuffle"
        "select_booster_target" -> "Tap a tile on the board"
        "offline_badge" -> "100% Offline • 1,000 Levels"
        "tutorial_tip" -> "Swap two adjacent crystals to match 3 or more of the same color."
        "store_unconfigured" -> "Billing SDK (Myket / CafeBazaar) is not configured in this build. Add your real RSA public key and product SKUs before release."
        "nav_home" -> "Home"
        "nav_map" -> "Realms"
        "nav_shop" -> "Shop"
        "nav_hub" -> "Rewards"
        "day" -> "Day"
        "best" -> "Best"
        "stars" -> "Stars"
        "complete" -> "Done"
        "play_level" -> "Play Level"
        "insufficient_gems" -> "Not enough Prism Gems!"
        "bought_ok" -> "Added to inventory!"
        "chest_opened" -> "Reward chest opened!"
        "shuffled_msg" -> "Board shuffled!"
        "combo" -> "Combo"
        "chain" -> "Chain"
        "boss_badge" -> "Boss"
        "remove_ads" -> "Remove Ads (Permanent)"
        "store_adapter_note" -> "Replaceable StoreBillingAdapter is ready for official Myket and CafeBazaar SDKs. Unverified purchases are never granted."
        "start_game" -> "Start Game"
        "gem_shop" -> "Gem Shop"
        "sound_settings" -> "Sound Settings"
        "tagline" -> "Saga of a Thousand Prisms"
        "jump_current" -> "Current Level"
        "shrine_milestone" -> "Special Shrine"
        "gate_milestone" -> "Crystal Gate"
        "boss_milestone" -> "Boss Citadel"
        "crown_milestone" -> "Realm Crown"
        "sound_on" -> "Sound On"
        "sound_off" -> "Sound Off"
        else -> key
    }
}
