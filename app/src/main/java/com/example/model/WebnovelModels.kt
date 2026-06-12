package com.example.model

import androidx.compose.ui.graphics.Color

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val genre: String,
    val rating: Float,
    val reviewsCount: Int,
    val synopsis: String,
    val chapterCount: Int,
    val isUpdated: Boolean,
    val unreadBadge: String?,
    val colorStart: Color,
    val colorEnd: Color,
    val views: String,
    val collections: String,
    val monthlyCoins: String,
    val iconEmoji: String
)

data class Chapter(
    val number: Int,
    val title: String,
    val createDate: String,
    val isLocked: Boolean,
    val coinPrice: Int = 10,
    val paragraphs: List<String> = emptyList(),
    val authorNote: String? = null
)

data class ParagraphComment(
    val id: String,
    val userName: String,
    val avatarInitial: String,
    val avatarColor: Color,
    val timestamp: String,
    val text: String,
    val likes: Int,
    val isHot: Boolean
)

object WebnovelRepository {
    val books = listOf(
        Book(
            id = "shadow_monarch",
            title = "The Shadow Monarch's Return",
            author = "Yeon Woo-chan",
            genre = "Fantasy / System",
            rating = 4.9f,
            reviewsCount = 14320,
            synopsis = "After falling in the deepest abyss of the Demon Gate, hunter Jin-Woo awakens with a mysterious system overlay. He can now see quest trackers, stat growth parameters, and have power over shadow constructs. But the dark monarch who slept inside him has other plans... Can Jin-Woo rise from an E-rank hunter to become the ultimate sovereign, or will the shadows consume his very humanity in the process?",
            chapterCount = 120,
            isUpdated = true,
            unreadBadge = "99+",
            colorStart = Color(0xFF1E1B4B), // Dark Navy
            colorEnd = Color(0xFF4C1D95),   // Purple
            views = "8.4M",
            collections = "450K",
            monthlyCoins = "120K",
            iconEmoji = "🔮"
        ),
        Book(
            id = "supreme_alchemist",
            title = "Supreme Mystic Alchemist",
            author = "Elder Shadow",
            genre = "Cultivation / Action",
            rating = 4.7f,
            reviewsCount = 8920,
            synopsis = "Accidentally refining a divine pill of infinite dimensions, modern apprentice Fang Xing got transmigrated into a cultivation wasteland with a cosmic cauldron interface. Every weed is treasure; every pill can break standard planetary rules. Follow Fang Xing as he tames mythical beasts, brews legendary concoctions that make immortal sect leaders cry for mercy, and conquers cosmic planes.",
            chapterCount = 85,
            isUpdated = true,
            unreadBadge = "12",
            colorStart = Color(0xFF022C22), // Dark Mint
            colorEnd = Color(0xFF0F766E),   // Teal
            views = "4.2M",
            collections = "180K",
            monthlyCoins = "65K",
            iconEmoji = "🧪"
        ),
        Book(
            id = "ceo_secret_wife",
            title = "CEO's Secret Reborn Wife",
            author = "Lady Jasmine",
            genre = "Romance / Drama",
            rating = 4.8f,
            reviewsCount = 12450,
            synopsis = "In her previous life, Mu Xiaoruan was betrayed, framed, and left to freeze on a rainy runway. Reborn as the heiress of the declining Mu family, she vows to protect her kin. First step: enter a marriage of convenience with Gu Beichen, the ruthless, cold-blooded CEO of the Gu Empire. Only to find out Gu Beichen has been keeping a file on her reborn soul from the start...",
            chapterCount = 160,
            isUpdated = false,
            unreadBadge = null,
            colorStart = Color(0xFF450A0A), // Dark Wine Red
            colorEnd = Color(0xFF991B1B),   // Rose Red
            views = "11.2M",
            collections = "720K",
            monthlyCoins = "230K",
            iconEmoji = "🌹"
        )
    )

