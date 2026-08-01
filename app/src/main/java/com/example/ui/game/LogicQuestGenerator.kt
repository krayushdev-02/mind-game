package com.example.ui.game

import kotlin.random.Random

data class LogicQuestion(
    val id: Int,
    val text: String,
    val options: List<String>,
    val correctAnswer: String,
    val category: String, // "Pattern", "Counting", "Deduction", "Comparison"
    val emojiRepresentation: String = "" // Optional visual helper
)

object LogicQuestGenerator {
    
    fun generateQuestions(grade: Int, count: Int = 10): List<LogicQuestion> {
        val questions = mutableListOf<LogicQuestion>()
        val random = Random(System.currentTimeMillis())
        
        for (i in 1..count) {
            val q = when (grade) {
                1, 2 -> generateLowGradeQuestion(i, random)
                3 -> generateMidGradeQuestion(i, random)
                else -> generateHighGradeQuestion(i, random) // 4, 5
            }
            questions.add(q)
        }
        return questions.shuffled()
    }
    
    private fun generateLowGradeQuestion(id: Int, random: Random): LogicQuestion {
        return when (random.nextInt(4)) {
            0 -> {
                // Pattern Completion
                val shapes = listOf("🔺", "🔵", "🟩", "⭐️", "💛", "💜", "🌸", "🍀")
                val shape1 = shapes[random.nextInt(shapes.size)]
                var shape2 = shapes[random.nextInt(shapes.size)]
                while (shape2 == shape1) {
                    shape2 = shapes[random.nextInt(shapes.size)]
                }
                LogicQuestion(
                    id = id,
                    text = "What shape comes next in the pattern?",
                    options = listOf(shape1, shape2, "🎁", "🎈").shuffled(random),
                    correctAnswer = shape1,
                    category = "Pattern",
                    emojiRepresentation = "$shape1 $shape2 $shape1 $shape2 [?]"
                )
            }
            1 -> {
                // Counting Puzzles
                val count = random.nextInt(3, 7)
                val items = listOf("🍎", "🎈", "🐶", "🦁", "🚗", "🧸")
                val item = items[random.nextInt(items.size)]
                val representation = List(count) { item }.joinToString(" ")
                val incorrectOptions = mutableSetOf<String>()
                while (incorrectOptions.size < 3) {
                    val wrong = random.nextInt(2, 9).toString()
                    if (wrong != count.toString()) {
                        incorrectOptions.add(wrong)
                    }
                }
                LogicQuestion(
                    id = id,
                    text = "Count the ${item}s! How many do you see?",
                    options = (incorrectOptions + count.toString()).toList().shuffled(random),
                    correctAnswer = count.toString(),
                    category = "Counting",
                    emojiRepresentation = representation
                )
            }
            2 -> {
                // Odd-One-Out (Simple)
                val lists = listOf(
                    Triple(listOf("🍎", "🍌", "🍓"), "🥦", "Broccoli (It's a vegetable, others are fruits!)"),
                    Triple(listOf("🐶", "🐱", "🐰"), "🚗", "Car (It's a machine, others are animals!)"),
                    Triple(listOf("✈️", "🚀", "🚁"), "🐠", "Fish (It swims, others fly!)"),
                    Triple(listOf("⚽️", "🏀", "🎾"), "🍦", "Ice Cream (It's food, others are sports balls!)")
                )
                val choice = lists[random.nextInt(lists.size)]
                val correct = choice.second
                val options = (choice.first + correct).shuffled(random)
                LogicQuestion(
                    id = id,
                    text = "Find the Odd-One-Out! Which one does NOT belong?",
                    options = options,
                    correctAnswer = correct,
                    category = "Comparison",
                    emojiRepresentation = options.joinToString(" ")
                )
            }
            else -> {
                // Simple Comparisons
                val items = listOf(
                    Triple("🐭 Mouse", "🐘 Elephant", "Which animal is the BIGGEST?"),
                    Triple("🐢 Turtle", "🐆 Cheetah", "Which animal is the FASTEST?"),
                    Triple("🍦 Ice Cream", "🔥 Fire", "Which one is COLD?")
                )
                val item = items[random.nextInt(items.size)]
                val isElephant = item.first.contains("Mouse")
                val isCheetah = item.first.contains("Turtle")
                val isIceCream = item.first.contains("Ice Cream")
                
                val correct = when {
                    isElephant -> "🐘 Elephant"
                    isCheetah -> "🐆 Cheetah"
                    else -> "🍦 Ice Cream"
                }
                
                LogicQuestion(
                    id = id,
                    text = item.third,
                    options = listOf(item.first, item.second),
                    correctAnswer = correct,
                    category = "Comparison",
                    emojiRepresentation = "${item.first} vs ${item.second}"
                )
            }
        }
    }
    
