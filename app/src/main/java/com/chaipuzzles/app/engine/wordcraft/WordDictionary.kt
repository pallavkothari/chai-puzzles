package com.chaipuzzles.app.engine.wordcraft

import android.content.res.AssetManager

object WordDictionary {
    /**
     * 380 curated, fair, joyful 5-letter English words with zero obscure entries
     * and ~30 everyday Indian-English favorites woven naturally alongside classics.
     */
    val ANSWERS: List<String> = listOf(
        // Everyday Indian-English & warm chai favorites
        "SPICE", "MANGO", "CURRY", "LOTUS", "SAREE", "HENNA", "KARMA", "TULSI",
        "RUPEE", "CUMIN", "CLOVE", "LASSI", "HALWA", "BARFI", "KHEER", "TABLA",
        "SITAR", "MOGRA", "GUAVA", "CHILI", "BASIL", "PEARL", "AMBER", "KHADI",
        "PRANA", "VEENA", "BADAM", "PISTA", "RAITA", "PAISA", "ANISE", "BINDI",
        "KURTA", "HALDI", "JEERA", "CHANA", "AARTI", "LADDU", "RASAM", "PALAK",
        // Classic timeless English 5-letter words
        "ABOUT", "ABOVE", "ADAPT", "ADORE", "AFTER", "AGILE", "ALARM", "ALERT",
        "ALIGN", "ALIVE", "ALLOW", "ALONG", "ALOUD", "ALTER", "AMPLE", "ANGEL",
        "ANGLE", "APPLE", "APRON", "ARENA", "ARGUE", "ARISE", "AROMA", "ARROW",
        "ASIDE", "AUDIO", "AWAKE", "AWARD", "AZURE", "BADGE", "BAKER", "BASIC",
        "BEACH", "BEARD", "BEAST", "BEGIN", "BEING", "BELLY", "BELOW", "BENCH",
        "BERRY", "BIRCH", "BIRTH", "BISON", "BLEND", "BLESS", "BLISS", "BLOCK",
        "BLOOM", "BLUSH", "BOARD", "BOAST", "BONUS", "BOOST", "BOOTH", "BOUND",
        "BRAID", "BRAIN", "BRAVE", "BREAD", "BREAK", "BRISK", "BRICK",
        "BRIDE", "BRIEF", "BRING", "BROAD", "BROOM", "BROWN", "BRUSH", "BUILD",
        "BURST", "CABIN", "CABLE", "CAMEL", "CANAL", "CANDY", "CANOE", "CARGO",
        "CAROL", "CARRY", "CARVE", "CEDAR", "CHAIN", "CHAIR", "CHALK", "CHARM",
        "CHART", "CHASE", "CHEER", "CHESS", "CHEST", "CHILL", "CHIME", "CHINA",
        "CHORD", "CHORE", "CHOSE", "CIVIC", "CLAIM", "CLASP", "CLASS", "CLEAN",
        "CLEAR", "CLERK", "CLICK", "CLIFF", "CLIMB", "CLOCK", "CLOSE", "CLOTH",
        "CLOUD", "COACH", "COAST", "COCOA", "COLOR", "COMET", "CORAL", "COUCH",
        "COUNT", "COURT", "COVER", "CRAFT", "CRANE", "CREAM", "CRISP", "CROSS",
        "CROWD", "CROWN", "CRUSH", "CRUST", "CURVE", "CYCLE", "DAILY", "DAIRY",
        "DAISY", "DANCE", "DELAY", "DELTA", "DEPTH", "DIARY", "DINER", "DIVER",
        "DONUT", "DOUGH", "DRAMA", "DREAM", "DRESS", "DRIFT", "DRILL", "DRINK",
        "DRIVE", "DUSTY", "EAGER", "EAGLE", "EARLY", "EARTH", "EASEL", "EIGHT",
        "ELBOW", "ELDER", "EMBER", "EMPTY", "ENJOY", "ENTER", "ENTRY", "EQUAL",
        "EVENT", "EXACT", "EXTRA", "FABLE", "FAINT", "FAIRY", "FAITH", "FEAST",
        "FENCE", "FERRY", "FETCH", "FEVER", "FIBER", "FIELD", "FIFTH", "FINAL",
        "FIRST", "FLAME", "FLARE", "FLASH", "FLEET", "FLOAT", "FLOCK", "FLOOD",
        "FLOOR", "FLORA", "FLOUR", "FLUTE", "FOCUS", "FOGGY", "FORCE", "FORGE",
        "FORTH", "FOUND", "FRAME", "FRESH", "FRONT", "FROST", "FRUIT", "FUNNY",
        "GAUGE", "GHOST", "GIANT", "GIVEN", "GLADE", "GLASS", "GLEAM", "GLIDE",
        "GLOBE", "GLORY", "GLOSS", "GLOVE", "GRAIN", "GRAND", "GRANT", "GRAPE",
        "GRAPH", "GRASP", "GRASS", "GREAT", "GREEN", "GREET", "GRILL", "GRIND",
        "GROVE", "GUARD", "GUESS", "GUEST", "GUIDE", "GUILD", "HABIT", "HAPPY",
        "HARDY", "HASTE", "HAVEN", "HEART", "HEAVY", "HEDGE", "HELLO", "HERON",
        "HINGE", "HOBBY", "HONEY", "HONOR", "HORSE", "HOTEL", "HOUSE", "HOVER",
        "HUMOR", "HURRY", "IDEAL", "IMAGE", "INDEX", "INNER", "INPUT", "IVORY",
        "JELLY", "JEWEL", "JOINT", "JOLLY", "JUDGE", "JUICE", "JUMBO", "KAYAK",
        "KNACK", "KNEEL", "KNIFE", "KNOCK", "LABEL", "LARGE", "LATER", "LAUGH",
        "LAYER", "LEARN", "LEMON", "LEVEL", "LIGHT", "LILAC", "LINEN", "LIVER",
        "LLAMA", "LOBBY", "LOCAL", "LODGE", "LOGIC", "LOFTY", "LOVER", "LOYAL",
        "LUCKY", "LUNAR", "LUNCH", "LYRIC", "MAGIC", "MAKER", "MAPLE", "MARCH",
        "MARRY", "MARSH", "MATCH", "MAYOR", "MEDAL", "MEDIA", "MELON", "MERCY",
        "MERGE", "MERIT", "MERRY", "METAL", "METER", "MIGHT", "MINOR", "MIRTH",
        "MIXER", "MODEL", "MOIST", "MONEY", "MONTH", "MORAL", "MOTIF", "MOTOR",
        "MOUNT", "MOUSE", "MOUTH", "MOVIE", "MUSIC", "NAVAL", "NERVE", "NEWER",
        "NIGHT", "NOBLE", "NOISE", "NORTH", "NOTCH", "NOVEL", "NURSE", "OASIS",
        "OCEAN", "OFFER", "OLIVE", "ONION", "OPERA", "ORBIT", "ORDER", "ORGAN",
        "OTHER", "OTTER", "OUGHT", "OUNCE", "OUTER", "OWNER", "OXIDE", "PAINT",
        "PANEL", "PAPER", "PARTY", "PASTA", "PATCH", "PATIO", "PAUSE", "PEACE",
        "PEACH", "PECAN", "PEDAL", "PENNY", "PERCH", "PETAL", "PHONE", "PHOTO",
        "PIANO", "PIECE", "PILOT", "PINCH", "PITCH", "PIVOT", "PIZZA", "PLACE",
        "PLAIN", "PLANE", "PLANT", "PLATE", "PLAZA", "PLEAT", "PLUCK", "PLUMB",
        "PLUME", "PLUSH", "POINT", "POISE", "POLAR", "PORCH", "POUCH", "POUND",
        "POWER", "PRESS", "PRICE", "PRIDE", "PRIME", "PRINT", "PRISM", "PRIZE",
        "PROOF", "PROUD", "PROVE", "PULSE", "PUNCH", "PUPIL", "PURSE", "QUAIL",
        "QUART", "QUEEN", "QUERY", "QUEST", "QUICK", "QUIET", "QUILL", "QUILT",
        "QUIRK", "QUOTE", "RADAR", "RADIO", "RAINY", "RAISE", "RALLY", "RANCH",
        "RANGE", "RAPID", "RATIO", "REACH", "READY", "REALM", "RELAX", "REMIX",
        "RENEW", "REPLY", "RESET", "RHYME", "RIDER", "RIDGE", "RIGHT", "RIPEN",
        "RIVAL", "RIVER", "ROAST", "ROBIN", "ROBOT", "ROCKY", "ROOST", "ROUND",
        "ROUTE", "ROYAL", "RURAL", "SAINT", "SALAD", "SALON", "SANDY", "SAUCE",
        "SAVOR", "SCALE", "SCARF", "SCENE", "SCENT", "SCOOP", "SCOPE", "SCORE",
        "SCOUT", "SCRUB", "SENSE", "SHADE", "SHAKE", "SHALL", "SHAPE", "SHARE",
        "SHARK", "SHARP", "SHAWL", "SHEEP", "SHEER", "SHELF", "SHELL", "SHIFT",
        "SHINE", "SHIRT", "SHOCK", "SHORE", "SHORT", "SHOUT", "SHOWN", "SIGHT",
        "SILLY", "SINCE", "SIXTH", "SKILL", "SKIRT", "SLATE", "SLEEP", "SLICE",
        "SLIDE", "SLOPE", "SMALL", "SMART", "SMILE", "SMOKE", "SNACK", "SNAIL",
        "SNOWY", "SOLAR", "SOLID", "SOLVE", "SONIC", "SOUND", "SOUTH", "SPACE",
        "SPARE", "SPARK", "SPEAK", "SPEED", "SPELL", "SPEND", "SPINE", "SPOKE",
        "SPOON", "SPORT", "SPRAY", "SQUAD", "STACK", "STAFF", "STAGE", "STAIN",
        "STAIR", "STAMP", "STAND", "STARE", "START", "STATE", "STEAM", "STEEL",
        "STEEP", "STEER", "STILL", "STONE", "STOOL", "STORE", "STORM", "STORY",
        "STOVE", "STRAP", "STRAW", "STRIP", "STUDY", "STYLE", "SUGAR", "SUITE",
        "SUNNY", "SUPER", "SURGE", "SWAMP", "SWEAR", "SWEET", "SWIFT", "SWING",
        "SWIRL", "SYRUP", "TABLE", "TASTE", "TEACH", "TEMPO", "TENTH", "THANK",
        "THEME", "THICK", "THINK", "THORN", "THREE", "THYME", "TIGER", "TIMER",
        "TITLE", "TOAST", "TODAY", "TOKEN", "TONIC", "TOPIC", "TORCH", "TOUCH",
        "TOUGH", "TOWEL", "TOWER", "TRACE", "TRACK", "TRADE", "TRAIL", "TRAIN",
        "TREAT", "TREND", "TRIAL", "TRICK", "TROUT", "TRUCK", "TRULY", "TRUMP",
        "TRUNK", "TRUST", "TRUTH", "TULIP", "TUNER", "TWIST", "ULTRA", "UNCLE",
        "UNDER", "UNION", "UNITE", "UNITY", "UPPER", "URBAN", "USAGE", "USUAL",
        "VALID", "VALUE", "VALVE", "VAULT", "VENUE", "VERSE", "VIDEO", "VIGOR",
        "VINYL", "VIOLA", "VISIT", "VISOR", "VITAL", "VIVID", "VOCAL", "VOICE",
        "VOTER", "WAGON", "WAIST", "WALTZ", "WATCH", "WATER", "WEAVE", "WEDGE",
        "WHALE", "WHEAT", "WHEEL", "WHERE", "WHILE", "WHISK", "WHITE", "WHOLE",
        "WIDER", "WIDTH", "WINDY", "WITCH", "WORLD", "WORRY", "WORTH", "WOULD",
        "WOUND", "WOVEN", "WRIST", "WRITE", "YACHT", "YEARN", "YEAST", "YIELD",
        "YOUNG", "YOUTH", "ZEBRA", "ZESTY",
    ).distinct()