    val chaptersMap = mapOf(
        "shadow_monarch" to listOf(
            Chapter(
                number = 1,
                title = "The D-Rank Hunter's Fate",
                createDate = "Yesterday",
                isLocked = false,
                paragraphs = listOf(
                    "The heavy damp scent of iron and moss filled the restricted temple. Jin-Woo coughed, his hand clutching a shallow slash on his side.",
                    "\"Is this how it ends?\" he thought. Out of seventeen hunters who entered the double dungeon, only six remained. The colossus-like stone statues lined the dark sanctuary, their marble eyes glowing with silent, ominous sentinel beams.",
                    "One step. Just one misplaced stride across the glyph-painted lines on the granite flooring had caused their swordsman captain to lose his footing, resulting in an instant, terrifying crush from the sentinel's massive stone scepter.",
                    "Jin-Woo looked up. The giant enthroned King statue was smiling—a grotesque, frozen crescent carve that reached up to its colossal earlobes. It was not a divine icon of protective grace, but a monument of absolute slaughter."
                ),
                authorNote = "Thank you all for checking out my new novel! This project has been months in development. Please remember to cast your Daily Power Stones! Next chapter updates tomorrow at 8:00 AM UTC."
            ),
            Chapter(
                number = 2,
                title = "The Secret System Overlay",
                createDate = "Yesterday",
                isLocked = false,
                paragraphs = listOf(
                    "A ringing chime echoed inside his mind. It wasn't the sound of steel clashing, nor was it the cries of his fleeing teammates.",
                    "[System Announcement: You have completed all prerequisite conditions of the trial 'Courage of the Weak'.]",
                    "Jin-Woo stared at the semi-translucent gold interface floating in his field of vision. It moved in real-time with his head coordinates, perfectly stable against his retina.",
                    "\"Am I... dreaming?\" he muttered, reaching out with bloodied fingers. His fingers slid right through the glowing holographic text. No one else seemed to notice. The remaining hunters were scrambling, desperate to unlock the marble gateway.",
                    "[Warning: If your heart rate continues to fluctuate above 140 BPM, emergency sedation protocols will initiate in 5 seconds. Current heart rate: 154 BPM.]"
                )
            ),
            Chapter(
                number = 3,
                title = "The Shadow Soldier Core",
                createDate = "Today",
                isLocked = false,
                paragraphs = listOf(
                    "Black wisps of essence began to rise from the goblin commander's cooling armor. In the pitch black of the forest grove, they burned like upside-down candles.",
                    "\"Arise,\" Jin-Woo whispered.",
                    "The word felt heavy, archaic, vibrating in his chest cavity like a seismic toll. For three seconds, silence governed the clearing. Only the sound of rustling dry leaves in the chill autumn wind.",
                    "Then, a clawed, shadowy hand made of condensed smoke and dark light broke through the creature's chest skeleton. Slowly, a giant armored soldier rose from the soil, kneeling silently at Jin-Woo's boots."
                ),
                authorNote = "This is where the real fun begins! Let me know if you like the shadow summoner concepts in the paragraph notes. Share your theories! - Woo-chan"
            ),
            Chapter(
                number = 4,
                title = "An E-Rank's Rebellion",
                createDate = "Today",
                isLocked = false,
                paragraphs = listOf(
                    "The Hunter Association Testing Center was pristine, lined with high-test mana measurement crystals and absolute kinetic barriers.",
                    "\"Place your hand on the central orb, Mr. Sung,\" said the female inspector, her voice laced with standard bureaucratic boredom.",
                    "Jin-Woo walked forward. Inside the orb, a miniature nebula of mana-conductive gas swirled. He took a slow breath, visualising the monarch core pulsating inside his chest grid, and touched the glass surface.",
                    "A soft click. Then, an blinding crack of pure violet light fractured the laboratory pillars."
                )
            ),
            Chapter(
                number = 5,
                title = "The Dungeon of Shadow Echoes (Free Chapter)",
                createDate = "Today",
                isLocked = false,
                paragraphs = listOf(
                    "The gateway to the C-Rank instance was located behind an abandoned manufacturing center. Rain cascaded down the rusted tin roof structure, forming oily pools.",
                    "Our raid party consisted of six freelancers and three college students looking for quick credits. As the contract shield dissipated, the portal's purple mist began to ripple outward.",
                    "\"All vanguard lines, shields up!\" called out the party leader. But Jin-Woo merely stepped into the mist, his hands deep inside his pockets. He didn't need steel shields; the shadows were already dancing in the dark."
                )
            ),
            Chapter(
                number = 6,
                title = "Monarch Core Awakening (Premium Locked)",
                createDate = "Today",
                isLocked = true,
                paragraphs = listOf(
                    "Within the sealed inner chambers of the C-Rank Gate, the air turned freezing cold, condensing every hunter's breath into plumes of misty white.",
                    "The Elite Orc Gladiator stood eight feet tall, carrying double battleaxes forged of dark crystalline bone. It smelled of sulfur and dried blood.",
                    "Jin-Woo stood motionless as the titan charged. In the eyes of his party, he was suicidal. In Jin-Woo's view, the Gladiator was already dead, its shadow construct pre-calculated at twelve distinct points.",
                    "[Notice: Combat parameter activated. Activating skill 'Monarch's Dominion'. Mana consumption: 150 points per second.]"
                ),
                authorNote = "We've hit Chapter 6! To support the author and unlock this premium chapter, you can use Fast Passes or Coins. Happy reading! - Yeon Woo-chan"
            )
        ),
        "supreme_alchemist" to listOf(
            Chapter(
                number = 1,
                title = "Transmigrated into a Wasteland",
                createDate = "3 days ago",
                isLocked = false,
                paragraphs = listOf(
                    "Fang Xing awoke to the sound of crackling energy. The air carried a strong stench of sulfur and ashes.",
                    "Around him were broken pillars and scorched earth. In his mind, a golden cauldron hovered, surrounded by floating status metrics."
                )
            )
        ),
        "ceo_secret_wife" to listOf(
            Chapter(
                number = 1,
                title = "Rebirth of the Heiress",
                createDate = "5 days ago",
                isLocked = false,
                paragraphs = listOf(
                    "The cold rain felt incredibly real. Mu Xiaoruan sat up, gasping for air, her fingers gripping the soft carpet of her old family bedroom.",
                    "\"I'm... back?\" She looked at the calendar on the nightstand. It read June 11, 2026—exactly three years before her tragic betrayal."
                )
            )
        )
    )

