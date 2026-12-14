package com.deploydulupulangnanti.batterycutness

import androidx.compose.ui.graphics.Color

internal enum class Family(val label: String) {
    Critters("Critters"), Treats("Treats"), Garden("Garden"), Sky("Sky"), Keepsakes("Keepsakes")
}

internal enum class Motion { Hop, Tilt, Float, Squish, Dash, Twirl }
internal enum class Detail { Ears, Stripes, Speckles, Leaf, Frosting, Petals, Crater, Ribbon, Glass, Tag }

internal data class Mascot(
    val id: String,
    val name: String,
    val family: Family,
    val blurb: String,
    val shape: String,
    val tint: Color,
    val paper: Color,
    val detail: Detail,
    val motion: Motion
)

private val rose = Color(0xFFF194AE)
private val coral = Color(0xFFF7A58F)
private val lilac = Color(0xFFC8A8DB)
private val peach = Color(0xFFF8BB9D)
private val pink = Color(0xFFF7B4C7)
private val berry = Color(0xFFE775A3)
private val petalPaper = Color(0xFFF9DCE5)
private val peachPaper = Color(0xFFFFE5D9)
private val violetPaper = Color(0xFFF0E3F6)
private val blushPaper = Color(0xFFF8D1E1)

internal val mascots = listOf(
    Mascot("mochi", "Mochi Bunny", Family.Critters, "A soft little hop for every top-up.",
        "M60 82 C49 70 40 34 53 26 C65 18 79 45 82 66 Q100 61 118 66 C124 44 138 19 151 27 C165 36 151 72 141 83 Q156 94 157 123 V142 Q156 163 136 163 H65 Q44 163 44 142 V113 Q44 94 60 82Z",
        rose, petalPaper, Detail.Ears, Motion.Hop),
    Mascot("peach", "Peach Kitty", Family.Critters, "A tiny purr with a crooked tail.",
        "M47 97 Q45 76 51 55 Q54 45 65 55 L86 71 Q103 65 121 72 L144 54 Q153 48 155 59 L155 107 Q167 122 158 142 Q152 163 124 164 H72 Q45 160 40 138 Q34 116 47 97Z",
        peach, peachPaper, Detail.Stripes, Motion.Tilt),
    Mascot("pebble", "Pebble Pup", Family.Critters, "A slow wag that turns into a happy bounce.",
        "M58 76 Q78 61 109 66 Q129 62 145 78 Q167 76 169 105 Q168 129 150 129 Q144 162 116 166 H82 Q55 162 49 134 Q30 135 30 118 Q30 90 58 76Z",
        coral, peachPaper, Detail.Ears, Motion.Squish),
    Mascot("biscuit", "Biscuit Bear", Family.Critters, "Powered by crumbs and little naps.",
        "M52 93 Q33 76 45 62 Q57 49 76 67 Q101 57 126 67 Q144 49 157 63 Q168 76 151 94 Q167 116 153 142 Q140 166 99 166 Q59 166 46 144 Q32 118 52 93Z",
        peach, petalPaper, Detail.Speckles, Motion.Hop),
    Mascot("sprinkle", "Sprinkle Fox", Family.Critters, "A brush-tailed friend with a sparkle to spare.",
        "M53 100 Q40 75 46 52 Q50 44 59 53 L83 72 Q104 65 120 73 L145 51 Q155 45 157 55 Q162 76 151 98 Q166 108 161 129 Q154 153 104 169 Q57 157 42 134 Q33 117 53 100Z",
        coral, blushPaper, Detail.Ears, Motion.Dash),
    Mascot("milky", "Milky Axolotl", Family.Critters, "All frills and very small feet.",
        "M45 100 Q20 87 30 77 Q37 73 52 86 Q31 63 41 57 Q49 54 62 78 Q57 54 69 54 Q76 57 77 76 Q100 65 122 76 Q126 54 134 55 Q145 56 137 79 Q154 58 161 66 Q167 72 150 88 Q171 78 174 88 Q173 96 156 105 Q170 131 151 152 Q132 166 100 166 Q62 166 48 149 Q32 129 45 100Z",
        pink, violetPaper, Detail.Speckles, Motion.Float),
    Mascot("berry", "Berry Milk", Family.Treats, "A carton full of strawberry daydreams.",
        "M69 50 Q68 43 76 43 H122 Q131 43 131 51 L132 65 L148 89 V151 Q147 162 137 163 H63 Q53 162 53 152 V90 L69 65Z",
        pink, petalPaper, Detail.Tag, Motion.Squish),
    Mascot("daisy-cake", "Daisy Cupcake", Family.Treats, "The frosting always gets the first dance.",
        "M54 112 Q34 107 43 91 Q47 82 62 82 Q54 70 69 63 Q79 57 92 60 Q91 48 106 45 Q122 45 124 61 Q146 58 149 83 Q162 86 163 97 Q168 107 149 113 L139 154 Q136 165 125 165 H77 Q64 165 62 152Z",
        lilac, violetPaper, Detail.Frosting, Motion.Twirl),
    Mascot("macaron", "Rose Macaron", Family.Treats, "Two rosy shells and a layer of joy.",
        "M46 98 Q40 87 54 75 Q70 62 103 62 Q137 63 152 77 Q164 91 154 102 Q167 109 156 120 Q163 137 147 149 Q130 161 101 162 Q68 162 52 149 Q35 137 45 120 Q32 109 46 98Z",
        berry, blushPaper, Detail.Frosting, Motion.Squish),
    Mascot("jam", "Jam Toast", Family.Treats, "Warm, sweet, and just a little wobbly.",
        "M57 102 Q38 99 38 79 Q39 59 60 55 Q98 45 137 54 Q161 58 163 76 Q167 97 145 103 L143 149 Q142 164 128 166 H72 Q57 166 57 150Z",
        peach, peachPaper, Detail.Speckles, Motion.Hop),
    Mascot("cocoa", "Cozy Cocoa", Family.Treats, "A warm mug with marshmallow cheeks.",
        "M45 83 Q46 73 56 73 H143 Q153 73 153 83 Q175 80 177 100 Q179 123 153 130 Q151 158 130 162 H73 Q45 162 45 134Z M154 96 V116 Q166 113 165 103 Q165 96 154 96Z",
        coral, petalPaper, Detail.Tag, Motion.Tilt),
    Mascot("donut", "Sugar Loop", Family.Treats, "Goes around with a pocketful of sprinkles.",
        "M100 51 C134 50 163 76 163 110 C164 145 138 169 101 169 C66 169 37 145 37 111 C37 78 63 52 100 51Z M100 69 C92 69 86 75 86 83 C86 91 92 97 100 97 C109 97 114 92 114 83 C114 75 108 69 100 69Z",
        rose, peachPaper, Detail.Frosting, Motion.Twirl),
    Mascot("bud", "Blush Tulip", Family.Garden, "A spring morning in a tiny pink pot.",
        "M68 109 Q42 94 53 56 Q58 46 82 66 Q94 40 102 40 Q111 40 122 66 Q145 47 152 56 Q164 94 134 109 L145 125 L135 157 Q131 167 119 167 H81 Q69 167 66 157 L56 125Z",
        rose, petalPaper, Detail.Leaf, Motion.Tilt),
    Mascot("shroom", "Taffy Toadstool", Family.Garden, "An umbrella for very tiny rainstorms.",
        "M34 100 Q41 75 64 60 Q83 47 105 50 Q141 50 162 80 Q179 106 158 117 Q150 122 130 123 L137 145 Q145 167 117 170 H83 Q56 167 61 145 L70 123 Q34 124 34 100Z",
        berry, blushPaper, Detail.Speckles, Motion.Hop),
    Mascot("cactus", "Candy Cactus", Family.Garden, "Prickly on paper, soft in person.",
        "M71 109 Q47 110 43 93 L42 78 Q43 68 52 68 Q61 68 62 77 L63 86 Q64 94 74 91 V67 Q75 47 98 47 Q123 47 126 70 V85 Q136 87 136 74 Q136 63 145 63 Q156 63 156 76 L155 92 Q153 108 129 111 L144 124 L132 158 Q129 169 118 169 H80 Q69 169 66 157 L56 124Z",
        pink, violetPaper, Detail.Stripes, Motion.Squish),
    Mascot("honey", "Honey Bloom", Family.Garden, "Follows the warmest corner of the room.",
        "M83 64 Q86 43 101 44 Q118 43 119 65 Q138 49 150 61 Q160 73 146 90 Q168 91 171 105 Q171 122 150 128 Q158 146 143 155 Q130 163 115 151 Q105 171 88 166 Q76 162 76 146 Q52 154 47 136 Q42 124 55 113 Q33 109 39 92 Q44 78 64 83 Q61 64 71 60 Q79 57 83 64Z",
        peach, peachPaper, Detail.Petals, Motion.Twirl),
    Mascot("leaf", "Little Leaf", Family.Garden, "Bobs like a leaf after a spring shower.",
        "M100 147 Q68 160 48 143 Q31 128 40 102 Q53 79 89 82 Q86 55 111 48 Q125 43 154 45 Q163 74 152 103 Q143 128 119 137 L113 158 Q111 171 100 170 Q88 169 94 157Z",
        pink, petalPaper, Detail.Leaf, Motion.Float),
    Mascot("snail", "Berry Snail", Family.Garden, "Takes the scenic route every time.",
        "M38 131 Q41 122 58 124 Q46 90 68 69 Q92 47 120 65 Q144 80 143 111 Q153 108 158 115 L159 97 Q157 88 163 86 Q171 83 174 90 Q176 95 170 100 L169 119 Q185 127 178 146 Q174 157 153 158 H54 Q36 157 35 145Z",
        lilac, violetPaper, Detail.Crater, Motion.Dash),
    Mascot("cloud", "Candy Cloud", Family.Sky, "Floats by with cotton-candy cheeks.",
        "M54 103 Q51 81 74 74 Q83 71 93 74 Q106 55 126 62 Q148 69 150 91 Q171 96 174 117 Q178 144 153 153 Q125 164 62 155 Q36 151 31 132 Q26 111 54 103Z",
        pink, violetPaper, Detail.Petals, Motion.Float),
    Mascot("moon", "Drowsy Moon", Family.Sky, "A little yawn before the evening glow.",
        "M123 47 Q145 51 152 59 Q158 65 147 69 Q118 74 118 103 Q118 129 150 134 Q161 135 154 144 Q137 168 103 169 Q71 169 52 147 Q27 118 45 85 Q65 49 104 46Z",
        peach, violetPaper, Detail.Crater, Motion.Tilt),
    Mascot("star", "Wish Star", Family.Sky, "A pocket-sized wish with rounded corners.",
        "M91 55 Q100 37 109 55 L124 83 L156 88 Q174 90 161 104 L138 128 L142 157 Q145 173 131 168 L100 151 L71 167 Q55 174 57 157 L62 128 L39 105 Q25 91 44 88 L76 83Z",
        peach, petalPaper, Detail.Speckles, Motion.Twirl),
    Mascot("comet", "Cherry Comet", Family.Sky, "Two bright eyes and a streak of cherry pink.",
        "M63 78 Q89 53 121 59 Q155 66 159 102 Q164 136 133 154 Q106 168 82 155 Q55 145 51 121 L28 126 Q18 124 27 115 L50 98 L29 96 Q20 92 31 87Z",
        berry, blushPaper, Detail.Crater, Motion.Dash),
    Mascot("raindrop", "Ballet Raindrop", Family.Sky, "Practices pirouettes in puddles.",
        "M91 53 Q99 38 108 53 Q126 79 149 109 Q161 133 144 153 Q131 171 102 171 Q71 171 58 155 Q39 135 51 111 Q64 86 91 53Z",
        lilac, violetPaper, Detail.Glass, Motion.Twirl),
    Mascot("rainbow", "Ribbon Rainbow", Family.Sky, "A rosy arc for gray afternoons.",
        "M42 113 Q44 52 99 52 Q155 52 158 112 Q179 117 174 137 Q172 153 150 158 H50 Q26 153 26 136 Q25 121 42 113Z",
        rose, peachPaper, Detail.Stripes, Motion.Hop),
    Mascot("letter", "Love Letter", Family.Keepsakes, "Sealed with a little pink heart.",
        "M52 71 H146 Q161 71 161 86 V144 Q161 159 146 159 H52 Q37 159 37 144 V86 Q37 71 52 71Z",
        pink, petalPaper, Detail.Ribbon, Motion.Tilt),
    Mascot("balloon", "Pocket Balloon", Family.Keepsakes, "Drifts slowly until it catches a charge.",
        "M102 62 Q115 45 137 51 Q160 57 162 81 Q166 114 107 152 L115 162 Q117 167 111 168 H93 Q87 167 89 162 L96 152 Q38 117 38 85 Q40 57 63 51 Q88 46 102 62Z",
        berry, blushPaper, Detail.Ribbon, Motion.Float),
    Mascot("bell", "Blush Bell", Family.Keepsakes, "A quiet jingle you can see.",
        "M91 61 Q86 45 100 43 Q114 43 110 61 Q138 65 143 96 Q146 124 159 136 Q169 150 155 153 H119 Q119 169 100 170 Q81 170 81 153 H45 Q33 151 41 138 Q55 124 59 96 Q62 66 91 61Z",
        peach, peachPaper, Detail.Ribbon, Motion.Tilt),
    Mascot("teacup", "Petal Teacup", Family.Keepsakes, "A tiny tea break in a scalloped cup.",
        "M45 83 Q47 72 60 76 Q72 80 83 76 Q92 74 101 77 Q116 80 128 76 Q145 74 149 84 H163 Q177 83 177 99 Q176 121 151 126 Q145 148 122 149 L131 156 Q135 164 125 166 H72 Q61 166 66 158 L73 149 Q47 143 45 113Z M151 95 V114 Q166 108 166 100 Q166 94 151 95Z",
        rose, petalPaper, Detail.Petals, Motion.Squish),
    Mascot("snow", "Glitter Globe", Family.Keepsakes, "A shake sends pink glitter everywhere.",
        "M60 139 Q42 120 44 97 Q45 55 84 47 Q122 37 146 65 Q177 101 143 139 L151 154 Q157 168 141 169 H61 Q45 168 50 155Z",
        lilac, violetPaper, Detail.Glass, Motion.Hop),
    Mascot("rocket", "Rosie Rocket", Family.Keepsakes, "Cleared for a very small takeoff.",
        "M68 113 Q68 78 89 49 Q99 35 108 48 Q131 76 132 111 Q157 123 158 145 Q158 159 147 157 L124 146 L119 160 Q116 167 108 167 H90 Q81 167 79 159 L75 146 L53 158 Q43 160 42 147 Q42 125 68 113Z",
        coral, blushPaper, Detail.Glass, Motion.Dash)
)
