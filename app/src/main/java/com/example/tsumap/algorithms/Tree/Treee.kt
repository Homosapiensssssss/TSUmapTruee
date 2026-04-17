package com.example.tsumap.algorithms.Tree

import kotlin.collections.iterator
import kotlin.math.log2

data class DataRow(val features: Map<String, String>, val target: String)

sealed class TreeNode {
    data class Leaf(val prediction: String) : TreeNode()
    data class Decision(val feature: String, val children: Map<String, TreeNode>) : TreeNode()
}

object DecisionTree {


    fun parseCSV(csvText: String): Pair<List<DataRow>, List<String>> {
        val lines = csvText.trim().split(Regex("\\r?\\n")).map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) throw IllegalArgumentException("CSV должен содержать хотя бы заголовок.")

        val headers = lines[0].split(",").map { it.trim() }
        val featureNames = headers.dropLast(1)

        val data = lines.drop(1).map { line ->
            val values = line.split(",").map { it.trim() }
            if (values.size != headers.size) {
                throw IllegalArgumentException("Ошибка формата: ожидается ${headers.size} колонок, получено ${values.size}")
            }
            val features = featureNames.zip(values.dropLast(1)).toMap()
            DataRow(features, values.last())
        }

        return Pair(data, featureNames)
    }


    fun build(data: List<DataRow>, availableFeatures: Set<String>): TreeNode {
        if (data.isEmpty()) return TreeNode.Leaf("Unknown")

        val targetCounts = data.groupingBy { it.target }.eachCount()
        if (targetCounts.size == 1) return TreeNode.Leaf(targetCounts.keys.first())
        if (availableFeatures.isEmpty()) {
            return TreeNode.Leaf(getMostFrequent(targetCounts))
        }

        var bestFeature: String? = null
        var maxGain = -1.0
        for (feature in availableFeatures) {
            val gain = informationGain(data, feature)
            if (gain > maxGain) {
                maxGain = gain
                bestFeature = feature
            }
        }
        if (bestFeature == null) {
            return TreeNode.Leaf(getMostFrequent(targetCounts))
        }

        val remainingFeatures = availableFeatures - bestFeature
        val splits = data.groupBy { it.features[bestFeature] ?: "missing" }

        val children = mutableMapOf<String, TreeNode>()
        for ((value, subset) in splits) {
            children[value] = build(subset, remainingFeatures)
        }

        return TreeNode.Decision(bestFeature, children)
    }

    fun predict(tree: TreeNode, inputFeatures: Map<String, String>): String {
        return when (tree) {
            is TreeNode.Leaf -> tree.prediction
            is TreeNode.Decision -> {
                val value = inputFeatures[tree.feature] ?: "missing"
                val nextNode = tree.children[value]
                predict(nextNode ?: tree.children.values.first(), inputFeatures)
            }
        }
    }


    fun predictWithTrace(tree: TreeNode, inputFeatures: Map<String, String>, trace: MutableList<String>): String {
        return when (tree) {
            is TreeNode.Leaf -> {
                trace.add("Результат: ${tree.prediction}")
                tree.prediction
            }
            is TreeNode.Decision -> {
                val value = inputFeatures[tree.feature] ?: "missing"
                trace.add("Путь: ${tree.feature} = $value")
                val nextNode = tree.children[value]
                predictWithTrace(nextNode ?: tree.children.values.first(), inputFeatures, trace)
            }
        }
    }


    private fun getMostFrequent(counts: Map<String, Int>): String {
        var maxKey = "Unknown"
        var maxValue = -1
        for (entry in counts) {
            if (entry.value > maxValue) {
                maxValue = entry.value
                maxKey = entry.key
            }
        }
        return maxKey
    }

    private fun entropy(data: List<DataRow>): Double {
        if (data.isEmpty()) return 0.0
        val total = data.size.toDouble()
        val counts = data.groupingBy { it.target }.eachCount()
        var ent = 0.0
        for (count in counts.values) {
            val p = count / total
            if (p > 0.0) {
                ent -= p * log2(p)
            }
        }
        return ent
    }

    private fun informationGain(data: List<DataRow>, feature: String): Double {
        val totalEntropy = entropy(data)
        val splits = data.groupBy { it.features[feature] ?: "missing" }
        val totalSize = data.size.toDouble()
        var weightedEntropy = 0.0
        for (subset in splits.values) {
            weightedEntropy += (subset.size / totalSize) * entropy(subset)
        }
        return totalEntropy - weightedEntropy
    }
}

fun StartTree(trainingCsv: String, queryCsv: String): Pair<String, List<String>> {
    val parseResult = DecisionTree.parseCSV(trainingCsv)
    val trainingData = parseResult.first
    val featureNames = parseResult.second

    if (trainingData.isEmpty() || featureNames.isEmpty()) {
        return Pair("Unknown", emptyList())
    }

    val tree = DecisionTree.build(trainingData, featureNames.toSet())

    val queryValues = queryCsv.trim().split(",").map { it.trim() }
    val input = if (queryValues.size == featureNames.size) {
        featureNames.zip(queryValues).toMap()
    } else {
        val fallbackMap = mutableMapOf<String, String>()
        for (part in queryValues) {
            val kv = part.split(Regex("[:=]"), limit = 2)
            if (kv.size == 2) {
                fallbackMap[kv[0].trim()] = kv[1].trim()
            }
        }
        fallbackMap.ifEmpty { emptyMap() }
    }

    val trace = mutableListOf<String>()
    val prediction = DecisionTree.predictWithTrace(tree, input, trace)

    return Pair(prediction, trace)
}