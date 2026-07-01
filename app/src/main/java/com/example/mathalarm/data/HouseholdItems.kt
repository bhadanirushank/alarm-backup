package com.example.mathalarm.data

import com.example.mathalarm.R

data class HuntItem(
    val id: String,
    val name: String,
    val emoji: String,
    val mlKitLabels: List<String>,
    val iconResId: Int? = null,
    val videoResId: Int? = null,
    val minConfidence: Float = 0.65f
)

data class HuntCategory(
    val id: String,
    val name: String,
    val items: List<HuntItem>
)

object HouseholdItemsRegistry {
    private val baseCategories = listOf(
        HuntCategory(
            id = "bathroom",
            name = "Bathroom",
            items = listOf(
                HuntItem("sink", "Sink", "🚰", listOf("Sink", "Washbasin", "Tap")),
                HuntItem("toilet", "Toilet", "🚽", listOf("Toilet", "Commode", "Bidet")),
                HuntItem("tiles", "Tiles", "🧊", listOf("Tile", "Ceramic tile"))
            )
        ),
        HuntCategory(
            id = "living_room",
            name = "Living room",
            items = listOf(
                HuntItem("couch", "Couch", "🛋️", listOf("Couch", "Sofa", "Loveseat")),
                HuntItem("cushion", "Cushion", "🛏️", listOf("Cushion", "Pillow", "Throw pillow")),
                HuntItem("wall", "Wall", "🧱", listOf("Wall", "Brick")),
                HuntItem("clock", "Clock", "⏰", listOf("Clock", "Wall clock", "Alarm clock")),
                HuntItem("piano", "Piano", "🎹", listOf("Piano", "Grand piano", "Upright piano")),
                HuntItem("instrument", "Musical instrument", "🎸", listOf("Guitar", "Musical instrument", "Plucked string instrument")),
                HuntItem("fire", "Fire", "🔥", listOf("Fire", "Flame", "Fireplace"))
            )
        ),
        HuntCategory(
            id = "plants",
            name = "Plants",
            items = listOf(
                HuntItem("plant", "Plant", "🪴", listOf("Plant", "Houseplant", "Flowerpot")),
                HuntItem("flower", "Flower", "🌻", listOf("Flower", "Petal", "Rose", "Sunflower"))
            )
        ),
        HuntCategory(
            id = "my_stuff",
            name = "My stuff",
            items = listOf(
                HuntItem("shoe", "Shoe", "👞", listOf("Shoe", "Footwear", "Sneaker")),
                HuntItem("glasses", "Glasses", "👓", listOf("Glasses", "Eyewear", "Sunglasses"))
            )
        ),
        HuntCategory(
            id = "kitchen",
            name = "Kitchen",
            items = listOf(
                HuntItem("screen", "Screen", "📺", listOf("Television", "Screen", "Monitor", "Laptop"), null, R.raw.sample_loop),
                HuntItem("plate", "Plate", "🍽️", listOf("Plate", "Platter")),
                HuntItem("fork", "Fork", "🍴", listOf("Fork")),
                HuntItem("spoon", "Spoon", "🥄", listOf("Spoon"))
            )
        ),
        HuntCategory(
            id = "people",
            name = "People",
            items = listOf(
                HuntItem("smile", "Smile", "", listOf("Smile", "Happy"), R.drawable.smile),
                HuntItem("hair", "Hair", "", listOf("Hair", "Hairstyle"), R.drawable.hair),
                HuntItem("feet", "Feet", "", listOf("Foot", "Barefoot"), R.drawable.feet),
                HuntItem("hand", "Hand", "", listOf("Hand", "Finger", "Palm"), R.drawable.hand),
                HuntItem("standing_person", "Standing person", "", listOf("Standing", "Human body"), R.drawable.standing_person),
                HuntItem("beard", "Beard", "", listOf("Beard", "Facial hair", "Moustache"), R.drawable.beard)
            )
        ),
        HuntCategory(
            id = "clothing",
            name = "Clothing & Accessories",
            items = listOf(
                HuntItem("hat", "Hat", "🧢", listOf("Hat", "Cap", "Headwear")),
                HuntItem("watch", "Watch", "⌚", listOf("Watch", "Wristwatch")),
                HuntItem("shirt", "Shirt", "👕", listOf("Shirt", "T-shirt", "Top")),
                HuntItem("pants", "Pants", "👖", listOf("Pants", "Trousers", "Jeans")),
                HuntItem("ring", "Ring", "💍", listOf("Ring", "Jewellery"))
            )
        )
    )

    val categories = listOf(
        HuntCategory(
            id = "all",
            name = "All items",
            items = baseCategories.flatMap { it.items }
        )
    ) + baseCategories

    fun getAllItems(): List<HuntItem> {
        return baseCategories.flatMap { it.items }
    }

    fun getItemById(id: String): HuntItem? {
        return getAllItems().find { it.id == id }
    }
}
