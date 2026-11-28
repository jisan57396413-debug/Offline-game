package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GoldMedal
import com.example.ui.theme.NeonLime
import com.example.ui.theme.TacticalAmber

enum class GameCategory(val labelBn: String, val labelEn: String) {
    ALL("সব গেম", "All Games"),
    BATTLE_ROYALE("ব্যাটল রয়্যাল ও শ্যুটার", "Battle & Shooter"),
    ACTION_RACING("রেসিং ও অ্যাকশন", "Racing & Action"),
    ARCADE_BRAIN("আর্কেড ও ব্রেইন", "Arcade & Brain")
}

enum class GameId(val routeKey: String) {
    DROP_ZONE_ROYALE("drop_zone_royale"),
    SNIPER_STRIKE("sniper_strike"),
    SQUAD_CLASH("squad_clash"),
    TURBO_DRIFT("turbo_drift"),
    CYBER_SNAKE("cyber_snake"),
    NEON_2048("neon_2048"),
    TICTACTOE_AI("tictactoe_ai");

    companion object {
        fun fromKey(key: String?): GameId =
            entries.firstOrNull { it.routeKey == key } ?: DROP_ZONE_ROYALE
    }
}

data class OfflineGameInfo(
    val id: GameId,
    val titleBn: String,
    val titleEn: String,
    val subtitleBn: String,
    val subtitleEn: String,
    val styleBadgeBn: String,
    val styleBadgeEn: String,
    val category: GameCategory,
    val botCountLabelBn: String,
    val botCountLabelEn: String,
    val howToPlayBn: String,
    val howToPlayEn: String,
    @DrawableRes val bannerRes: Int,
    val accentColor: Color,
    val isFeatured: Boolean = false
)

