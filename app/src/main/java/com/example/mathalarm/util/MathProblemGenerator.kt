package com.example.mathalarm.util

import kotlin.random.Random

object MathProblemGenerator {
    fun generateMathProblem(difficulty: Int = 0): Pair<String, String> {
        val opCount = when (difficulty) {
            0, 1 -> 1
            2, 3 -> 2
            else -> 3
        }
        val allowedOps = mutableListOf("+", "-")
        if (difficulty >= 1) allowedOps.add("×")
        if (difficulty >= 2) allowedOps.add("÷")

        val maxNum = when(difficulty) {
            0 -> 10
            1 -> 15
            2 -> 20
            3 -> 30
            4 -> 40
            else -> 50
        }

        while (true) {
            val ops = (1..opCount).map { allowedOps.random() }
            val nums = (0..opCount).map { Random.nextInt(1, maxNum) }
            
            try {
                if (opCount == 1) {
                    if (isValid(nums[0], ops[0], nums[1])) {
                        val result = evaluateSimple(nums[0], ops[0], nums[1])
                        return Pair("${nums[0]} ${ops[0]} ${nums[1]} =", result.toString())
                    }
                } else if (opCount == 2) {
                    if (isValid(nums[0], ops[0], nums[1])) {
                        val left = evaluateSimple(nums[0], ops[0], nums[1])
                        if (isValid(left, ops[1], nums[2])) {
                            val result = evaluateSimple(left, ops[1], nums[2])
                            return Pair("(${nums[0]} ${ops[0]} ${nums[1]}) ${ops[1]} ${nums[2]} =", result.toString())
                        }
                    }
                } else if (opCount == 3) {
                    if (kotlin.random.Random.nextBoolean()) {
                        if (isValid(nums[0], ops[0], nums[1])) {
                            val left1 = evaluateSimple(nums[0], ops[0], nums[1])
                            if (isValid(left1, ops[1], nums[2])) {
                                val left2 = evaluateSimple(left1, ops[1], nums[2])
                                if (isValid(left2, ops[2], nums[3])) {
                                    val result = evaluateSimple(left2, ops[2], nums[3])
                                    return Pair("((${nums[0]} ${ops[0]} ${nums[1]}) ${ops[1]} ${nums[2]}) ${ops[2]} ${nums[3]} =", result.toString())
                                }
                            }
                        }
                    } else {
                        if (isValid(nums[0], ops[0], nums[1]) && isValid(nums[2], ops[2], nums[3])) {
                            val left = evaluateSimple(nums[0], ops[0], nums[1])
                            val right = evaluateSimple(nums[2], ops[2], nums[3])
                            if (isValid(left, ops[1], right)) {
                                val result = evaluateSimple(left, ops[1], right)
                                return Pair("(${nums[0]} ${ops[0]} ${nums[1]}) ${ops[1]} (${nums[2]} ${ops[2]} ${nums[3]}) =", result.toString())
                            }
                        }
                    }
                }
            } catch (e: Exception) {}
        }
    }

    private val sentencesVeryEasy = listOf(
        "lets go to beach",
        "i love my dog",
        "the sun is hot",
        "we had fun today"
    )

    private val sentencesEasy = listOf(
        "We had pizza for dinner.",
        "She is reading a book.",
        "They play soccer every day.",
        "My favorite color is blue."
    )

    private val sentencesNormal = listOf(
        "The quick brown fox jumps over the lazy dog.",
        "He enjoys watching movies on the weekend.",
        "Are you going to the party tonight?",
        "I need to buy some milk and bread."
    )

    private val sentencesHard = listOf(
        "Although it was raining, we went for a walk.",
        "The majestic mountains stood tall against the sky.",
        "Please remember to bring your umbrella today!",
        "Technology has significantly changed our daily lives."
    )

    private val sentencesVeryHard = listOf(
        "Despite the challenging circumstances, the team finished early.",
        "Would you prefer to travel by train, or do you think flying is better?",
        "The juxtaposition of the ancient ruins against the modern city is striking.",
        "It's a beautiful day, isn't it? We should definitely go outside."
    )