    val mockComments = mapOf(
        0 to listOf(
            ParagraphComment("c1", "SoloRider", "S", Color(0xFFE11D48), "2h ago", "This opening chapter is absolutely phenomenal! The tension of the Colossus is so real! 🔥", 242, true),
            ParagraphComment("c2", "WebnovelLover", "W", Color(0xFFD97706), "4h ago", "Jin-Woo getting slashed already, typical E-rank but wait for the glow-up!", 128, false),
            ParagraphComment("c3", "SovereignRule", "S", Color(0xFF059669), "6h ago", "The detail on the double dungeon is top notch. Can't wait for him to wake up.", 89, false)
        ),
        1 to listOf(
            ParagraphComment("c4", "ShadowSlayer", "S", Color(0xFF2563EB), "1h ago", "THE SYSTEM REVEAL IS HERE! All hail Jin-Woo! 👑", 412, true),
            ParagraphComment("c5", "NovelGeek", "N", Color(0xFF7C3AED), "3h ago", "Courage of the Weak? Sounds like a super unique trial prerequisite format.", 95, false)
        ),
        2 to listOf(
            ParagraphComment("c6", "MagePro", "M", Color(0xFF0891B2), "45m ago", "HE SAID ARISE! Chills, literal chills running down my spine!", 520, true),
            ParagraphComment("c7", "ReaderX", "R", Color(0xFFEA580C), "1h ago", "The shadow armies are coming, guys! The level of hype here is insane.", 210, true)
        ),
        3 to listOf(
            ParagraphComment("c8", "CultivatorZ", "C", Color(0xFF4F46E5), "10m ago", "E-Rank broke the testing crystals! Classic trope but executed with such high-end style!", 305, true),
            ParagraphComment("c9", "PillMaster", "P", Color(0xFFDB2777), "30m ago", "Association inspectors are always so clueless haha. Teach them a lesson Jin-Woo!", 84, false)
        )
    )

    val userWallet = UserWallet(coins = 14, vouchers = 1)
}

data class UserWallet(
    var coins: Int,
    var vouchers: Int
)