object GameCatalog {
    val games: List<OfflineGameInfo> = listOf(
        OfflineGameInfo(
            id = GameId.DROP_ZONE_ROYALE,
            titleBn = "ড্রপ জোন রয়্যাল",
            titleEn = "Drop Zone Royale",
            subtitleBn = "১৬ জনের অফলাইন ব্যাটল রয়্যাল — সেফ জোন বাঁচিয়ে শেষ পর্যন্ত টিকে থাকো!",
            subtitleEn = "16-player offline Battle Royale — survive the shrinking zone & outlast AI bots!",
            styleBadgeBn = "ব্যাটল রয়্যাল স্টাইল",
            styleBadgeEn = "Battle Royale Style",
            category = GameCategory.BATTLE_ROYALE,
            botCountLabelBn = "১৫টি AI বট",
            botCountLabelEn = "15 AI Bots",
            howToPlayBn = "বাম পাশের জয়স্টিক দিয়ে নড়ো, FIRE চেপে গুলি করো, DASH দিয়ে ডজ করো এবং মেডকিট তুলে হিল করো।",
            howToPlayEn = "Use left joystick to move, tap FIRE to shoot nearest threat, DASH to dodge, and grab Medkits.",
            bannerRes = R.drawable.img_banner_royale_1795878228777,
            accentColor = TacticalAmber,
            isFeatured = true
        ),
        OfflineGameInfo(
            id = GameId.SNIPER_STRIKE,
            titleBn = "স্নাইপার স্ট্রাইক অপস",
            titleEn = "Sniper Strike Ops",
            subtitleBn = "নাইট আউটপোস্টে ট্যাকটিক্যাল স্নাইপার মিশন ও হেডশট চ্যালেঞ্জ।",
            subtitleEn = "Tactical night outpost sniper mission with 2x/4x zoom scope and AI hostiles.",
            styleBadgeBn = "ট্যাকটিক্যাল স্নাইপার",
            styleBadgeEn = "Tactical Sniper",
            category = GameCategory.BATTLE_ROYALE,
            botCountLabelBn = "স্মার্ট কভার বট",
            botCountLabelEn = "Smart Cover Bots",
            howToPlayBn = "স্ক্রিনে ড্র্যাগ করে টার্গেট করো, ZOOM বাটনে জুম করো, শত্রু বের হলে FIRE চাপো!",
            howToPlayEn = "Drag to aim, toggle ZOOM for 2x/4x magnification, and tap FIRE when enemies peek.",
            bannerRes = R.drawable.img_banner_sniper_1795878229754,
            accentColor = CyberCyan
        ),
        OfflineGameInfo(
            id = GameId.SQUAD_CLASH,
            titleBn = "স্কোয়াড ক্ল্যাশ ৪v৪",
            titleEn = "Squad Clash 4v4",
            subtitleBn = "কভার নিয়ে দ্রুতগতির রাউন্ড-ভিত্তিক ফায়ারফাইট ও গ্রেনেড স্ট্রাইক!",
            subtitleEn = "Fast cover-based round shootout against tactical AI squad bots.",
            styleBadgeBn = "ক্ল্যাশ স্কোয়াড স্টাইল",
            styleBadgeEn = "Clash Squad Style",
            category = GameCategory.BATTLE_ROYALE,
            botCountLabelBn = "স্কোয়াড বট",
            botCountLabelEn = "AI Tactical Squad",
            howToPlayBn = "বাম/মাঝ/ডান কভার বেছে নাও, PEEK & FIRE চেপে শত্রু ঘায়েল করো, গ্রেনেড ব্যবহার করো।",
            howToPlayEn = "Switch between 3 cover lanes, hold PEEK & FIRE to eliminate bots, and throw EMP grenades.",
            bannerRes = R.drawable.img_banner_royale_1795878228777,
            accentColor = NeonLime
        ),
        OfflineGameInfo(
            id = GameId.TURBO_DRIFT,
            titleBn = "টার্বো স্ট্রিট ড্রিফট",
            titleEn = "Turbo Street Drift",
            subtitleBn = "নিয়ন হাইওয়েতে AI রেসারদের পেছনে ফেলে নাইট্রো স্পিডে এগিয়ে যাও!",
            subtitleEn = "Overtake rival AI racers on a midnight neon highway with Nitro boost.",
            styleBadgeBn = "হাইওয়ে রেসিং",
            styleBadgeEn = "Highway Racing",
            category = GameCategory.ACTION_RACING,
            botCountLabelBn = "রাইভাল AI কার",
            botCountLabelEn = "Rival AI Cars",
            howToPlayBn = "বাম বা ডান বাটনে লেন বদলাও, কয়েন ও নাইট্রো তোলো, স্পিডের জন্য NITRO চাপো।",
            howToPlayEn = "Tap Left/Right or drag to steer lanes, collect fuel orbs, and trigger NITRO boost.",
            bannerRes = R.drawable.img_banner_racing_1795878229964,
            accentColor = CyberCyan
        ),
        OfflineGameInfo(
            id = GameId.CYBER_SNAKE,
            titleBn = "সাইবার স্নেক অ্যারেনা",
            titleEn = "Cyber Snake Arena",
            subtitleBn = "স্লাইদার-স্টাইল অফলাইন অ্যারেনায় ৬টি AI স্নেককে হারিয়ে শীর্ষে যাও!",
            subtitleEn = "Slither-style arena battle against 6 AI rival snakes — cut them off to grow!",
            styleBadgeBn = "অ্যারেনা ব্যাটল",
            styleBadgeEn = "Arena Battle",
            category = GameCategory.ACTION_RACING,
            botCountLabelBn = "৬টি AI স্নেক",
            botCountLabelEn = "6 AI Snakes",
            howToPlayBn = "স্ক্রিনে আঙুল ঘুরিয়ে দিক দেখাও, অর্ব খেয়ে বড় হও, BOOST দিয়ে অন্য স্নেকের পথ কাটো।",
            howToPlayEn = "Drag anywhere to steer, eat glowing orbs to grow, and use BOOST to cut off rival snakes.",
            bannerRes = R.drawable.img_banner_arcade_1795878231161,
            accentColor = NeonLime
        ),
        OfflineGameInfo(
            id = GameId.NEON_2048,
            titleBn = "নিয়ন ২০৪৮ ফিউশন",
            titleEn = "Neon 2048 Fusion",
            subtitleBn = "টাইলস মিলিয়ে ২০৪৮ বানাও — আনলিমিটেড অফলাইন ব্রেইন চ্যালেঞ্জ।",
            subtitleEn = "Merge glowing cyber tiles to reach 2048 with Undo support.",
            styleBadgeBn = "স্ট্র্যাটেজি পাজল",
            styleBadgeEn = "Strategy Puzzle",
            category = GameCategory.ARCADE_BRAIN,
            botCountLabelBn = "সলো ব্রেইন মোড",
            botCountLabelEn = "Solo Brain Mode",
            howToPlayBn = "উপরে, নিচে, বামে বা ডানে সোয়াইপ করে একই সংখ্যাগুলো মেলাও।",
            howToPlayEn = "Swipe up, down, left, or right to merge matching numbered tiles.",
            bannerRes = R.drawable.img_banner_arcade_1795878231161,
            accentColor = ElectricViolet
        ),
        OfflineGameInfo(
            id = GameId.TICTACTOE_AI,
            titleBn = "টিক-ট্যাক-টো AI বস",
            titleEn = "Tic-Tac-Toe AI Boss",
            subtitleBn = "ইজি, ট্যাকটিক্যাল ও আনবিটেবল মিনিম্যাক্স AI-এর বিরুদ্ধে বুদ্ধির লড়াই।",
            subtitleEn = "Challenge Easy, Tactical, or Unbeatable Minimax AI offline.",
            styleBadgeBn = "বোর্ড ও লজিক",
            styleBadgeEn = "Board & Logic",
            category = GameCategory.ARCADE_BRAIN,
            botCountLabelBn = "মিনিম্যাক্স AI",
            botCountLabelEn = "Minimax AI",
            howToPlayBn = "তিনটি X পাশাপাশি, উপর-নিচে বা কোনাকুনি সাজিয়ে AI-কে হারাও।",
            howToPlayEn = "Align three X marks horizontally, vertically, or diagonally before the AI.",
            bannerRes = R.drawable.img_banner_arcade_1795878231161,
            accentColor = GoldMedal
        )
    )

    fun byId(id: GameId): OfflineGameInfo = games.first { it.id == id }
}