    private val sentencesExtreme = listOf(
        "In order to achieve optimal performance, it is imperative to analyze the data.",
        "\"To be, or not to be, that is the question,\" pondered the troubled prince.",
        "If you want to know what a man's like, take a good look at how he treats his inferiors.",
        "A successful man is one who can lay a firm foundation with the bricks others have thrown."
    )

    fun generateTextProblem(difficulty: Int = 0): String {
        return when (difficulty) {
            0 -> sentencesVeryEasy.random()
            1 -> sentencesEasy.random()
            2 -> sentencesNormal.random()
            3 -> sentencesHard.random()
            4 -> sentencesVeryHard.random()
            else -> sentencesExtreme.random()
        }
    }

    fun generateSymbolProblem(difficulty: Int = 0): Pair<String, String> {
        val opCount = when (difficulty) {
            0, 1 -> 1
            2, 3 -> 2
            else -> 3
        }
        val allowedOps = mutableListOf("+", "-")
        if (difficulty >= 1) allowedOps.add("×")
        if (difficulty >= 2) allowedOps.add("÷")

        val maxNum = when(difficulty) {
            0 -> 10
            1 -> 15
            2 -> 20
            3 -> 30
            4 -> 40
            else -> 50
        }

        while (true) {
            val ops = (1..opCount).map { allowedOps.random() }
            val nums = (0..opCount).map { Random.nextInt(1, maxNum) }
            
            try {
                if (opCount == 1) {
                    val result = evaluateSimple(nums[0], ops[0], nums[1])
                    if (isValid(nums[0], ops[0], nums[1])) return Pair("${nums[0]} _ ${nums[1]} = $result", ops.joinToString(""))
                } else if (opCount == 2) {
                    if (isValid(nums[0], ops[0], nums[1])) {
                        val left = evaluateSimple(nums[0], ops[0], nums[1])
                        if (isValid(left, ops[1], nums[2])) {
                            val result = evaluateSimple(left, ops[1], nums[2])
                            return Pair("(${nums[0]} _ ${nums[1]}) _ ${nums[2]} = $result", ops.joinToString(""))
                        }
                    }
                } else if (opCount == 3) {
                    if (kotlin.random.Random.nextBoolean()) {
                        if (isValid(nums[0], ops[0], nums[1])) {
                            val left1 = evaluateSimple(nums[0], ops[0], nums[1])
                            if (isValid(left1, ops[1], nums[2])) {
                                val left2 = evaluateSimple(left1, ops[1], nums[2])
                                if (isValid(left2, ops[2], nums[3])) {
                                    val result = evaluateSimple(left2, ops[2], nums[3])
                                    return Pair("((${nums[0]} _ ${nums[1]}) _ ${nums[2]}) _ ${nums[3]} = $result", ops.joinToString(""))
                                }
                            }
                        }
                    } else {
                        if (isValid(nums[0], ops[0], nums[1]) && isValid(nums[2], ops[2], nums[3])) {
                            val left = evaluateSimple(nums[0], ops[0], nums[1])
                            val right = evaluateSimple(nums[2], ops[2], nums[3])
                            if (isValid(left, ops[1], right)) {
                                val result = evaluateSimple(left, ops[1], right)
                                return Pair("(${nums[0]} _ ${nums[1]}) _ (${nums[2]} _ ${nums[3]}) = $result", ops.joinToString(""))
                            }
                        }
                    }
                }
            } catch (e: Exception) {}
        }
    }

    private fun evaluateSimple(a: Int, op: String, b: Int): Int {
        return when(op) {
            "+" -> a + b
            "-" -> a - b
            "×" -> a * b
            "÷" -> a / b
            else -> 0
        }
    }

    private fun isValid(a: Int, op: String, b: Int): Boolean {
        if (op == "÷" && (b == 0 || a % b != 0)) return false
        if (op == "-" && a - b < 0) return false
        return true
    }
}
