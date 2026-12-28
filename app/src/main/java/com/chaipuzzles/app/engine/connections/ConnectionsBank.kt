package com.chaipuzzles.app.engine.connections

data class ConnectionGroup(
    val title: String,
    val words: List<String>,
    val tier: Int, // 0=Yellow, 1=Green, 2=Blue, 3=Purple
    val domainTag: String = title,
)

data class ConnectionsPuzzle(
    val id: String,
    val groups: List<ConnectionGroup>,
) {
    val allWords: List<String> get() = groups.flatMap { it.words }
}

object ConnectionsBank {
    private fun g(tier: Int, domain: String, title: String, vararg words: String) =
        ConnectionGroup(title = title, words = words.map { it.uppercase() }, tier = tier, domainTag = domain)

    /** 30 handcrafted curated Journey puzzles (#1..#30), warm, witty, and fair. */
    val JOURNEY_PUZZLES: List<ConnectionsPuzzle> = listOf(
        ConnectionsPuzzle("j1", listOf(
            g(0, "chai", "MASALA CHAI INGREDIENTS", "GINGER", "CARDAMOM", "CLOVE", "SUGAR"),
            g(1, "weather", "MONSOON SOUNDS", "PATTER", "THUNDER", "DRIZZLE", "RUSTLE"),
            g(2, "fabrics", "HANDLOOM FABRICS", "SILK", "KHADI", "MUSLIN", "LINEN"),
            g(3, "wordplay_gold", "___ GOLD", "ROSE", "FOOL'S", "SOLID", "LIQUID"),
        )),
        ConnectionsPuzzle("j2", listOf(
            g(0, "citrus", "CITRUS FRUITS", "LEMON", "LIME", "ORANGE", "POMELO"),
            g(1, "calm", "WAYS TO RELAX", "UNWIND", "LOUNGE", "BASK", "SNOOZE"),
            g(2, "instruments", "INDIAN INSTRUMENTS", "SITAR", "TABLA", "VEENA", "SAROD"),
            g(3, "wordplay_time", "___ TIME", "PRIME", "SPARE", "TEA", "SPRING"),
        )),
        ConnectionsPuzzle("j3", listOf(
            g(0, "flowers", "GARDEN BLOOMS", "JASMINE", "MARIGOLD", "HIBISCUS", "LOTUS"),
            g(1, "bake", "BREADS AROUND INDIA", "NAAN", "ROTI", "PARATHA", "KULCHA"),
            g(2, "shades_blue", "SHADES OF BLUE", "INDIGO", "COBALT", "TEAL", "NAVY"),
            g(3, "wordplay_light", "LIGHT ___", "HOUSE", "BULB", "YEAR", "WEIGHT"),
        )),
        ConnectionsPuzzle("j4", listOf(
            g(0, "breakfast", "MORNING SIPS", "CHAI", "FILTER", "MATCHA", "LATTE"),
            g(1, "gems", "PRECIOUS STONES", "RUBY", "TOPAZ", "EMERALD", "SAPPHIRE"),
            g(2, "verbs_cook", "KITCHEN PREP VERBS", "TEMPER", "WHISK", "GRATE", "SIMMER"),
            g(3, "wordplay_red", "RED ___", "HERRING", "CARPET", "TAPE", "PEPPER"),
        )),
        ConnectionsPuzzle("j5", listOf(
            g(0, "sweets", "FESTIVE SWEETS", "LADDU", "BARFI", "JALEBI", "HALWA"),
            g(1, "stationery", "DESK ESSENTIALS", "STAPLE", "RULER", "ERASER", "MARKER"),
            g(2, "rivers", "INDIAN RIVERS", "GANGA", "KAVERI", "YAMUNA", "NARMADA"),
            g(3, "wordplay_paper", "PAPER ___", "CLIP", "TRAIL", "MOON", "TIGER"),
        )),
        ConnectionsPuzzle("j6", listOf(
            g(0, "spices", "WHOLE SPICES", "CUMIN", "FENNEL", "NUTMEG", "MACE"),
            g(1, "shoes", "FOOTWEAR TYPES", "LOAFER", "SANDAL", "MOJARI", "BOOT"),
            g(2, "planets", "CELESTIAL BODIES", "VENUS", "SATURN", "COMET", "PULSAR"),
            g(3, "wordplay_black", "BLACK ___", "BELT", "BERRY", "BOARD", "SMITH"),
        )),
        ConnectionsPuzzle("j7", listOf(
            g(0, "tastes", "BASIC TASTES", "SWEET", "SOUR", "BITTER", "UMAMI"),
            g(1, "boardgames", "FAMILY BOARD GAMES", "CARROM", "LUDO", "CHESS", "CLUE"),
            g(2, "trees", "SHADE TREES", "BANYAN", "NEEM", "MAPLE", "WILLOW"),
            g(3, "wordplay_rain", "RAIN ___", "BOW", "COAT", "DROP", "FOREST"),
        )),
        ConnectionsPuzzle("j8", listOf(
            g(0, "nuts", "DRY FRUITS & NUTS", "ALMOND", "CASHEW", "PISTACHIO", "WALNUT"),
            g(1, "dance", "CLASSICAL DANCES", "KATHAK", "ODISSI", "SALSA", "BALLET"),
            g(2, "patterns", "TEXTILE PATTERNS", "PAISLEY", "IKAT", "STRIPE", "PLAID"),
            g(3, "wordplay_sun", "SUN ___", "DIAL", "ROOF", "FLOWER", "GLASS"),
        )),
        ConnectionsPuzzle("j9", listOf(
            g(0, "herbs", "AROMATIC HERBS", "BASIL", "MINT", "THYME", "CILANTRO"),
            g(1, "books", "BOOK PARTS", "SPINE", "INDEX", "JACKET", "CHAPTER"),
            g(2, "cities_hill", "HILL STATIONS", "SHIMLA", "OOTY", "MUNNAR", "DARJEEL"),
            g(3, "wordplay_star", "STAR ___", "FISH", "LIGHT", "GAZER", "DUST"),
        )),
        ConnectionsPuzzle("j10", listOf(
            g(0, "containers", "KITCHEN VESSELS", "KADHAI", "TAWA", "KETTLE", "SKILLET"),
            g(1, "weather_hot", "SUMMER ADJECTIVES", "BALMY", "HUMID", "SULTRY", "SUNNY"),
            g(2, "art", "PAINTING STYLES", "FRESCO", "MURAL", "PASTEL", "SKETCH"),
            g(3, "wordplay_key", "___ KEY", "MONKEY", "TURKEY", "DONKEY", "MASTER"),
        )),
        ConnectionsPuzzle("j11", listOf(
            g(0, "dairy", "DAIRY PRODUCTS", "PANEER", "GHEE", "CREAM", "YOGURT"),
            g(1, "happy", "CHEERFUL WORDS", "JOLLY", "BRIGHT", "MERRY", "UPBEAT"),
            g(2, "cinema", "MOVIE ROLES", "EDITOR", "GAFFER", "ACTOR", "SINGER"),
            g(3, "wordplay_blue", "BLUE ___", "PRINT", "BERRY", "MOON", "BELL"),
        )),
        ConnectionsPuzzle("j12", listOf(
            g(0, "fruits_trop", "TROPICAL FRUITS", "MANGO", "GUAVA", "PAPAYA", "LYCHEE"),
            g(1, "music_tempo", "MUSICAL TERMS", "TEMPO", "CHORD", "SCALE", "OCTAVE"),
            g(2, "jewelry", "TRADITIONAL JEWELRY", "BANGLE", "JHUMKA", "ANKLET", "BROOCH"),
            g(3, "wordplay_sweet", "SWEET ___", "HEART", "TOOTH", "CORN", "TALK"),
        )),
        ConnectionsPuzzle("j13", listOf(
            g(0, "grains", "PANTRY GRAINS", "BASMATI", "RAGI", "QUINOA", "OATS"),
            g(1, "travel", "AIRPORT ITEMS", "TICKET", "VISA", "TAG", "PASSPORT"),
            g(2, "cats", "BIG CATS", "TIGER", "LEOPARD", "JAGUAR", "CHEETAH"),
            g(3, "wordplay_break", "BREAK ___", "FAST", "DOWN", "WATER", "EVEN"),
        )),
        ConnectionsPuzzle("j14", listOf(
            g(0, "chaat", "STREET CHAAT ITEMS", "PURI", "SEV", "DAHI", "CHUTNEY"),
            g(1, "shapes", "GEOMETRIC SHAPES", "RHOMBUS", "PRISM", "SPHERE", "CONE"),
            g(2, "poets", "POETIC FORMS", "SONNET", "HAIKU", "GHAZAL", "LIMERICK"),
            g(3, "wordplay_side", "SIDE ___", "KICK", "WALK", "TRACK", "DISH"),
        )),
        ConnectionsPuzzle("j15", listOf(
            g(0, "sewing", "TAILORING TOOLS", "THIMBLE", "BOBBIN", "NEEDLE", "SCISSORS"),
            g(1, "aroma", "PLEASANT SCENTS", "SANDAL", "ROSE", "AMBER", "CEDAR"),
            g(2, "sports_bat", "BAT & BALL GAMES", "CRICKET", "BASEBALL", "SQUASH", "GOLF"),
            g(3, "wordplay_over", "OVER ___", "COAT", "BOARD", "TIME", "CAST"),
        )),
        ConnectionsPuzzle("j16", listOf(
            g(0, "lentils", "DAL VARIETIES", "MOONG", "TOOR", "MASOOR", "URAD"),
            g(1, "feelings", "WARM EMOTIONS", "JOY", "PRIDE", "HOPE", "AWE"),
            g(2, "architect", "PALACE FEATURES", "DOME", "ARCH", "JHAROKHA", "COURTYARD"),
            g(3, "wordplay_water", "WATER ___", "MELON", "FALL", "COLOR", "PROOF"),
        )),
        ConnectionsPuzzle("j17", listOf(
            g(0, "clouds", "SKY PHENOMENA", "RAINBOW", "AURORA", "HALO", "MIST"),
            g(1, "walk", "WAYS TO STROLL", "SAUNTER", "AMBLE", "WANDER", "MEANDER"),
            g(2, "curries", "CLASSIC DISHES", "KORMA", "SAMBAR", "RASAM", "VINDALOO"),
            g(3, "wordplay_book", "BOOK ___", "MARK", "WORM", "SHELF", "CLUB"),
        )),
        ConnectionsPuzzle("j18", listOf(
            g(0, "birds", "GARDEN BIRDS", "MYNA", "BULBUL", "KOEL", "SPARROW"),
            g(1, "metals", "SHINY METALS", "SILVER", "BRASS", "COPPER", "BRONZE"),
            g(2, "puzzle", "WORD PUZZLE TYPES", "ANAGRAM", "CRYPTIC", "ACROSTIC", "REBUS"),
            g(3, "wordplay_green", "GREEN ___", "TEA", "ROOM", "CARD", "HOUSE"),
        )),
        ConnectionsPuzzle("j19", listOf(
            g(0, "seasoning", "CHILLI & SPICE WORDS", "FIERY", "ZESTY", "TANGY", "PIQUANT"),
            g(1, "furniture", "LIVING ROOM PIECES", "SETTEE", "OTTOMAN", "DIWAN", "CONSOLE"),
            g(2, "months", "SHORT MONTHS", "APRIL", "JUNE", "MARCH", "MAY"),
            g(3, "wordplay_eye", "___ EYE", "BULL'S", "PRIVATE", "HAWK", "BIRD'S"),
        )),
        ConnectionsPuzzle("j20", listOf(
            g(0, "beverages", "COOLING DRINKS", "LASSI", "SHARBAT", "NIMBU", "BUTTER"),
            g(1, "shine", "GLOW SYNONYMS", "GLEAM", "SPARKLE", "GLINT", "LUSTER"),
            g(2, "knots", "YARN CRAFTS", "CROCHET", "KNIT", "MACRAME", "WEAVE"),
            g(3, "wordplay_back", "BACK ___", "PACK", "YARD", "STAGE", "DROP"),
        )),
        ConnectionsPuzzle("j21", listOf(
            g(0, "vegetables", "MARKET VEGGIES", "OKRA", "SPINACH", "RADISH", "TURNIP"),
            g(1, "laughs", "WAYS TO LAUGH", "GIGGLE", "CHUCKLE", "SNICKER", "CACKLE"),
            g(2, "ragas", "CLASSICAL RAGAS", "BHAIRAV", "YAMAN", "DARBARI", "MALHAR"),
            g(3, "wordplay_snow", "SNOW ___", "BALL", "DROP", "FLAKE", "MAN"),
        )),
        ConnectionsPuzzle("j22", listOf(
            g(0, "colors_warm", "SPICE PALETTE COLORS", "SAFFRON", "OCHRE", "SIENNA", "MAROON"),
            g(1, "tools_garden", "GARDENING GEAR", "TROWEL", "RAKE", "HOSE", "SHEARS"),
            g(2, "states", "COASTAL STATES", "GOA", "KERALA", "ODISHA", "GUJARAT"),
            g(3, "wordplay_hand", "HAND ___", "SHAKE", "LOOM", "MADE", "OUT"),
        )),
        ConnectionsPuzzle("j23", listOf(
            g(0, "pasta", "PASTA SHAPES", "PENNE", "FUSILLI", "ORZO", "RAVIOLI"),
            g(1, "clever", "SHARP-MINDED", "ASTUTE", "SAVVY", "KEEN", "WITTY"),
            g(2, "lamps", "FESTIVE LIGHTS", "DIYA", "LANTERN", "CANDLE", "TORAN"),
            g(3, "wordplay_night", "NIGHT ___", "OWL", "CAP", "MARE", "STAND"),
        )),
        ConnectionsPuzzle("j24", listOf(
            g(0, "snacks", "EVENING BITES", "SAMOSA", "PAKORA", "DHOKLA", "KACHORI"),
            g(1, "water_body", "WATERWAYS", "BROOK", "CREEK", "LAGOON", "ESTUARY"),
            g(2, "card_suits", "CARD GAME TERMS", "TRUMP", "DUMMY", "BID", "DEAL"),
            g(3, "wordplay_cross", "CROSS ___", "WORD", "WALK", "ROAD", "OVER"),
        )),
        ConnectionsPuzzle("j25", listOf(
            g(0, "aromatics", "STIR-FRY ESSENTIALS", "GARLIC", "ONION", "SCALLION", "SHALLOT"),
            g(1, "calm_water", "SMOOTH TEXTURES", "SILKY", "VELVET", "SATIN", "SUPPLE"),
            g(2, "tennis", "TENNIS TERMS", "VOLLEY", "DEUCE", "RALLY", "LOB"),
            g(3, "wordplay_silver", "SILVER ___", "LINING", "SCREEN", "WARE", "BELL"),
        )),
        ConnectionsPuzzle("j26", listOf(
            g(0, "bakes", "BAKERY TREATS", "SCONE", "MUFFIN", "BRIOCHE", "CROISSANT"),
            g(1, "talk", "CHATTY VERBS", "BANTER", "GOSSIP", "NATTER", "PRATTLE"),
            g(2, "maps", "MAP FEATURES", "LEGEND", "SCALE", "COMPASS", "ATLAS"),
            g(3, "wordplay_fire", "FIRE ___", "FLY", "SIDE", "PLACE", "WORK"),
        )),
        ConnectionsPuzzle("j27", listOf(
            g(0, "tea_types", "TEA VARIETIES", "ASSAM", "OOLONG", "CHAMOMILE", "DARJEELING"),
            g(1, "quick", "SWIFT WORDS", "BRISK", "NIMBLE", "FLEET", "SPRY"),
            g(2, "astronomy", "NIGHT SKY OBJECTS", "NEBULA", "METEOR", "CRATER", "QUASAR"),
            g(3, "wordplay_door", "DOOR ___", "BELL", "MAT", "STEP", "KNOB"),
        )),
        ConnectionsPuzzle("j28", listOf(
            g(0, "pickles", "TANGY CONDIMENTS", "ACHAR", "RELISH", "SALSA", "PESTO"),
            g(1, "sleep", "COZY REST WORDS", "SLUMBER", "DOZE", "CATNAP", "SIESTA"),
            g(2, "photo", "CAMERA TERMS", "BOKEH", "SHUTTER", "PRISM", "APERTURE"),
            g(3, "wordplay_wind", "WIND ___", "CHIME", "MILL", "FALL", "PIPE"),
        )),
        ConnectionsPuzzle("j29", listOf(
            g(0, "woods", "WOODS & TIMBER", "TEAK", "CEDAR", "WALNUT", "MAHOGANY"),
            g(1, "smile", "BEAMING EXPRESSIONS", "GRIN", "SMIRK", "DIMPLE", "BEAM"),
            g(2, "yoga", "YOGA POSES", "COBRA", "BRIDGE", "LOTUS", "WARRIOR"),
            g(3, "wordplay_heart", "HEART ___", "BEAT", "ACHE", "WARM", "FELT"),
        )),
        ConnectionsPuzzle("j30", listOf(
            g(0, "spices_sweet", "BAKING SPICES", "CINNAMON", "VANILLA", "ALLSPICE", "SAFFRON"),
            g(1, "quiet", "PEACEFUL ADJECTIVES", "SERENE", "PLACID", "TRANQUIL", "STILL"),
            g(2, "colors_green", "GREEN HUES", "JADE", "SAGE", "OLIVE", "MINT"),
            g(3, "wordplay_tea", "___ TEA", "GREEN", "ICED", "MASALA", "HERBAL"),
        )),
    )