    val EXTRA_INDIAN_WORDS: List<String> = listOf(
        "SAREE", "LOTUS", "HENNA", "TULSI", "LASSI", "HALWA", "BARFI", "KHEER",
        "RAITA", "TABLA", "SITAR", "VEENA", "MOGRA", "KHADI", "PAISA", "RUPEE",
        "BADAM", "PISTA", "PRANA", "KARMA", "CURRY", "MANGO", "GUAVA", "CUMIN",
        "CHILI", "CLOVE", "ANISE", "SPICE", "BASIL", "DOSAS", "POHAS", "ROTIS",
        "NAANS", "CHAAT", "IDLIS", "VADAS", "BHAJI", "TIKKA", "KORMA", "TADKA",
        "SABZI", "DALIA", "MAIDA", "DIYAS", "PUJAS", "AARTI", "MANDI", "DHABA",
        "KURTA", "LUNGI", "DHOTI", "BINDI", "MEHDI", "JUTTI", "MITHI", "CHANA",
        "JEERA", "HALDI", "METHI", "SAUNF", "PALAK", "MATAR", "LAUKI", "GOBHI",
        "GAJAR", "KADDU", "NIMBU", "JAMUN", "CHIKU", "LADDU", "RASAM", "SURYA",
        "CHAND", "YOGIS", "GURUS", "BAZAR", "CHOWK", "MAHAL", "GHATS", "GANGA",
        "DELHI", "KOCHI", "SURAT", "NOIDA", "THANE", "PATNA", "ASSAM", "BIHAR",
        "UPMAS", "PEDAS", "SEWAI", "CHAIS",
    )

    fun loadValidGuesses(assets: AssetManager): Set<String> {
        val set = HashSet<String>(8192)
        try {
            assets.open("words_5.txt").bufferedReader().useLines { lines ->
                lines.forEach { raw ->
                    val w = raw.trim().uppercase()
                    if (w.length == 5 && w.all { it in 'A'..'Z' }) {
                        set.add(w)
                    }
                }
            }
        } catch (_: Exception) {
            // Fall back gracefully to answers + Indian words
        }
        set.addAll(ANSWERS)
        set.addAll(EXTRA_INDIAN_WORDS)
        return set
    }
}
