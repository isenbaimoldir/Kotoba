//D
package com.example.kotoba.domain.model

import com.example.kotoba.R

/**
 * Clean Architecture Domain Model for Japanese Words.
 * Pure Kotlin data class with zero Android/Retrofit framework dependencies.
 */
data class Word(
    val id: String,
    val kanji: String,
    val kana: String,
    val english: String,
    val category: String,
    val isLearned: Boolean = false,
    val imageResId: Int? = null,
)

val sampleWords: List<Word> = listOf(
    Word(
        id = "1",
        kanji = "猫",
        kana = "ねこ",
        english = "cat (domestic cat)",
        category = "N5",
        isLearned = false,
        imageResId = R.drawable.ic_cat,
    ),
    Word(
        id = "2",
        kanji = "犬",
        kana = "いぬ",
        english = "dog",
        category = "N5",
        isLearned = true,
        imageResId = R.drawable.ic_dog,
    ),
    Word(
        id = "3",
        kanji = "食べる",
        kana = "たべる",
        english = "to eat",
        category = "N5",
        isLearned = true,
        imageResId = R.drawable.ic_food,
    ),
    Word(
        id = "4",
        kanji = "水",
        kana = "みず",
        english = "water",
        category = "N5",
        isLearned = false,
        imageResId = R.drawable.ic_water,
    ),
    Word(
        id = "5",
        kanji = "山",
        kana = "やま",
        english = "mountain",
        category = "N4",
        isLearned = false,
        imageResId = R.drawable.ic_image,
    ),
    Word(
        id = "6",
        kanji = "川",
        kana = "かわ",
        english = "river",
        category = "N4",
        isLearned = true,
        imageResId = R.drawable.ic_image,
    ),
    Word(
        id = "7",
        kanji = "本",
        kana = "ほん",
        english = "book",
        category = "N5",
        isLearned = true,
        imageResId = R.drawable.ic_image,
    ),
    Word(
        id = "8",
        kanji = "友達",
        kana = "ともだち",
        english = "friend",
        category = "N4",
        isLearned = false,
        imageResId = R.drawable.ic_image,
    ),
    Word(
        id = "9",
        kanji = "車",
        kana = "くるま",
        english = "car",
        category = "N4",
        isLearned = true,
        imageResId = R.drawable.ic_image,
    ),
    Word(
        id = "10",
        kanji = "飛行機",
        kana = "ひこうき",
        english = "airplane",
        category = "N3",
        isLearned = false,
        imageResId = R.drawable.ic_image,
    ),
)