    /** 120+ modular categories (30+ per tier) for Endless Random Remix puzzles. */
    val REMIX_POOL: List<ConnectionGroup> = listOf(
        // TIER 0 (Yellow - accessible & crisp) - 32 categories
        g(0, "chai", "CHAI CUP EXTRAS", "GINGER", "TULSI", "HONEY", "CARDAMOM"),
        g(0, "citrus", "CITRUS FRUITS", "LEMON", "LIME", "ORANGE", "POMELO"),
        g(0, "berries", "JUICY BERRIES", "BLUEBERRY", "CHERRY", "MULBERRY", "FIG"),
        g(0, "melons", "SUMMER MELONS", "WATER", "MUSK", "HONEYDEW", "CANTALOUPE"),
        g(0, "flowers", "FRAGRANT FLOWERS", "MOGRA", "ROSE", "CHAMPA", "LAVENDER"),
        g(0, "breakfast", "SOUTH INDIAN TIFFIN", "IDLI", "DOSA", "VADA", "UPMA"),
        g(0, "breads", "WARM FLATBREADS", "ROTI", "NAAN", "PITA", "LAVASH"),
        g(0, "sweets", "MITHAI BOX", "LADDU", "BARFI", "PEDA", "SANDESH"),
        g(0, "snacks", "TEA-TIME SNACKS", "RUSK", "BISCUIT", "SAMOSA", "KHARI"),
        g(0, "spices", "MASALA BOX STAPLES", "HALDI", "JEERA", "DHANIYA", "HING"),
        g(0, "nuts", "CRUNCHY NUTS", "ALMOND", "PECAN", "HAZELNUT", "PISTA"),
        g(0, "dairy", "CREAMY DAIRY", "BUTTER", "CREAM", "GHEE", "RICOTTA"),
        g(0, "veggies", "SALAD CRUNCH", "CUCUMBER", "CARROT", "RADISH", "LETTUCE"),
        g(0, "kitchen", "STOVETOP PANS", "SKILLET", "SAUCEPAN", "WOK", "TAWA"),
        g(0, "utensils", "TABLEWARE", "SPOON", "FORK", "LADLE", "TONGS"),
        g(0, "weather", "RAINY DAY WORDS", "DRIZZLE", "MIST", "PUDDLE", "SHOWER"),
        g(0, "furniture", "COZY SEATING", "SOFA", "BENCH", "POUFFE", "SWING"),
        g(0, "rooms", "HOME SPACES", "BALCONY", "PANTRY", "FOYER", "VERANDA"),
        g(0, "clothes", "WARDROBE STAPLES", "KURTA", "SCARF", "BLAZER", "TUNIC"),
        g(0, "colors_pink", "PINK & CORAL TONES", "BLUSH", "PEACH", "SALMON", "MAGENTA"),
        g(0, "metals", "CLASSIC METALS", "GOLD", "SILVER", "COPPER", "PEWTER"),
        g(0, "seasons", "TIMES OF YEAR", "SPRING", "SUMMER", "AUTUMN", "WINTER"),
        g(0, "time_day", "PARTS OF THE DAY", "DAWN", "NOON", "DUSK", "TWILIGHT"),
        g(0, "birds", "SONG & GARDEN BIRDS", "ROBIN", "WREN", "FINCH", "KOEL"),
        g(0, "pets", "FRIENDLY ANIMALS", "PUPPY", "KITTEN", "RABBIT", "PARROT"),
        g(0, "writing", "PENCIL CASE", "PEN", "CHALK", "CRAYON", "BRUSH"),
        g(0, "bags", "EVERYDAY BAGS", "TOTE", "CLUTCH", "SATCHEL", "DUFFEL"),
        g(0, "music_easy", "POPULAR SONGS PARTS", "VERSE", "CHORUS", "BRIDGE", "OUTRO"),
        g(0, "soup", "BOWLS OF COMFORT", "BROTH", "CHOWDER", "STEW", "BISQUE"),
        g(0, "pasta", "ITALIAN SHAPES", "PENNE", "GNOCCHI", "FUSILLI", "LINGUINE"),
        g(0, "cheese", "CHEESE BOARD", "CHEDDAR", "BRIE", "GOUDA", "FETA"),
        g(0, "shoes", "SLIP-ON SHOES", "MULE", "CLOG", "SLIPPER", "LOAFER"),

        // TIER 1 (Green - subtle synonyms & associations) - 31 categories
        g(1, "calm", "PEACEFUL MOOD", "SERENE", "MELLOW", "PLACID", "TRANQUIL"),
        g(1, "happy", "PURE DELIGHT", "BLISS", "GLEE", "MIRTH", "ELATION"),
        g(1, "clever", "QUICK-WITTED", "ASTUTE", "SHREWD", "SAVVY", "NIMBLE"),
        g(1, "walk", "LEISURELY WALKS", "STROLL", "AMBLE", "JAUNT", "RAMBLE"),
        g(1, "laugh", "SOFT LAUGHS", "GIGGLE", "CHUCKLE", "TITTERS", "CHORTLE"),
        g(1, "shine", "GENTLE GLOW", "SHIMMER", "GLEAM", "GLINT", "SPARKLE"),
        g(1, "aroma", "LOVELY FRAGRANCES", "PERFUME", "ESSENCE", "BOUQUET", "SCENT"),
        g(1, "sleep", "LIGHT NAPS", "DOZE", "SNOOZE", "SIESTA", "SLUMBER"),
        g(1, "talk", "FRIENDLY CHAT", "BANTER", "PARLEY", "CONVERSE", "GOSSIP"),
        g(1, "speed", "BRISK & LIVELY", "SPRY", "PEPPY", "ZIPPY", "PERKY"),
        g(1, "kind", "WARM-HEARTED", "GENTLE", "TENDER", "CARING", "GENIAL"),
        g(1, "cook", "GENTLE COOKING", "SIMMER", "BRAISE", "POACH", "STEAM"),
        g(1, "look", "QUICK LOOKS", "GLANCE", "PEEK", "GLIMPSE", "PORE"),
        g(1, "texture", "SOFT TO TOUCH", "PLUSH", "VELVETY", "FLUFFY", "SILKY"),
        g(1, "tidy", "NEAT & ORDERLY", "CRISP", "TRIM", "SPICK", "SLEEK"),
        g(1, "brave", "BOLD & COURAGEOUS", "PLUCKY", "DARING", "VALIANT", "GAME"),
        g(1, "clean", "WASH & POLISH", "RINSE", "BUFF", "SCRUB", "WIPE"),
        g(1, "taste_bold", "LIVELY FLAVORS", "ZESTY", "TANGY", "PUNGENT", "SAVORY"),
        g(1, "sound_soft", "QUIET SOUNDS", "MURMUR", "WHISPER", "HUM", "RUSTLE"),
        g(1, "gather", "BRING TOGETHER", "CLUSTER", "ASSEMBLE", "HUDDLE", "AMASS"),
        g(1, "bend", "FLEX & CURVE", "SWAY", "ARCH", "COIL", "ARC"),
        g(1, "help", "LEND SUPPORT", "ASSIST", "GUIDE", "MENTOR", "BACKUP"),
        g(1, "start", "BEGINNINGS", "ONSET", "LAUNCH", "DEBUT", "SPARK"),
        g(1, "end", "FINISH UP", "WRAP", "CLOSE", "CEASE", "HALT"),
        g(1, "fix", "MEND & REPAIR", "PATCH", "DARN", "RESTORE", "TUNE"),
        g(1, "praise", "HIGH PRAISE", "KUDOS", "APPLAUSE", "ACCLAIM", "LAUD"),
        g(1, "dream", "ASPIRATIONS", "AIM", "VISION", "WISH", "HOPE"),
        g(1, "focus", "PAY ATTENTION", "HEED", "MIND", "ATTEND", "NOTE"),
        g(1, "plan", "TRAVEL ITINERARY", "ROUTE", "STOP", "LEG", "DETOUR"),
        g(1, "share", "GIVE FREELY", "GRANT", "IMPART", "DONATE", "OFFER"),
        g(1, "bright", "VIVID & RADIANT", "LUMINOUS", "GLOWING", "VIVID", "SUNLIT"),

        // TIER 2 (Blue - trivia, culture & sets) - 31 categories
        g(2, "fabrics", "INDIAN WEAVES", "TUSSAR", "CHANDERI", "KANCHI", "PATOLA"),
        g(2, "instruments", "CLASSICAL INSTRUMENTS", "SARANGI", "SANTOOR", "FLUTE", "MRIDANGAM"),
        g(2, "dances", "DANCE TRADITIONS", "KATHAKALI", "KUCHIPUDI", "GARBA", "TANGO"),
        g(2, "rivers", "WORLD RIVERS", "DANUBE", "THAMES", "MEKONG", "GODAVARI"),
        g(2, "gems", "BIRTHSTONE GEMS", "GARNET", "AMETHYST", "OPAL", "PERIDOT"),
        g(2, "boardgames", "CLASSIC PASTIMES", "SCRABBLE", "DOMINO", "BRIDGE", "MAHJONG"),
        g(2, "planets", "SOLAR NEIGHBORS", "MERCURY", "JUPITER", "NEPTUNE", "URANUS"),
        g(2, "poets", "LITERARY FORMS", "BALLAD", "ELEGY", "ODE", "EPIC"),
        g(2, "trees", "ICONIC TREES", "SEQUOIA", "CYPRESS", "GULMOHAR", "LABURNUM"),
        g(2, "patterns", "BLOCK PRINT & WEAVES", "BATIK", "DAMASK", "TOILE", "GINGHAM"),
        g(2, "art", "VISUAL ARTS", "ORIGAMI", "MOSAIC", "COLLAGE", "POTTERY"),
        g(2, "cities_eu", "EUROPEAN CAPITALS", "LISBON", "PRAGUE", "VIENNA", "DUBLIN"),
        g(2, "cities_asia", "ASIAN CITIES", "KYOTO", "JAIPUR", "HANOI", "BUSAN"),
        g(2, "yoga", "YOGA ASANAS", "TREE", "PLANK", "CAMEL", "BOW"),
        g(2, "tea_world", "GLOBAL TEA STYLES", "MATCHA", "YERBA", "ROOIBOS", "CHAI"),
        g(2, "fonts", "TYPOGRAPHY TERMS", "SERIF", "KERNING", "LIGATURE", "GLYPH"),
        g(2, "cinema", "FILM CRAFT", "SCRIPT", "STORYBOARD", "FOLEY", "SCORE"),
        g(2, "photo", "PHOTOGRAPHY WORDS", "SHUTTER", "APERTURE", "EXPOSURE", "TRIPOD"),
        g(2, "astronomy", "SPACE WONDERS", "PULSAR", "ECLIPSE", "SOLSTICE", "EQUINOX"),
        g(2, "math", "SHAPES & SOLIDS", "CUBE", "TORUS", "HEXAGON", "PENTAGON"),
        g(2, "tennis", "COURT SPORTS", "BADMINTON", "PICKLEBALL", "TENNIS", "PADEL"),
        g(2, "sailing", "NAUTICAL TERMS", "RUDDER", "MAST", "ANCHOR", "STERN"),
        g(2, "architecture", "BUILDING PARTS", "LINTEL", "CORNICE", "BALUSTER", "PILLAR"),
        g(2, "gardening", "PROPAGATION WORDS", "CUTTING", "BULB", "SEEDLING", "GRAFT"),
        g(2, "myth", "CLASSIC ELEMENTS", "EARTH", "WATER", "AIR", "AETHER"),
        g(2, "chess", "CHESS PIECES", "PAWN", "ROOK", "BISHOP", "KNIGHT"),
        g(2, "calendar", "TIME UNITS", "FORTNIGHT", "DECADE", "SCORE", "CENTURY"),
        g(2, "weather_sci", "CLOUD TYPES", "CIRRUS", "CUMULUS", "STRATUS", "NIMBUS"),
        g(2, "crafts", "NEEDLEWORK TERMS", "ZARI", "KANTHA", "SMOCKING", "QUILTING"),
        g(2, "colors_blue", "BLUE PIGMENTS", "AZURE", "CERULEAN", "PRUSSIAN", "ULTRAMAR"),
        g(2, "jewelry", "RING & NECK STYLES", "SOLITAIRE", "CHOKER", "PENDANT", "SIGNET"),

        // TIER 3 (Purple - wordplay & fill-in-the-blank!) - 31 categories
        g(3, "wp_gold", "___ GOLD", "ROSE", "WHITE", "BLACK", "FOOL"),
        g(3, "wp_moon", "___ MOON", "HARVEST", "HONEY", "BLUE", "HALF"),
        g(3, "wp_light", "LIGHT ___", "HOUSE", "SPEED", "SWITCH", "TOUCH"),
        g(3, "wp_rain", "RAIN ___", "MAKER", "STORM", "CHECK", "WATER"),
        g(3, "wp_sun", "SUN ___", "BURN", "RISE", "SET", "BEAM"),
        g(3, "wp_paper", "PAPER ___", "PLANE", "BACK", "WORK", "CLIP"),
        g(3, "wp_star", "STAR ___", "BOARD", "SHIP", "TER", "LING"),
        g(3, "wp_hand", "HAND ___", "BAG", "CUFF", "RAIL", "SPAN"),
        g(3, "wp_key", "___ KEY", "MONKEY", "TURN", "MASTER", "PASS"),
        g(3, "wp_time", "___ TIME", "BED", "SHOW", "OVER", "PRIME"),
        g(3, "wp_tea", "___ TEA", "GREEN", "BLACK", "HIGH", "ICED"),
        g(3, "wp_sweet", "SWEET ___", "HEART", "CORN", "POTATO", "PEA"),
        g(3, "wp_water", "WATER ___", "FALL", "MARK", "SHED", "WAY"),
        g(3, "wp_book", "BOOK ___", "CASE", "ENDS", "MARK", "KEEP"),
        g(3, "wp_fire", "FIRE ___", "FLY", "SIDE", "CRACKER", "WORK"),
        g(3, "wp_snow", "SNOW ___", "BALL", "DROP", "PLOW", "FALL"),
        g(3, "wp_night", "NIGHT ___", "CAP", "CLUB", "GOWN", "WATCH"),
        g(3, "wp_wind", "WIND ___", "CHIME", "MILL", "SOCK", "FALL"),
        g(3, "wp_cross", "CROSS ___", "WORD", "BEAM", "WALK", "CHECK"),
        g(3, "wp_silver", "SILVER ___", "SPOON", "FISH", "TONGUE", "SMITH"),
        g(3, "wp_door", "DOOR ___", "STEP", "WAY", "MAT", "FRAME"),
        g(3, "wp_heart", "HEART ___", "BEAT", "BURN", "FELT", "STRING"),
        g(3, "wp_stone", "___ STONE", "MILE", "KEY", "COBBLE", "FLAG"),
        g(3, "wp_glass", "___ GLASS", "HOUR", "SPY", "LOOKING", "STAINED"),
        g(3, "wp_ring", "___ RING", "EAR", "KEY", "BOXING", "TREE"),
        g(3, "wp_line", "___ LINE", "AIR", "DEAD", "CLOTHES", "BOTTOM"),
        g(3, "wp_box", "___ BOX", "LUNCH", "CHAT", "MATCH", "JUKE"),
        g(3, "wp_card", "___ CARD", "POST", "WILD", "FLASH", "SCORE"),
        g(3, "wp_bird", "___ BIRD", "LOVE", "EARLY", "LADY", "MOCKING"),
        g(3, "wp_table", "___ TABLE", "ROUND", "TIME", "TURN", "COFFEE"),
        g(3, "wp_bell", "___ BELL", "BLUE", "COW", "DUMB", "SLEIGH"),
    )

    fun generateRemixPuzzle(seed: Long): ConnectionsPuzzle {
        val rng = kotlin.random.Random(seed)
        val byTier = (0..3).map { tier -> REMIX_POOL.filter { it.tier == tier } }
        repeat(250) {
            val chosen = byTier.map { list -> list[rng.nextInt(list.size)] }
            val distinctDomains = chosen.map { it.domainTag }.toSet().size == 4
            val allWords = chosen.flatMap { it.words }
            if (distinctDomains && allWords.toSet().size == 16) {
                return ConnectionsPuzzle("remix_$seed", chosen)
            }
        }
        // Guaranteed conflict-free deterministic fallback
        return JOURNEY_PUZZLES[(seed.hashCode().let { if (it < 0) -it else it }) % JOURNEY_PUZZLES.size]
    }
}