    private fun generateMidGradeQuestion(id: Int, random: Random): LogicQuestion {
        return when (random.nextInt(4)) {
            0 -> {
                // Math Addition Pattern
                val start = random.nextInt(1, 10)
                val step = random.nextInt(2, 6)
                val seq = listOf(start, start + step, start + step * 2, start + step * 3)
                val answer = start + step * 4
                val wrong1 = answer + 1
                val wrong2 = answer - 2
                val wrong3 = answer + step
                LogicQuestion(
                    id = id,
                    text = "What is the missing number in this pattern?",
                    options = listOf(answer.toString(), wrong1.toString(), wrong2.toString(), wrong3.toString()).shuffled(random),
                    correctAnswer = answer.toString(),
                    category = "Pattern",
                    emojiRepresentation = "${seq[0]},  ${seq[1]},  ${seq[2]},  ${seq[3]},  [?]"
                )
            }
            1 -> {
                // Shadow matching/visual representation
                val items = listOf("🍎", "🍌", "🍒", "🍇", "🍍")
                val item = items[random.nextInt(items.size)]
                LogicQuestion(
                    id = id,
                    text = "Solve the emoji math equation!",
                    options = listOf("2", "4", "6", "8").shuffled(random),
                    correctAnswer = "4",
                    category = "Counting",
                    emojiRepresentation = "$item + $item = ?\n(If $item represents 2)"
                )
            }
            2 -> {
                // Color math
                val colors = listOf("🔴 Red", "🔵 Blue", "🟡 Yellow", "🟢 Green", "🟠 Orange", "🟣 Purple")
                val primary1 = "🔴 Red"
                val primary2 = "🟡 Yellow"
                val mixed = "🟠 Orange"
                
                val mixOptions = listOf(
                    Triple(primary1, primary2, mixed),
                    Triple("🔴 Red", "🔵 Blue", "🟣 Purple"),
                    Triple("🟡 Yellow", "🔵 Blue", "🟢 Green")
                )
                val selected = mixOptions[random.nextInt(mixOptions.size)]
                LogicQuestion(
                    id = id,
                    text = "If you mix ${selected.first} and ${selected.second}, what color do you get?",
                    options = listOf("🟢 Green", "🟣 Purple", "🟠 Orange", "🔵 Blue").shuffled(random),
                    correctAnswer = selected.third,
                    category = "Comparison",
                    emojiRepresentation = "🎨 + 🖌️ = ?"
                )
            }
            else -> {
                // Logical order
                val order = listOf(
                    Triple("Baby 👶", "Adult 👨", "Which comes first in life?"),
                    Triple("Seed 🌱", "Flower 🌸", "Which comes first in growth?"),
                    Triple("Morning 🌅", "Night 🌃", "Which comes first in a normal day?")
                )
                val selected = order[random.nextInt(order.size)]
                LogicQuestion(
                    id = id,
                    text = selected.third,
                    options = listOf(selected.first, selected.second),
                    correctAnswer = selected.first,
                    category = "Deduction",
                    emojiRepresentation = "${selected.first} ➡️ ${selected.second}"
                )
            }
        }
    }
    
    private fun generateHighGradeQuestion(id: Int, random: Random): LogicQuestion {
        return when (random.nextInt(4)) {
            0 -> {
                // Fibonacci/Square sequence
                val squares = listOf(1, 4, 9, 16)
                val seqRepresent = "1,  4,  9,  16,  [?]"
                val answer = "25"
                LogicQuestion(
                    id = id,
                    text = "Complete the square pattern!",
                    options = listOf("20", "24", "25", "36").shuffled(random),
                    correctAnswer = answer,
                    category = "Pattern",
                    emojiRepresentation = seqRepresent
                )
            }
            1 -> {
                // Multi-variable Logic Match
                val items = listOf(
                    Triple("A is taller than B. B is taller than C. Who is the tallest?", "A", listOf("A", "B", "C", "None")),
                    Triple("An orange is heavier than a grape. A watermelon is heavier than an orange. Which is heaviest?", "Watermelon", listOf("Grape", "Orange", "Watermelon", "Equal")),
                    Triple("Tom is older than Sam. Sam is older than Jerry. Who is the youngest?", "Jerry", listOf("Tom", "Sam", "Jerry", "Can't tell"))
                )
                val select = items[random.nextInt(items.size)]
                LogicQuestion(
                    id = id,
                    text = select.first,
                    options = select.third.shuffled(random),
                    correctAnswer = select.second,
                    category = "Deduction",
                    emojiRepresentation = "🤔 📏 ⚖️"
                )
            }
            2 -> {
                // Grid/Face math
                val faces = listOf("Cube 🧊", "Sphere ⚽", "Pyramid 🔺")
                val chosen = faces[random.nextInt(faces.size)]
                val (text, answer) = when (chosen) {
                    "Cube 🧊" -> "How many flat faces does a Cube have?" to "6"
                    "Sphere ⚽" -> "How many flat faces does a Sphere have?" to "0"
                    else -> "How many flat faces does a Pyramid (with square base) have?" to "5"
                }
                LogicQuestion(
                    id = id,
                    text = text,
                    options = listOf("0", "4", "5", "6").shuffled(random),
                    correctAnswer = answer,
                    category = "Comparison",
                    emojiRepresentation = chosen
                )
            }
            else -> {
                // Double Pattern logic
                val val1 = random.nextInt(2, 5)
                val val2 = val1 * 2
                val val3 = val2 * 2
                val seq = "$val1 ➡️ $val2 ➡️ $val3 ➡️ [?]"
                val answer = (val3 * 2).toString()
                val wrong1 = (val3 + 2).toString()
                val wrong2 = (val3 + 4).toString()
                val wrong3 = (val3 * 2 - 2).toString()
                
                LogicQuestion(
                    id = id,
                    text = "What is the next number in this doubling sequence?",
                    options = listOf(answer, wrong1, wrong2, wrong3).shuffled(random),
                    correctAnswer = answer,
                    category = "Pattern",
                    emojiRepresentation = seq
                )
            }
        }
    }
}
